package com.walkingbuddy.app

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.HealthConnectFeatures
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import java.util.function.Consumer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Reconstructed from 1.4.1: aggregate read-only steps, never upload or write records. */
object HealthSteps {
    private const val WORK = "health_step_sync"
    private val read = HealthPermission.getReadPermission(StepsRecord::class)
    private val background = HealthPermission.PERMISSION_READ_HEALTH_DATA_IN_BACKGROUND
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val mutex = Mutex()

    @JvmStatic fun status(context: Context): Int = try {
        HealthConnectClient.getSdkStatus(context)
    } catch (e: Exception) {
        Log.w("WalkingBuddy", "Health Connect unavailable", e)
        HealthConnectClient.SDK_UNAVAILABLE
    }

    @JvmStatic fun available(context: Context) = status(context) == HealthConnectClient.SDK_AVAILABLE

    @JvmStatic fun requestedPermissions(context: Context): Set<String> {
        val client = HealthConnectClient.getOrCreate(context)
        val supported = client.features.getFeatureStatus(
            HealthConnectFeatures.FEATURE_READ_HEALTH_DATA_IN_BACKGROUND
        ) == HealthConnectFeatures.FEATURE_STATUS_AVAILABLE
        return if (supported) setOf(read, background) else setOf(read)
    }

    @JvmStatic fun permissionContract(): ActivityResultContract<Set<String>, Set<String>> =
        PermissionController.createRequestPermissionResultContract()

    @JvmStatic fun acceptPermissions(context: Context, granted: Set<String>) {
        StateStore.get(context).update { state ->
            state.healthConnected = read in granted
            state.healthBackground = state.healthConnected && background in granted
        }
        schedule(context)
    }

    @JvmStatic fun schedule(context: Context) {
        val work = WorkManager.getInstance(context)
        val state = StateStore.get(context).read()
        if (state.healthConnected && state.healthBackground) {
            work.enqueueUniquePeriodicWork(WORK, ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<HealthStepWorker>(15, TimeUnit.MINUTES).build())
        } else {
            work.cancelUniqueWork(WORK)
        }
    }

    @JvmStatic fun disconnect(context: Context) {
        StateStore.get(context).update { state ->
            state.healthConnected = false
            state.healthBackground = false
        }
        WorkManager.getInstance(context).cancelUniqueWork(WORK)
    }

    @JvmStatic fun sync(context: Context, callback: Consumer<String>?) {
        val app = context.applicationContext
        scope.launch { val result = syncNow(app, false); callback?.accept(result) }
    }

    suspend fun syncNow(context: Context, isBackground: Boolean): String = mutex.withLock {
        val store = StateStore.get(context)
        val snapshot = store.read()
        if (!snapshot.healthConnected || (isBackground && !snapshot.healthBackground)) {
            return@withLock "Health Connect is disconnected."
        }
        if (!available(context)) return@withLock "Health Connect is unavailable."
        try {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            if (read !in granted) {
                disconnect(context)
                return@withLock "Step access was revoked."
            }
            if (isBackground && background !in granted) {
                store.update { it.healthBackground = false }
                schedule(context)
                return@withLock "Background access is disabled."
            }
            val today = LocalDate.now()
            val totals = withContext(Dispatchers.IO) {
                (6 downTo 0).associate { offset ->
                    val date = today.minusDays(offset.toLong())
                    val start = date.atStartOfDay()
                    val end = if (offset == 0) LocalDateTime.now() else date.plusDays(1).atStartOfDay()
                    val count = if (end.isAfter(start)) client.aggregate(
                        AggregateRequest(setOf(StepsRecord.COUNT_TOTAL), TimeRangeFilter.between(start, end))
                    )[StepsRecord.COUNT_TOTAL] ?: 0L else 0L
                    date to count.coerceIn(0L, GameState.MAX_DAILY_STEPS.toLong()).toInt()
                }
            }
            val now = System.currentTimeMillis()
            store.update { active ->
                // Don't apply results to a replacement save or after disconnection.
                if (active === snapshot && active.healthConnected &&
                    (!isBackground || active.healthBackground)) {
                    totals.forEach { (date, count) -> active.syncSteps(date, count, now) }
                }
            }
            context.sendBroadcast(Intent(StepService.UPDATE).setPackage(context.packageName)
                , context.packageName + ".permission.INTERNAL")
            "Activity synced."
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (e: Exception) {
            Log.w("WalkingBuddy", "Health Connect sync failed", e)
            "Couldn't sync activity. Try again later."
        }
    }
}

class HealthStepWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        HealthSteps.syncNow(applicationContext, true)
        return Result.success()
    }
}

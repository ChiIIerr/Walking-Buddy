package com.walkingbuddy.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import com.walkingbuddy.app.StepService;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Locale;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public final class StepService extends Service implements SensorEventListener {
    private static final String CHANNEL = "walking_steps";
    public static final String PAUSE = "com.walkingbuddy.app.PAUSE";
    public static final String UPDATE = "com.walkingbuddy.app.PROGRESS_CHANGED";
    private long lastNotification;
    private SensorManager sensors;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable tick = new AnonymousClass1();

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }

    /* renamed from: com.walkingbuddy.app.StepService$1, reason: invalid class name */
    class AnonymousClass1 implements Runnable {
        static /* synthetic */ void lambda$run$0(GameState gameState) {
        }

        AnonymousClass1() {
        }

        @Override // java.lang.Runnable
        public void run() {
            StateStore.get(StepService.this).update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$1$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    StepService.AnonymousClass1.lambda$run$0((GameState) obj);
                }
            });
            StepService.this.notifyProgress();
            StepService.this.handler.postDelayed(this, 60000L);
        }
    }

    public static boolean available(Context context) {
        return ((SensorManager) context.getSystemService(Context.SENSOR_SERVICE)).getDefaultSensor(Sensor.TYPE_STEP_COUNTER) != null;
    }

    public static boolean allowed(Context context) {
        return Build.VERSION.SDK_INT < 29 || context.checkSelfPermission("android.permission.ACTIVITY_RECOGNITION") == android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    @Override // android.app.Service
    public void onCreate() {
        super.onCreate();
        this.sensors = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        NotificationChannel notificationChannel = new NotificationChannel(CHANNEL, "Daily step tracking", NotificationManager.IMPORTANCE_LOW);
        notificationChannel.setDescription("Shows your walking progress while step tracking is active.");
        notificationChannel.setShowBadge(false);
        ((NotificationManager) getSystemService(NotificationManager.class)).createNotificationChannel(notificationChannel);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        StateStore stateStore = StateStore.get(this);
        if (intent != null && PAUSE.equals(intent.getAction())) {
            stateStore.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda2
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    StepService.lambda$onStartCommand$0((GameState) obj);
                }
            });
            sendBroadcast(new Intent(UPDATE).setPackage(getPackageName()), getPackageName()+".permission.INTERNAL");
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!stateStore.read().tracking || !allowed(this) || !available(this)) {
            stateStore.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda3
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    ((GameState) obj).tracking = false;
                }
            });
            stopSelf();
            return START_NOT_STICKY;
        }
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startForeground(1, notification(), android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH);
            } else {
                startForeground(1, notification());
            }
            SensorManager sensorManager = this.sensors;
            if (!sensorManager.registerListener(this, sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER), SensorManager.SENSOR_DELAY_NORMAL)) {
                stateStore.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda4
                    @Override // java.util.function.Consumer
                    public final void accept(GameState obj) {
                        ((GameState) obj).tracking = false;
                    }
                });
                stopSelf();
                return START_NOT_STICKY;
            }
            this.handler.removeCallbacks(this.tick);
            this.handler.postDelayed(this.tick, 60000L);
            return START_STICKY;
        } catch (IllegalStateException | SecurityException unused) {
            stateStore.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda5
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    ((GameState) obj).tracking = false;
                }
            });
            stopSelf();
            return START_NOT_STICKY;
        }
    }

    static /* synthetic */ void lambda$onStartCommand$0(GameState gameState) {
        gameState.tracking = false;
        gameState.lastSensor = -1L;
        gameState.lastSensorTimestamp = -1L;
    }

    private Notification notification() {
        GameState gameState = StateStore.get(this).read();
        return new Notification.Builder(this, CHANNEL).setSmallIcon(R.drawable.ic_notification).setContentTitle("Walking Buddy · " + String.format(Locale.US, "%,d", Integer.valueOf(gameState.steps())) + " steps").setContentText(String.format(Locale.US, "%,d", Integer.valueOf(Math.max(0, gameState.goal - gameState.steps()))) + " to your goal · " + gameState.name + " is cheering you on").setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)).setOngoing(true).setOnlyAlertOnce(true).addAction(new Notification.Action.Builder((Icon) null, "Pause tracking", PendingIntent.getService(this, 1, new Intent(this, (Class<?>) StepService.class).setAction(PAUSE), PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE)).build()).build();
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (!allowed(this)) {
            StateStore.get(this).update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda0
                @Override // java.util.function.Consumer
                public final void accept(GameState obj) {
                    ((GameState) obj).tracking = false;
                }
            });
            stopSelf();
            return;
        }
        final long j = (long) sensorEvent.values[0];
        final LocalDate localDate = Instant.ofEpochMilli(System.currentTimeMillis() - ((SystemClock.elapsedRealtimeNanos() - sensorEvent.timestamp) / 1000000)).atZone(ZoneId.systemDefault()).toLocalDate();
        final int i = Settings.Global.getInt(getContentResolver(), "boot_count", 0);
        StateStore.get(this).update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.StepService$$ExternalSyntheticLambda1
            @Override // java.util.function.Consumer
            public final void accept(GameState obj) {
                obj.sensor(j, i, localDate, sensorEvent.timestamp);
            }
        });
        sendBroadcast(new Intent(UPDATE).setPackage(getPackageName()), getPackageName()+".permission.INTERNAL");
        if (SystemClock.elapsedRealtime() - this.lastNotification > 5000) {
            notifyProgress();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void notifyProgress() {
        this.lastNotification = SystemClock.elapsedRealtime();
        ((NotificationManager) getSystemService(NotificationManager.class)).notify(1, notification());
        sendBroadcast(new Intent(UPDATE).setPackage(getPackageName()), getPackageName()+".permission.INTERNAL");
    }

    @Override // android.app.Service
    public void onDestroy() {
        this.sensors.unregisterListener(this);
        this.handler.removeCallbacksAndMessages(null);
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
}

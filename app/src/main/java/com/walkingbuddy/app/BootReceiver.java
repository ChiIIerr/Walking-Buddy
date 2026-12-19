package com.walkingbuddy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import java.util.function.Consumer;

/* loaded from: classes.dex */
public final class BootReceiver extends BroadcastReceiver {
    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if ("android.intent.action.BOOT_COMPLETED".equals(action) || "android.intent.action.MY_PACKAGE_REPLACED".equals(action)) {
            StateStore stateStore = StateStore.get(context);
            if (stateStore.read().tracking && StepService.allowed(context) && StepService.available(context)) {
                try {
                    context.startForegroundService(new Intent(context, (Class<?>) StepService.class));
                } catch (IllegalStateException | SecurityException unused) {
                    stateStore.update(new Consumer<GameState>() { // from class: com.walkingbuddy.app.BootReceiver$$ExternalSyntheticLambda0
                        @Override // java.util.function.Consumer
                        public final void accept(GameState obj) {
                            BootReceiver.lambda$onReceive$0((GameState) obj);
                        }
                    });
                }
            }
        }
    }

    static /* synthetic */ void lambda$onReceive$0(GameState gameState) {
        gameState.tracking = false;
        gameState.lastSensor = -1L;
    }
}

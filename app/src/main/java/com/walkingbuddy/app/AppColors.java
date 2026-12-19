package com.walkingbuddy.app;

import android.content.Context;
import android.graphics.Color;

/* loaded from: classes.dex */
final class AppColors {
    AppColors() {
    }

    static boolean isDark(Context context, int i) {
        if (i != 2) {
            return i == 0 && (context.getResources().getConfiguration().uiMode & 48) == 32;
        }
        return true;
    }

    static Palette get(Context context, int i) {
        return new Palette(isDark(context, i));
    }

    static final class Palette {
        final int background;
        final int card;
        final boolean dark;
        final int green;
        final int ink;
        final int line;
        final int mint;
        final int muted;

        Palette(boolean z) {
            this.dark = z;
            this.ink = Color.parseColor(z ? "#EAF1E7" : "#253A35");
            this.muted = Color.parseColor(z ? "#ABBEB1" : "#708176");
            this.green = Color.parseColor(z ? "#83D8B7" : "#287D67");
            this.background = Color.parseColor(z ? "#111C18" : "#FAF8F3");
            this.mint = Color.parseColor(z ? "#294036" : "#E9F1E7");
            this.line = Color.parseColor(z ? "#384E42" : "#E3E6DA");
            this.card = Color.parseColor(z ? "#1B2A23" : "#FFFFFF");
        }
    }
}

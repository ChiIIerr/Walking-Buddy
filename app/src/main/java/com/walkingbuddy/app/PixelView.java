package com.walkingbuddy.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/* loaded from: classes.dex */
public final class PixelView extends View {
    private static final Map<String, Bitmap> CACHE = new HashMap();
    private static final String[] SCENES = {"meadow", "sunset", "alpine"};
    private boolean animate;
    private int buddy;
    private long celebrateUntil;
    private final RectF destination;
    private int hat;
    private int health;
    private long helloUntil;
    private final Paint p;
    private boolean resting;
    private boolean scene;
    private final Path sceneOutline;
    private final Rect source;
    private int stick;
    private int theme;

    public PixelView(Context context) {
        this(context, 0, 0, false);
    }

    public PixelView(Context context, int i, int i2, boolean z) {
        super(context);
        Paint paint = new Paint();
        this.p = paint;
        this.health = 80;
        this.animate = true;
        this.source = new Rect();
        this.destination = new RectF();
        this.sceneOutline = new Path();
        this.buddy = i;
        this.theme = i2;
        this.scene = z;
        paint.setFilterBitmap(false);
        setContentDescription(GameState.SPECIES[i] + (z ? " in a pixel meadow" : " pixel portrait"));
    }

    public void setBuddy(int i, int i2, boolean z, boolean z2) {
        this.buddy = i;
        this.theme = i2;
        this.animate = !z;
        setHealth(z2 ? 0 : 80);
    }

    public void setHat(int i) {
        this.hat = i;
        invalidate();
    }

    public void setStick(int i) {
        this.stick = i;
        invalidate();
    }

    public void setHealth(int i) {
        this.health = i;
        this.resting = i == 0;
        setContentDescription(GameState.SPECIES[this.buddy] + ", " + GameState.vitalityLabel(i).toLowerCase(Locale.ROOT));
        invalidate();
    }

    public void celebrate() {
        this.celebrateUntil = SystemClock.uptimeMillis() + 2200;
        invalidate();
    }

    public void hello() {
        if (this.resting) {
            return;
        }
        long jUptimeMillis = SystemClock.uptimeMillis() + 1800;
        this.helloUntil = jUptimeMillis;
        this.celebrateUntil = jUptimeMillis;
        invalidate();
        announceForAccessibility(GameState.NAMES[this.buddy] + " says hello");
    }

    boolean isGreeting() {
        return this.helloUntil > SystemClock.uptimeMillis();
    }

    private Bitmap asset(String str) {
        Map<String, Bitmap> map = CACHE;
        if (!map.containsKey(str)) {
            try {
                InputStream inputStreamOpen = getContext().getAssets().open(str + ".png");
                try {
                    map.put(str, BitmapFactory.decodeStream(inputStreamOpen));
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } finally {
                }
            } catch (IOException e) {
                throw new IllegalStateException("Missing bundled artwork: " + str, e);
            }
        }
        return map.get(str);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        float f;
        float f2;
        float f3;
        float width = getWidth();
        float height = getHeight();
        long jUptimeMillis = SystemClock.uptimeMillis();
        canvas.save();
        if (this.scene) {
            float f4 = getResources().getDisplayMetrics().density * 22.0f;
            this.sceneOutline.reset();
            this.sceneOutline.addRoundRect(0.0f, 0.0f, width, height, f4, f4, Path.Direction.CW);
            f = width;
            f2 = height;
            canvas.clipPath(this.sceneOutline);
        } else {
            f = width;
            f2 = height;
        }
        this.p.setAntiAlias(false);
        this.p.setAlpha(255);
        if (this.scene) {
            Bitmap bitmapAsset = asset(SCENES[this.theme]);
            float f5 = f / f2;
            int height2 = bitmapAsset.getHeight();
            int width2 = (int) (height2 * f5);
            if (width2 > bitmapAsset.getWidth()) {
                width2 = bitmapAsset.getWidth();
                height2 = (int) (width2 / f5);
            }
            this.source.set((bitmapAsset.getWidth() - width2) / 2, (bitmapAsset.getHeight() - height2) / 2, (bitmapAsset.getWidth() + width2) / 2, (bitmapAsset.getHeight() + height2) / 2);
            this.destination.set(0.0f, 0.0f, f, f2);
            canvas.drawBitmap(bitmapAsset, this.source, this.destination, this.p);
        }
        float fMin = this.scene ? Math.min(f * 0.48f, 0.68f * f2) : Math.min(f, f2);
        float f6 = (f - fMin) / 2.0f;
        boolean z = this.scene;
        float f7 = z ? f2 * 0.3f : (f2 - fMin) / 2.0f;
        if (z) {
            this.p.setColor(Color.parseColor("#6A956E"));
            this.p.setAlpha(95);
            float f8 = f / 2.0f;
            f3 = 2.0f;
            this.destination.set(f8 - (0.26f * fMin), f7 + (0.83f * fMin), f8 + (fMin * 0.27f), f7 + (0.94f * fMin));
            canvas.drawOval(this.destination, this.p);
            this.p.setAlpha(255);
        } else {
            f3 = 2.0f;
        }
        boolean z2 = this.helloUntil > jUptimeMillis && !this.resting;
        canvas.save();
        if (z2 && this.animate) {
            float f9 = 1800 - (this.helloUntil - jUptimeMillis);
            canvas.translate(0.0f, (-fMin) * 0.1f * ((float) Math.abs(Math.sin((f9 / 1800.0f) * 3.141592653589793d * 3.0d))));
            canvas.rotate(((float) Math.sin(f9 / 100.0f)) * 5.0f, f / f3, (0.8f * fMin) + f7);
        }
        float f10 = f2;
        BuddyArt.buddy(getContext(), canvas, this.p, this.buddy, this.hat, this.stick, this.health, this.animate && !this.resting, jUptimeMillis, f6, f7, fMin, z2);
        canvas.restore();
        if (this.scene && this.celebrateUntil > jUptimeMillis && this.animate) {
            this.p.setColor(Color.parseColor("#FFF4C1"));
            for (int i = 0; i < 7; i++) {
                float f11 = (f * 0.27f) + (i * f * 0.075f);
                float f12 = (f10 * 0.48f) - (((((jUptimeMillis + (i * 180)) % 1000) / 1000.0f) * f10) * 0.3f);
                canvas.drawRect(f11 - 3.0f, f12, f11 + 6.0f, f12 + 3.0f, this.p);
                canvas.drawRect(f11, f12 - 3.0f, f11 + 3.0f, f12 + 6.0f, this.p);
            }
        }
        canvas.restore();
        if (!isShown() || this.resting) {
            return;
        }
        boolean z3 = this.animate;
        if (z3 || z2) {
            postInvalidateDelayed((z2 && z3) ? 32L : 150L);
        }
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
    }
}

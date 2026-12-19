package com.walkingbuddy.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import com.walkingbuddy.app.GameState;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/* loaded from: classes.dex */
final class BuddyArt {
    private static final Map<String, Bitmap> CACHE = new HashMap();
    private static final ColorMatrixColorFilter UNWELL_COLOR = unwellFilter();

    BuddyArt() {
    }

    static synchronized Bitmap asset(Context context, String str) {
        Map<String, Bitmap> map;
        map = CACHE;
        if (!map.containsKey(str)) {
            try {
                InputStream inputStreamOpen = context.getAssets().open(str + ".png");
                try {
                    map.put(str, BitmapFactory.decodeStream(inputStreamOpen));
                    if (inputStreamOpen != null) {
                        inputStreamOpen.close();
                    }
                } catch (Throwable th) {
                    if (inputStreamOpen != null) {
                        try {
                            inputStreamOpen.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                    }
                    throw th;
                }
            } catch (IOException e) {
                throw new IllegalStateException("Missing artwork: " + str, e);
            }
        }
        return map.get(str);
    }

    static void hat(Canvas canvas, Paint paint, int i, float f, float f2, float f3) {
        if (i == 0) {
            return;
        }
        canvas.save();
        canvas.translate(f, f2);
        float f4 = f3 / 256.0f;
        canvas.scale(f4, f4);
        paint.setAlpha(255);
        paint.setAntiAlias(false);
        if (i == 1) {
            paint.setColor(Color.rgb(40, 125, 103));
            canvas.drawRect(78.0f, 62.0f, 166.0f, 86.0f, paint);
            canvas.drawRect(90.0f, 50.0f, 154.0f, 64.0f, paint);
            canvas.drawRect(66.0f, 80.0f, 184.0f, 92.0f, paint);
            paint.setColor(Color.rgb(255, 224, 150));
            canvas.drawRect(116.0f, 63.0f, 132.0f, 76.0f, paint);
        } else if (i == 2) {
            paint.setColor(Color.rgb(55, 132, 80));
            canvas.drawRect(70.0f, 70.0f, 184.0f, 82.0f, paint);
            for (int i2 = 0; i2 < 4; i2++) {
                float f5 = (i2 * 26) + 82;
                paint.setColor(i2 % 2 == 0 ? Color.rgb(248, 159, 172) : Color.rgb(255, 231, 155));
                canvas.drawRect(f5 - 8.0f, 58.0f, f5 + 8.0f, 82.0f, paint);
                canvas.drawRect(f5 - 14.0f, 64.0f, f5 + 14.0f, 76.0f, paint);
                paint.setColor(Color.rgb(255, 250, 227));
                canvas.drawRect(f5 - 4.0f, 66.0f, f5 + 4.0f, 74.0f, paint);
            }
        } else {
            paint.setColor(Color.rgb(116, 91, 166));
            canvas.drawRect(72.0f, 78.0f, 186.0f, 92.0f, paint);
            canvas.drawRect(92.0f, 58.0f, 164.0f, 80.0f, paint);
            canvas.drawRect(108.0f, 36.0f, 154.0f, 60.0f, paint);
            canvas.drawRect(122.0f, 12.0f, 144.0f, 38.0f, paint);
            paint.setColor(Color.rgb(255, 230, 151));
            canvas.drawRect(106.0f, 68.0f, 156.0f, 78.0f, paint);
            canvas.drawRect(132.0f, 39.0f, 140.0f, 53.0f, paint);
            canvas.drawRect(128.0f, 43.0f, 144.0f, 49.0f, paint);
        }
        canvas.restore();
    }

    static void stick(Canvas canvas, Paint paint, int i, float f, float f2, float f3) {
        if (i == 0) {
            return;
        }
        canvas.save();
        canvas.translate(f, f2);
        float f4 = f3 / 256.0f;
        canvas.scale(f4, f4);
        paint.setAlpha(255);
        paint.setAntiAlias(false);
        if (i == 1) {
            paint.setColor(Color.rgb(105, 69, 45));
            canvas.drawRect(202.0f, 90.0f, 212.0f, 242.0f, paint);
            canvas.drawRect(192.0f, 88.0f, 216.0f, 100.0f, paint);
            canvas.drawRect(210.0f, 110.0f, 226.0f, 120.0f, paint);
            canvas.drawRect(218.0f, 98.0f, 226.0f, 118.0f, paint);
            paint.setColor(Color.rgb(180, 133, 76));
            canvas.drawRect(202.0f, 100.0f, 206.0f, 234.0f, paint);
        } else if (i == 2) {
            paint.setColor(Color.rgb(62, 76, 86));
            canvas.drawRect(198.0f, 84.0f, 222.0f, 100.0f, paint);
            canvas.drawRect(206.0f, 100.0f, 214.0f, 244.0f, paint);
            paint.setColor(Color.rgb(163, 203, 211));
            canvas.drawRect(208.0f, 134.0f, 214.0f, 228.0f, paint);
            paint.setColor(Color.rgb(40, 125, 103));
            canvas.drawRect(204.0f, 106.0f, 216.0f, 132.0f, paint);
            paint.setColor(Color.rgb(37, 58, 53));
            canvas.drawRect(202.0f, 238.0f, 218.0f, 248.0f, paint);
        } else {
            paint.setColor(Color.rgb(125, 89, 63));
            canvas.drawRect(202.0f, 80.0f, 212.0f, 244.0f, paint);
            canvas.drawRect(194.0f, 86.0f, 220.0f, 98.0f, paint);
            paint.setColor(Color.rgb(49, 128, 81));
            canvas.drawRect(186.0f, 62.0f, 212.0f, 80.0f, paint);
            canvas.drawRect(202.0f, 48.0f, 220.0f, 74.0f, paint);
            paint.setColor(Color.rgb(159, 218, 132));
            canvas.drawRect(194.0f, 64.0f, 208.0f, 72.0f, paint);
            canvas.drawRect(206.0f, 54.0f, 214.0f, 68.0f, paint);
            paint.setColor(Color.rgb(244, 215, 146));
            canvas.drawRect(198.0f, 98.0f, 216.0f, 110.0f, paint);
        }
        canvas.restore();
    }

    private static ColorMatrixColorFilter unwellFilter() {
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setSaturation(0.4f);
        return new ColorMatrixColorFilter(colorMatrix);
    }

    static void buddy(Context context, Canvas canvas, Paint paint, int i, int i2, int i3, int i4, boolean z, long j, float f, float f2, float f3) {
        buddy(context, canvas, paint, i, i2, i3, i4, z, j, f, f2, f3, false);
    }

    static void buddy(Context context, Canvas canvas, Paint paint, int i, int i2, int i3, int i4, boolean z, long j, float f, float f2, float f3, boolean z2) {
        float fSin;
        float f4;
        int i5;
        Canvas canvas2;
        long j2 = j;
        GameState.Vitality vitality = GameState.vitality(i4);
        int i6 = 3;
        if (vitality == GameState.Vitality.ENERGETIC) {
            if (z) {
                int i7 = (int) ((j2 / 400) % 12);
                i5 = i7 == 11 ? 3 : i7 % 3;
                fSin = ((float) Math.sin(j2 / 240.0d)) * f3 * 0.015f;
                f4 = 0.0f;
            } else {
                i5 = 0;
                fSin = 0.0f;
                f4 = 0.0f;
            }
        } else if (vitality == GameState.Vitality.TIRED) {
            i5 = (z && (j2 / 1500) % 4 == 0) ? 0 : 3;
            fSin = 0.035f * f3;
            f4 = 4.0f;
        } else {
            fSin = f3 * 0.065f;
            f4 = -5.0f;
            if (z && vitality == GameState.Vitality.UNWELL) {
                fSin += ((float) Math.sin(j2 / 1300.0d)) * f3 * 0.008f;
            }
            i5 = 3;
        }
        if (z2) {
            fSin = 0.0f;
            f4 = 0.0f;
        } else {
            i6 = i5;
        }
        canvas.save();
        canvas.translate(0.0f, fSin);
        canvas.rotate(f4, (f3 / 2.0f) + f, (0.86f * f3) + f2);
        paint.setAlpha(vitality == GameState.Vitality.RESTING ? 95 : 255);
        paint.setColorFilter(vitality == GameState.Vitality.UNWELL ? UNWELL_COLOR : null);
        canvas.drawBitmap(asset(context, GameState.IDS[i]), new Rect(i6 * 256, 0, (i6 + 1) * 256, 256), new RectF(f, f2, f + f3, f2 + f3), paint);
        if (z2) {
            canvas.save();
            canvas.translate(f, f2);
            float f5 = f3 / 256.0f;
            canvas.scale(f5, f5);
            paint.setColor(Color.rgb(45, 65, 59));
            canvas.drawRect(110.0f, 147.0f, 118.0f, 155.0f, paint);
            canvas2 = canvas;
            canvas2.drawRect(138.0f, 147.0f, 146.0f, 155.0f, paint);
            canvas2.drawRect(118.0f, 155.0f, 138.0f, 160.0f, paint);
            canvas.restore();
        } else {
            canvas2 = canvas;
        }
        hat(canvas2, paint, i2, f, f2, f3);
        stick(canvas2, paint, i3, f, f2, f3);
        paint.setColorFilter(null);
        paint.setAlpha(255);
        canvas.restore();
        if (z2) {
            return;
        }
        if (!z) {
            j2 = 0;
        }
        stateMark(canvas, paint, vitality, f, f2, f3, j2);
    }

    private static void stateMark(Canvas canvas, Paint paint, GameState.Vitality vitality, float f, float f2, float f3, long j) {
        if (vitality == GameState.Vitality.ENERGETIC) {
            return;
        }
        canvas.save();
        canvas.translate(f, f2);
        float f4 = f3 / 256.0f;
        canvas.scale(f4, f4);
        paint.setAlpha(255);
        paint.setAntiAlias(false);
        float f5 = j == 0 ? 0.0f : ((j % 2200) / 2200.0f) * 8.0f;
        if (vitality == GameState.Vitality.RESTING) {
            paint.setColor(Color.rgb(247, 215, 146));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(5.0f);
            paint.setAntiAlias(true);
            canvas.drawOval(new RectF(98.0f, 2.0f, 158.0f, 18.0f), paint);
            paint.setStyle(Paint.Style.FILL);
            paint.setAntiAlias(false);
        } else if (vitality == GameState.Vitality.UNWELL) {
            paint.setColor(Color.rgb(242, 201, 125));
            canvas.drawRect(178.0f, 14.0f, 214.0f, 50.0f, paint);
            paint.setColor(Color.rgb(84, 67, 48));
            canvas.drawRect(193.0f, 20.0f, 199.0f, 35.0f, paint);
            canvas.drawRect(193.0f, 40.0f, 199.0f, 45.0f, paint);
        } else {
            paint.setColor(Color.rgb(208, 227, 241));
            float f6 = 28.0f - f5;
            canvas.drawRect(176.0f, 22.0f - f5, 202.0f, f6, paint);
            float f7 = 34.0f - f5;
            canvas.drawRect(190.0f, f6, 198.0f, f7, paint);
            float f8 = 40.0f - f5;
            canvas.drawRect(182.0f, f7, 190.0f, f8, paint);
            canvas.drawRect(176.0f, f8, 202.0f, 46.0f - f5, paint);
        }
        canvas.restore();
    }

    /**
     * Compose the background and centered pet at a stable layout-specific ratio.
     * The widget ImageView clips the scene to its rounded outline after scaling.
     */
    static Bitmap widgetScene(Context context, GameState state, int width, int height) {
        Bitmap image = Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(image);
        Paint paint = new Paint();
        paint.setFilterBitmap(false);
        Bitmap background = asset(context,new String[]{"meadow","sunset","alpine"}[state.theme]);
        float scale = Math.max((float)width/background.getWidth(),(float)height/background.getHeight());
        float w = background.getWidth()*scale, h = background.getHeight()*scale;
        canvas.drawBitmap(background,null,new RectF((width-w)/2f,(height-h)/2f,(width+w)/2f,(height+h)/2f),paint);
        if (state.adopted) {
            // Sprites include transparent padding. Center a full square sprite
            // with clear space for ears, hats and sticks in the crop safe area.
            float size = Math.min(width*.95f,height*.94f);
            buddy(context,canvas,paint,state.buddy,state.hat,state.stick,state.health,false,0L,
                    (width-size)/2f,(height-size)/2f,size);
        }
        return image;
    }
}

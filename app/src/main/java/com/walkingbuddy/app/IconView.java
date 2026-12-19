package com.walkingbuddy.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/* loaded from: classes.dex */
public final class IconView extends View {
    private final int color;
    private final String icon;
    private final Paint p;

    public IconView(Context context, String str, int i) {
        super(context);
        this.p = new Paint(1);
        this.icon = str;
        this.color = i;
        setImportantForAccessibility(2);
    }

    private void line(Canvas canvas, float... fArr) {
        Path path = new Path();
        path.moveTo(fArr[0], fArr[1]);
        for (int i = 2; i < fArr.length; i += 2) {
            path.lineTo(fArr[i], fArr[i + 1]);
        }
        canvas.drawPath(path, this.p);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Canvas canvas2;
        canvas2 = canvas;
        canvas2.save();
        float fMin = Math.min(getWidth(), getHeight());
        canvas2.translate((getWidth() - fMin) / 2.0f, (getHeight() - fMin) / 2.0f);
        float f = fMin / 24.0f;
        canvas2.scale(f, f);
        this.p.setColor(this.color);
        this.p.setStrokeWidth(1.8f);
        this.p.setStyle(Paint.Style.STROKE);
        this.p.setStrokeCap(Paint.Cap.ROUND);
        this.p.setStrokeJoin(Paint.Join.ROUND);
        String str = this.icon;
        str.hashCode();
        switch (str) {
            case "trophy":
                line(canvas2, 7.0f, 3.0f, 17.0f, 3.0f, 17.0f, 12.0f, 15.0f, 15.0f, 9.0f, 15.0f, 7.0f, 12.0f, 7.0f, 3.0f);
                line(canvas2, 7.0f, 5.0f, 3.0f, 5.0f, 3.0f, 10.0f, 7.0f, 12.0f);
                line(canvas2, 17.0f, 5.0f, 21.0f, 5.0f, 21.0f, 10.0f, 17.0f, 12.0f);
                line(canvas2, 12.0f, 15.0f, 12.0f, 21.0f);
                line(canvas2, 8.0f, 21.0f, 16.0f, 21.0f);
                break;
            case "map":
                line(canvas2, 3.0f, 5.0f, 9.0f, 3.0f, 15.0f, 5.0f, 21.0f, 3.0f, 21.0f, 19.0f, 15.0f, 21.0f, 9.0f, 19.0f, 3.0f, 21.0f, 3.0f, 5.0f);
                line(canvas2, 9.0f, 3.0f, 9.0f, 19.0f);
                line(canvas2, 15.0f, 5.0f, 15.0f, 21.0f);
                break;
            case "paw":
                canvas2.drawOval(6.0f, 12.0f, 18.0f, 21.0f, this.p);
                canvas2 = canvas;
                canvas2.drawOval(3.0f, 7.0f, 7.0f, 12.0f, this.p);
                canvas2.drawOval(8.0f, 3.0f, 12.0f, 9.0f, this.p);
                canvas2.drawOval(14.0f, 3.0f, 18.0f, 9.0f, this.p);
                canvas2.drawOval(19.0f, 7.0f, 23.0f, 12.0f, this.p);
                break;
            case "back":
                line(canvas2, 20.0f, 12.0f, 4.0f, 12.0f);
                line(canvas2, 10.0f, 6.0f, 4.0f, 12.0f, 10.0f, 18.0f);
                break;
            case "fire":
                Path path = new Path();
                path.moveTo(12.0f, 2.0f);
                path.cubicTo(11.0f, 10.0f, 6.0f, 7.0f, 5.0f, 14.0f);
                path.cubicTo(3.0f, 23.0f, 21.0f, 24.0f, 20.0f, 14.0f);
                path.cubicTo(20.0f, 10.0f, 17.0f, 7.0f, 16.0f, 5.0f);
                path.lineTo(14.0f, 12.0f);
                path.close();
                canvas2.drawPath(path, this.p);
                break;
            case "food":
                line(canvas2, 3.0f, 12.0f, 5.0f, 20.0f, 19.0f, 20.0f, 21.0f, 12.0f, 3.0f, 12.0f);
                line(canvas2, 7.0f, 8.0f, 7.0f, 6.0f);
                line(canvas2, 12.0f, 8.0f, 12.0f, 4.0f);
                line(canvas2, 17.0f, 8.0f, 17.0f, 6.0f);
                break;
            case "foot":
                canvas2.drawOval(4.0f, 9.0f, 10.0f, 19.0f, this.p);
                canvas2 = canvas;
                canvas2.drawOval(13.0f, 6.0f, 19.0f, 16.0f, this.p);
                canvas2.drawCircle(6.0f, 5.0f, 1.5f, this.p);
                canvas2.drawCircle(17.0f, 2.0f, 1.5f, this.p);
                break;
            case "home":
                line(canvas2, 3.0f, 10.0f, 12.0f, 3.0f, 21.0f, 10.0f);
                line(canvas2, 5.0f, 9.0f, 5.0f, 21.0f, 10.0f, 21.0f, 10.0f, 15.0f, 14.0f, 15.0f, 14.0f, 21.0f, 19.0f, 21.0f, 19.0f, 9.0f);
                break;
            case "leaf":
                Path path2 = new Path();
                path2.moveTo(5.0f, 17.0f);
                path2.cubicTo(2.0f, 6.0f, 13.0f, 4.0f, 21.0f, 3.0f);
                path2.cubicTo(21.0f, 14.0f, 16.0f, 22.0f, 7.0f, 18.0f);
                canvas2.drawPath(path2, this.p);
                line(canvas2, 4.0f, 21.0f, 15.0f, 10.0f);
                break;
            case "lock":
                canvas2 = canvas;
                canvas2.drawRoundRect(5.0f, 10.0f, 19.0f, 21.0f, 2.0f, 2.0f, this.p);
                canvas2.drawArc(8.0f, 2.0f, 16.0f, 14.0f, 180.0f, 180.0f, false, this.p);
                canvas2.drawCircle(12.0f, 15.0f, 1.0f, this.p);
                break;
            case "moon":
                canvas2.drawCircle(12.0f, 12.0f, 8.0f, this.p);
                line(canvas2, 9.0f, 9.0f, 9.0f, 11.0f);
                line(canvas2, 15.0f, 9.0f, 15.0f, 11.0f);
                canvas2.drawArc(8.0f, 11.0f, 16.0f, 17.0f, 0.0f, 180.0f, false, this.p);
                canvas2 = canvas;
                break;
            case "plus":
                line(canvas2, 12.0f, 5.0f, 12.0f, 19.0f);
                line(canvas2, 5.0f, 12.0f, 19.0f, 12.0f);
                break;
            case "arrow":
                line(canvas2, 4.0f, 12.0f, 20.0f, 12.0f);
                line(canvas2, 14.0f, 6.0f, 20.0f, 12.0f, 14.0f, 18.0f);
                break;
            case "chart":
                line(canvas2, 4.0f, 3.0f, 4.0f, 21.0f, 22.0f, 21.0f);
                line(canvas2, 8.0f, 17.0f, 8.0f, 13.0f);
                line(canvas2, 13.0f, 17.0f, 13.0f, 9.0f);
                line(canvas2, 18.0f, 17.0f, 18.0f, 5.0f);
                break;
            case "check":
                line(canvas2, 4.0f, 12.0f, 9.0f, 17.0f, 20.0f, 6.0f);
                break;
            case "heart":
                Path path3 = new Path();
                path3.moveTo(12.0f, 21.0f);
                path3.cubicTo(8.0f, 17.0f, 2.0f, 13.0f, 2.0f, 8.0f);
                path3.cubicTo(2.0f, 2.0f, 9.0f, 1.0f, 12.0f, 6.0f);
                path3.cubicTo(15.0f, 1.0f, 22.0f, 2.0f, 22.0f, 8.0f);
                path3.cubicTo(22.0f, 13.0f, 16.0f, 17.0f, 12.0f, 21.0f);
                canvas2.drawPath(path3, this.p);
                break;
            case "spark":
                line(canvas2, 12.0f, 3.0f, 14.0f, 9.0f, 20.0f, 12.0f, 14.0f, 14.0f, 12.0f, 21.0f, 10.0f, 14.0f, 4.0f, 12.0f, 10.0f, 9.0f, 12.0f, 3.0f);
                line(canvas2, 21.0f, 3.0f, 21.0f, 7.0f);
                line(canvas2, 19.0f, 5.0f, 23.0f, 5.0f);
                break;
            case "water":
                Path path4 = new Path();
                path4.moveTo(12.0f, 2.0f);
                path4.cubicTo(11.0f, 6.0f, 5.0f, 11.0f, 5.0f, 15.0f);
                path4.cubicTo(5.0f, 24.0f, 19.0f, 24.0f, 19.0f, 15.0f);
                path4.cubicTo(19.0f, 11.0f, 13.0f, 6.0f, 12.0f, 2.0f);
                canvas2.drawPath(path4, this.p);
                line(canvas2, 9.0f, 15.0f, 9.0f, 17.0f, 11.0f, 18.0f);
                break;
            case "settings":
                canvas2.drawCircle(12.0f, 12.0f, 7.0f, this.p);
                canvas2.drawCircle(12.0f, 12.0f, 2.5f, this.p);
                for (int i = 0; i < 8; i++) {
                    canvas2.save();
                    canvas2.rotate(i * 45, 12.0f, 12.0f);
                    line(canvas2, 12.0f, 2.0f, 12.0f, 5.0f);
                    canvas2.restore();
                }
                break;
            default:
                canvas2.drawCircle(12.0f, 12.0f, 8.0f, this.p);
                break;
        }
        canvas2.restore();
    }
}

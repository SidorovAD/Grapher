package com.example.grapher;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

import java.util.Locale;

/**
 * Баллистика: полёт тела под углом к горизонту.
 * x(t) = v0·cosθ·t, y(t) = v0·sinθ·t − g·t²/2.
 * Автоподбор масштаба под траекторию, анимация полёта, вектор скорости.
 */
public class PhysicsView extends View {
    private double v0 = 30, angle = 45, g = 9.81;
    private double t;
    private ValueAnimator anim;

    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ground = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trajDim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trajBright = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint launch = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint vector = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ballFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ballStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint faintText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF arc = new RectF();

    public PhysicsView(Context c) {
        super(c);
        grid.setColor(0xFF2A3138);
        grid.setStrokeWidth(dp(1));
        ground.setColor(0xFF6E7681);
        ground.setStrokeWidth(dp(2));
        trajDim.setColor(0x66F6B93B);
        trajDim.setStyle(Paint.Style.STROKE);
        trajDim.setStrokeWidth(dp(2));
        trajBright.setColor(0xFFF0545C);
        trajBright.setStyle(Paint.Style.STROKE);
        trajBright.setStrokeWidth(dp(2.6f));
        trajBright.setStrokeCap(Paint.Cap.ROUND);
        launch.setColor(0xFFF6B93B);
        launch.setStyle(Paint.Style.STROKE);
        launch.setStrokeWidth(dp(2.4f));
        launch.setStrokeCap(Paint.Cap.ROUND);
        vector.setColor(0xFFF6B93B);
        vector.setStyle(Paint.Style.STROKE);
        vector.setStrokeWidth(dp(2.2f));
        vector.setStrokeCap(Paint.Cap.ROUND);
        ballFill.setColor(0xFFF0545C);
        ballStroke.setColor(0xFFF5F7FA);
        ballStroke.setStyle(Paint.Style.STROKE);
        ballStroke.setStrokeWidth(dp(1.6f));
        text.setColor(0xFFF5F7FA);
        text.setTextSize(sp(12.5f));
        text.setTypeface(android.graphics.Typeface.MONOSPACE);
        faintText.setColor(0xFF6E7681);
        faintText.setTextSize(sp(11));
    }

    public void setParams(double v0, double angle, double g) {
        stopAnim();
        this.v0 = v0;
        this.angle = angle;
        this.g = g;
        this.t = 0;
        invalidate();
    }

    public void launch() {
        stopAnim();
        double T = flightTime();
        if (T <= 0) return;
        t = 0;
        long duration = (long) (Math.max(1.2, Math.min(6, T)) * 1000);
        anim = ValueAnimator.ofFloat(0f, (float) T);
        anim.setDuration(duration);
        anim.addUpdateListener(a -> {
            t = (float) a.getAnimatedValue();
            invalidate();
        });
        anim.start();
    }

    public void resetFlight() {
        stopAnim();
        t = 0;
        invalidate();
    }

    private void stopAnim() {
        if (anim != null) {
            anim.cancel();
            anim = null;
        }
    }

    private double rad() {
        return Math.toRadians(angle);
    }

    private double flightTime() {
        return 2 * v0 * Math.sin(rad()) / g;
    }

    private double range() {
        return v0 * v0 * Math.sin(2 * rad()) / g;
    }

    private double maxHeight() {
        double vy = v0 * Math.sin(rad());
        return vy * vy / (2 * g);
    }

    private double posX(double t) {
        return v0 * Math.cos(rad()) * t;
    }

    private double posY(double t) {
        return v0 * Math.sin(rad()) * t - g * t * t / 2;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;

        float padL = dp(46), padR = dp(18), padT = dp(64), padB = dp(34);
        double R = range(), H = maxHeight(), T = flightTime();
        double worldW = Math.max(R * 1.12, 1);
        double worldH = Math.max(H * 1.35, 0.5);
        double scale = Math.min((w - padL - padR) / worldW, (h - padT - padB) / worldH);
        float ox = padL, oy = h - padB;

        double step = GraphView.niceStep(70 / scale);
        for (int k = 0; ; k++) {
            float sx = (float) (ox + k * step * scale);
            if (sx > w - padR) break;
            canvas.drawLine(sx, padT, sx, oy, grid);
            canvas.drawText(String.format(Locale.ROOT, "%g", k * step), sx + dp(2), oy + dp(16), faintText);
        }
        for (int k = 1; ; k++) {
            float sy = (float) (oy - k * step * scale);
            if (sy < padT) break;
            canvas.drawLine(ox, sy, w - padR, sy, grid);
            canvas.drawText(String.format(Locale.ROOT, "%g", k * step), dp(6), sy + dp(4), faintText);
        }
        canvas.drawLine(ox, oy, w - padR, oy, ground);

        path.reset();
        int n = 100;
        for (int k = 0; k <= n; k++) {
            double tt = T * k / n;
            float sx = (float) (ox + posX(tt) * scale);
            float sy = (float) (oy - posY(tt) * scale);
            if (k == 0) path.moveTo(sx, sy);
            else path.lineTo(sx, sy);
        }
        canvas.drawPath(path, trajDim);

        if (t > 0) {
            path.reset();
            int m = Math.max(2, (int) (n * t / T));
            for (int k = 0; k <= m; k++) {
                double tt = t * k / m;
                float sx = (float) (ox + posX(tt) * scale);
                float sy = (float) (oy - posY(tt) * scale);
                if (k == 0) path.moveTo(sx, sy);
                else path.lineTo(sx, sy);
            }
            canvas.drawPath(path, trajBright);
        }

        float launchLen = dp(26) + (float) (v0 / 100 * dp(34));
        float lx = (float) (ox + launchLen * Math.cos(rad()));
        float ly = (float) (oy - launchLen * Math.sin(rad()));
        canvas.drawLine(ox, oy, lx, ly, launch);
        drawArrowHead(canvas, lx, ly, rad(), launch);

        arc.set(ox - dp(24), oy - dp(24), ox + dp(24), oy + dp(24));
        canvas.drawArc(arc, 0, -(float) angle, false, launch);
        canvas.drawText((int) angle + "°", ox + dp(28), oy - dp(8), faintText);

        float bx = (float) (ox + posX(t) * scale);
        float by = (float) (oy - Math.max(0, posY(t)) * scale);

        double vx = v0 * Math.cos(rad());
        double vy = v0 * Math.sin(rad()) - g * t;
        double vm = Math.hypot(vx, vy);
        if (vm > 0.01) {
            float k = (float) (Math.min(dp(56), vm * dp(1.2f)) / vm);
            float ex = bx + (float) vx * k;
            float ey = by - (float) vy * k;
            canvas.drawLine(bx, by, ex, ey, vector);
            drawArrowHead(canvas, ex, ey, Math.atan2(vy, vx), vector);
        }

        canvas.drawCircle(bx, by, dp(6.5f), ballFill);
        canvas.drawCircle(bx, by, dp(6.5f), ballStroke);

        canvas.drawText(String.format(Locale.ROOT, "Дальность %.1f м   Высота %.1f м", R, H), dp(14), dp(22), text);
        canvas.drawText(String.format(Locale.ROOT, "Время %.2f с   g = %.2f м/с²", T, g), dp(14), dp(40), text);
        canvas.drawText(String.format(Locale.ROOT, "t=%.2f с  x=%.1f  y=%.1f  v=%.1f м/с",
                t, posX(t), Math.max(0, posY(t)), vm), dp(14), dp(58), text);
    }

    private void drawArrowHead(Canvas canvas, float x, float y, double dirRad, Paint p) {
        float a = dp(7);
        double a1 = dirRad + Math.toRadians(155);
        double a2 = dirRad - Math.toRadians(155);
        canvas.drawLine(x, y, (float) (x + a * Math.cos(a1)), (float) (y - a * Math.sin(a1)), p);
        canvas.drawLine(x, y, (float) (x + a * Math.cos(a2)), (float) (y - a * Math.sin(a2)), p);
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    private float sp(float v) {
        return v * getResources().getDisplayMetrics().scaledDensity;
    }
}
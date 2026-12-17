package com.example.grapher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import java.util.Locale;

/** График функции: сетка, оси, кривая; перетаскивание, pinch-зум, двойной тап — сброс. */
public class GraphView extends View {
    private MathParser.Fn fn;
    private double cx, cy;
    private double scale = 80;

    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axis = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint curve = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final ScaleGestureDetector pinch;
    private final GestureDetector taps;
    private float lastX, lastY;
    private boolean panning;

    public GraphView(Context c) {
        super(c);
        grid.setColor(0xFF2A3138);
        grid.setStrokeWidth(dp(1));
        axis.setColor(0xFF6E7681);
        axis.setStrokeWidth(dp(1.6f));
        curve.setColor(0xFFF0545C);
        curve.setStyle(Paint.Style.STROKE);
        curve.setStrokeWidth(dp(2.6f));
        curve.setStrokeCap(Paint.Cap.ROUND);
        curve.setStrokeJoin(Paint.Join.ROUND);
        label.setColor(0xFFA6AFB8);
        label.setTextSize(sp(11));

        pinch = new ScaleGestureDetector(c, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(ScaleGestureDetector d) {
                double wx = worldX(d.getFocusX()), wy = worldY(d.getFocusY());
                scale = Math.max(4, Math.min(4000, scale * d.getScaleFactor()));
                cx = wx - (d.getFocusX() - getWidth() / 2f) / scale;
                cy = wy + (d.getFocusY() - getHeight() / 2f) / scale;
                invalidate();
                return true;
            }
        });
        taps = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(MotionEvent e) {
                cx = 0;
                cy = 0;
                scale = 80;
                invalidate();
                return true;
            }
        });
    }

    public void setFunction(MathParser.Fn f) {
        fn = f;
        invalidate();
    }

    private double worldX(float sx) {
        return cx + (sx - getWidth() / 2f) / scale;
    }

    private double worldY(float sy) {
        return cy - (sy - getHeight() / 2f) / scale;
    }

    private float screenX(double wx) {
        return (float) (getWidth() / 2f + (wx - cx) * scale);
    }

    private float screenY(double wy) {
        return (float) (getHeight() / 2f - (wy - cy) * scale);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        pinch.onTouchEvent(e);
        taps.onTouchEvent(e);
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastX = e.getX();
                lastY = e.getY();
                panning = true;
                break;
            case MotionEvent.ACTION_MOVE:
                if (panning && !pinch.isInProgress() && e.getPointerCount() == 1) {
                    cx -= (e.getX() - lastX) / scale;
                    cy += (e.getY() - lastY) / scale;
                    lastX = e.getX();
                    lastY = e.getY();
                    invalidate();
                } else if (e.getPointerCount() > 1) {
                    panning = false;
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                panning = false;
                break;
            default:
                break;
        }
        return true;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        double step = niceStep(90 / scale);
        float axisX = Math.max(dp(34), Math.min(w - dp(6), screenX(0)));
        float axisY = Math.max(dp(16), Math.min(h - dp(6), screenY(0)));

        double x0 = Math.ceil(worldX(0) / step) * step;
        for (int k = 0; ; k++) {
            double wx = x0 + k * step;
            float sx = screenX(wx);
            if (sx > w) break;
            canvas.drawLine(sx, 0, sx, h, grid);
            if (Math.abs(wx) > step / 2) canvas.drawText(fmt(wx), sx + dp(3), axisY + dp(14), label);
        }
        double y0 = Math.ceil(worldY(h) / step) * step;
        label.setTextAlign(Paint.Align.RIGHT);
        for (int k = 0; ; k++) {
            double wy = y0 + k * step;
            float sy = screenY(wy);
            if (sy < 0) break;
            canvas.drawLine(0, sy, w, sy, grid);
            if (Math.abs(wy) > step / 2) canvas.drawText(fmt(wy), axisX - dp(6), sy + dp(4), label);
        }
        label.setTextAlign(Paint.Align.LEFT);

        float ox = screenX(0), oy = screenY(0);
        if (ox >= 0 && ox <= w) canvas.drawLine(ox, 0, ox, h, axis);
        if (oy >= 0 && oy <= h) canvas.drawLine(0, oy, w, oy, axis);
        if (ox >= 0 && ox <= w && oy >= 0 && oy <= h) {
            label.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText("0", axisX - dp(6), axisY + dp(14), label);
            label.setTextAlign(Paint.Align.LEFT);
        }

        if (fn != null) {
            path.reset();
            boolean pen = false;
            float prevSy = 0;
            for (int px = 0; px <= w; px += 2) {
                double wy;
                try {
                    wy = fn.eval(worldX(px));
                } catch (RuntimeException ex) {
                    wy = Double.NaN;
                }
                if (Double.isNaN(wy) || Double.isInfinite(wy)) {
                    pen = false;
                    continue;
                }
                float sy = screenY(wy);
                if (sy < -h || sy > 2 * h) {
                    pen = false;
                    continue;
                }
                if (pen && Math.abs(sy - prevSy) > h) pen = false;
                if (pen) path.lineTo(px, sy);
                else path.moveTo(px, sy);
                pen = true;
                prevSy = sy;
            }
            canvas.drawPath(path, curve);
        }
    }

    static double niceStep(double raw) {
        double p = Math.pow(10, Math.floor(Math.log10(raw)));
        for (double m : new double[]{1, 2, 5, 10}) {
            if (m * p >= raw) return m * p;
        }
        return 10 * p;
    }

    private static String fmt(double v) {
        if (Math.abs(v) >= 10000 || (Math.abs(v) < 0.001 && v != 0)) {
            return String.format(Locale.ROOT, "%.1e", v);
        }
        String s = String.format(Locale.ROOT, "%.3f", v);
        if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s;
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    private float sp(float v) {
        return v * getResources().getDisplayMetrics().scaledDensity;
    }
}
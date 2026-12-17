package com.example.grapher;

/** Численный анализ: производная в точке (5-точечная центральная) и определённый интеграл. */
public final class Calculus {

    public static double derivative(MathParser.Fn f, double a) {
        double h = 1e-5 * Math.max(1, Math.abs(a));
        return (-f.eval(a + 2 * h) + 8 * f.eval(a + h) - 8 * f.eval(a - h) + f.eval(a - 2 * h)) / (12 * h);
    }

    public static double integral(MathParser.Fn f, double a, double b) {
        if (a == b) return 0;
        double sign = 1;
        if (a > b) {
            double t = a;
            a = b;
            b = t;
            sign = -1;
        }
        double fa = f.eval(a), fb = f.eval(b), fm = f.eval((a + b) / 2);
        if (!finite(fa) || !finite(fb) || !finite(fm)) return sign * gauss(f, a, b, 200);
        double whole = (b - a) / 6 * (fa + 4 * fm + fb);
        double r = rec(f, a, b, fa, fb, fm, whole, 1e-10, 25);
        if (!finite(r)) r = gauss(f, a, b, 200);
        return sign * r;
    }

    private static double rec(MathParser.Fn f, double a, double b, double fa, double fb, double fm,
                              double whole, double tol, int depth) {
        double m = (a + b) / 2;
        double fl = f.eval((a + m) / 2), fr = f.eval((m + b) / 2);
        if (!finite(fl) || !finite(fr)) return Double.NaN;
        double left = (m - a) / 6 * (fa + 4 * fl + fm);
        double right = (b - m) / 6 * (fm + 4 * fr + fb);
        double delta = left + right - whole;
        if (depth <= 0 || Math.abs(delta) < 15 * tol) return left + right + delta / 15;
        return rec(f, a, m, fa, fm, fl, left, tol / 2, depth - 1)
                + rec(f, m, b, fm, fb, fr, right, tol / 2, depth - 1);
    }

    private static final double[] GN = {
            0.1488743389816312, 0.4333953941292472, 0.6794095682990244,
            0.8650633666889845, 0.9739065285171717
    };
    private static final double[] GW = {
            0.2955242247147529, 0.2692667193099963, 0.2190863625159820,
            0.1494513491505806, 0.0666713443086881
    };

    private static double gauss(MathParser.Fn f, double a, double b, int panels) {
        double h = (b - a) / panels, sum = 0;
        for (int p = 0; p < panels; p++) {
            double lo = a + p * h, mid = lo + h / 2, half = h / 2, s = 0;
            for (int i = 0; i < GN.length; i++) {
                s += GW[i] * (f.eval(mid - half * GN[i]) + f.eval(mid + half * GN[i]));
            }
            sum += half * s;
        }
        return sum;
    }

    private static boolean finite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }
}
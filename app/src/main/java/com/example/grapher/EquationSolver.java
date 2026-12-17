package com.example.grapher;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Решение уравнений: численный поиск действительных корней f(x)=g(x) на отрезке,
 * точные формулы для полиномов 1–2 степени (включая комплексные корни),
 * системы линейных уравнений методом Гаусса с выбором главного элемента.
 */
public final class EquationSolver {

    public static String solve(String equation, double from, double to) {
        if (!(from < to)) throw new IllegalArgumentException("Начало отрезка должно быть меньше конца");
        String[] parts = equation.split("=", -1);
        String lhs = parts[0].trim();
        String rhs = parts.length > 1 ? parts[1].trim() : "0";
        if (parts.length > 2) throw new IllegalArgumentException("В уравнении должен быть один знак «=»");
        if (lhs.isEmpty()) throw new IllegalArgumentException("Пустая левая часть");
        if (rhs.isEmpty()) rhs = "0";
        MathParser.Fn l = MathParser.compile(lhs);
        MathParser.Fn r = MathParser.compile(rhs);
        MathParser.Fn f = x -> l.eval(x) - r.eval(x);

        double c0 = f.eval(0), c1 = f.eval(1), c2 = f.eval(2);
        if (finite(c0) && finite(c1) && finite(c2)
                && Math.abs(c1 - c0) < 1e-12 && Math.abs(c2 - c0) < 1e-12) {
            return Math.abs(c0) < 1e-12
                    ? "Бесконечно много решений: это тождество (0 = 0)"
                    : "Нет решений: получается неверное равенство " + fmt(c0) + " = 0";
        }

        int degree = polynomialDegree(f);
        if (degree == 1) {
            double b = c1 - c0;
            return "Линейное уравнение\nx = " + fmt(-c0 / b);
        }
        if (degree == 2) {
            double a = (c2 - 2 * c1 + c0) / 2;
            double b = c1 - c0 - a;
            double c = c0;
            double d = b * b - 4 * a * c;
            if (d == 0) {
                return "Квадратное уравнение, D = 0\nx = " + fmt(-b / (2 * a));
            }
            if (d > 0) {
                double s = Math.sqrt(d);
                double x1 = (-b - s) / (2 * a), x2 = (-b + s) / (2 * a);
                return "Квадратное уравнение, D = " + fmt(d) + "\nx₁ = " + fmt(Math.min(x1, x2))
                        + "\nx₂ = " + fmt(Math.max(x1, x2));
            }
            double re = -b / (2 * a), im = Math.sqrt(-d) / (2 * Math.abs(a));
            return "Квадратное уравнение, D = " + fmt(d) + " < 0\nДействительных корней нет\n"
                    + "x = " + fmt(re) + " ± " + fmt(im) + "·i";
        }

        List<Double> roots = realRoots(f, from, to);
        StringBuilder sb = new StringBuilder();
        if (degree >= 3) sb.append("Полином степени ").append(degree).append('\n');
        if (roots.isEmpty()) {
            sb.append("Действительных корней на [").append(fmt(from)).append("; ").append(fmt(to))
                    .append("] не найдено.\nПопробуйте расширить отрезок.");
        } else {
            sb.append("Найдено корней: ").append(roots.size()).append('\n');
            for (int i = 0; i < roots.size(); i++) {
                sb.append("x").append(sub(i + 1)).append(" = ").append(fmt(roots.get(i))).append('\n');
            }
        }
        return sb.toString().trim();
    }

    public static double[] solveLinear(double[][] a, double[] b) {
        int n = b.length;
        double[][] m = new double[n][n + 1];
        for (int i = 0; i < n; i++) {
            System.arraycopy(a[i], 0, m[i], 0, n);
            m[i][n] = b[i];
        }
        for (int col = 0; col < n; col++) {
            int pivot = col;
            for (int i = col + 1; i < n; i++) {
                if (Math.abs(m[i][col]) > Math.abs(m[pivot][col])) pivot = i;
            }
            if (Math.abs(m[pivot][col]) < 1e-12) {
                throw new IllegalArgumentException("Система вырождена: нет решений или бесконечно много");
            }
            double[] tmp = m[col];
            m[col] = m[pivot];
            m[pivot] = tmp;
            for (int i = col + 1; i < n; i++) {
                double k = m[i][col] / m[col][col];
                for (int j = col; j <= n; j++) m[i][j] -= k * m[col][j];
            }
        }
        double[] x = new double[n];
        for (int i = n - 1; i >= 0; i--) {
            double s = m[i][n];
            for (int j = i + 1; j < n; j++) s -= m[i][j] * x[j];
            x[i] = s / m[i][i];
        }
        return x;
    }

    static List<Double> realRoots(MathParser.Fn f, double a, double b) {
        int n = 4000;
        double[] xs = new double[n + 1], fs = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            xs[i] = a + (b - a) * i / n;
            try {
                fs[i] = f.eval(xs[i]);
            } catch (RuntimeException e) {
                fs[i] = Double.NaN;
            }
        }
        List<Double> roots = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            if (!finite(fs[i])) continue;
            if (fs[i] == 0) {
                addRoot(roots, xs[i]);
                continue;
            }
            if (i > 0 && finite(fs[i - 1]) && fs[i - 1] * fs[i] < 0) {
                addRoot(roots, bisect(f, xs[i - 1], xs[i]));
            }
            if (i > 0 && i < n && finite(fs[i - 1]) && finite(fs[i + 1])
                    && Math.abs(fs[i]) < 1e-9
                    && Math.abs(fs[i]) <= Math.abs(fs[i - 1])
                    && Math.abs(fs[i]) <= Math.abs(fs[i + 1])) {
                addRoot(roots, xs[i]);
            }
        }
        Collections.sort(roots);
        return roots;
    }

    private static double bisect(MathParser.Fn f, double a, double b) {
        double fa = f.eval(a);
        for (int i = 0; i < 100; i++) {
            double m = (a + b) / 2, fm = f.eval(m);
            if (fm == 0) return m;
            if (fa * fm < 0) {
                b = m;
            } else {
                a = m;
                fa = fm;
            }
        }
        return (a + b) / 2;
    }

    private static void addRoot(List<Double> roots, double x) {
        for (double r : roots) {
            if (Math.abs(r - x) < 1e-7 * (1 + Math.abs(x))) return;
        }
        roots.add(x);
    }

    /** Степень полинома по конечным разностям в целых точках; −1 если не полином. */
    static int polynomialDegree(MathParser.Fn f) {
        double[] v = new double[9];
        for (int i = 0; i < 9; i++) {
            try {
                v[i] = f.eval(i);
            } catch (RuntimeException e) {
                return -1;
            }
            if (!finite(v[i])) return -1;
        }
        double scale = 1;
        for (double t : v) scale = Math.max(scale, Math.abs(t));
        double[] d = v.clone();
        for (int k = 1; k <= 8; k++) {
            double[] next = new double[d.length - 1];
            boolean zero = true;
            for (int i = 0; i < next.length; i++) {
                next[i] = d[i + 1] - d[i];
                if (Math.abs(next[i]) > 1e-8 * scale) zero = false;
            }
            if (zero) return k - 1;
            d = next;
        }
        return -1;
    }

    private static boolean finite(double v) {
        return !Double.isNaN(v) && !Double.isInfinite(v);
    }

    static String sub(int i) {
        String digits = "₀₁₂₃₄₅₆₇₈₉";
        StringBuilder sb = new StringBuilder();
        for (char c : String.valueOf(i).toCharArray()) sb.append(digits.charAt(c - '0'));
        return sb.toString();
    }

    public static String fmt(double v) {
        if (Double.isNaN(v)) return "не определено";
        if (Double.isInfinite(v)) return v > 0 ? "∞" : "−∞";
        if (Math.abs(v) < 5e-11) return "0";
        String s = String.format(Locale.ROOT, "%.10g", v);
        if (s.contains("e")) return s.replace("-", "−");
        if (s.contains(".")) s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        return s.replace("-", "−");
    }
}
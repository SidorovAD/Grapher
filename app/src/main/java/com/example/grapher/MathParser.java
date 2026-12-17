package com.example.grapher;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Компилятор математических выражений в функцию от x (рекурсивный спуск).
 * Поддержка: + - * / ^, скобки, неявное умножение (2x, xsin(x)), десятичная запятая,
 * постфиксные ! (факториал) и % (процент), экспоненциальная запись 1.5E3,
 * функции sin cos tan asin acos atan sinh cosh tanh sqrt cbrt abs ln log exp
 * floor ceil sign round root nCr nPr gcd lcm min max rand,
 * константы pi, e, tau, переменные Ans и M, режим градусов DEG/RAD.
 */
public final class MathParser {

    public interface Fn {
        double eval(double x);
    }

    public static boolean degrees = false;
    public static double ans = 0;
    public static double m = 0;
    public static double y = 0, z = 0, w = 0;

    public static Fn compile(String input) {
        P p = new P(input == null ? "" : input);
        p.ws();
        if (p.end()) throw p.err("Пустое выражение");
        Fn f = p.expr();
        p.ws();
        if (!p.end()) throw p.err("Лишний символ «" + p.peek() + "»");
        return f;
    }

    private static final class P {
        final String s;
        int i;
        boolean commaDecimal = true;
        int absDepth;

        P(String s) {
            this.s = s;
        }

        boolean end() {
            return i >= s.length();
        }

        char peek() {
            return end() ? '\0' : s.charAt(i);
        }

        void ws() {
            while (!end() && Character.isWhitespace(s.charAt(i))) i++;
        }

        IllegalArgumentException err(String msg) {
            return new IllegalArgumentException(msg + " (позиция " + (i + 1) + ")");
        }

        boolean eat(char c) {
            ws();
            if (peek() == c) {
                i++;
                return true;
            }
            return false;
        }

        static boolean known(String n) {
            switch (n) {
                case "x": case "y": case "z": case "w": case "pi": case "tau": case "e": case "ans": case "m":
                case "sin": case "cos": case "tan":
                case "asin": case "acos": case "atan":
                case "sinh": case "cosh": case "tanh":
                case "sqrt": case "cbrt": case "abs": case "ln": case "log": case "exp":
                case "floor": case "ceil": case "sign": case "round": case "root":
                case "ncr": case "npr": case "gcd": case "lcm": case "min": case "max": case "rand":
                case "deriv": case "int":
                    return true;
                default:
                    return false;
            }
        }

        Fn expr() {
            Fn left = term();
            for (;;) {
                if (eat('+')) {
                    Fn l = left, r = term();
                    left = x -> l.eval(x) + r.eval(x);
                } else if (eat('-')) {
                    Fn l = left, r = term();
                    left = x -> l.eval(x) - r.eval(x);
                } else {
                    return left;
                }
            }
        }

        Fn term() {
            Fn left = unary();
            for (;;) {
                if (eat('*')) {
                    Fn l = left, r = unary();
                    left = x -> l.eval(x) * r.eval(x);
                } else if (eat('/')) {
                    Fn l = left, r = unary();
                    left = x -> l.eval(x) / r.eval(x);
                } else {
                    ws();
                    char c = peek();
                    if (c == '|' && absDepth == 0) {
                        Fn l = left, r = unary();
                        left = x -> l.eval(x) * r.eval(x);
                    } else if (Character.isDigit(c) || Character.isLetter(c) || c == '(') {
                        Fn l = left, r = unary();
                        left = x -> l.eval(x) * r.eval(x);
                    } else {
                        return left;
                    }
                }
            }
        }

        Fn unary() {
            if (eat('-')) {
                Fn a = unary();
                return x -> -a.eval(x);
            }
            if (eat('+')) return unary();
            return power();
        }

        Fn power() {
            Fn base = atom();
            for (;;) {
                if (eat('!')) {
                    Fn b = base;
                    base = x -> factorial(b.eval(x));
                } else if (eat('%')) {
                    Fn b = base;
                    base = x -> b.eval(x) / 100;
                } else {
                    break;
                }
            }
            if (eat('^')) {
                Fn e = unary();
                Fn b = base;
                return x -> Math.pow(b.eval(x), e.eval(x));
            }
            return base;
        }

        Fn atom() {
            ws();
            char c = peek();
            if (c == '|') {
                i++;
                absDepth++;
                Fn inner = expr();
                if (!eat('|')) throw err("Ожидалась закрывающая «|»");
                absDepth--;
                return x -> Math.abs(inner.eval(x));
            }
            if (c == '(') {
                i++;
                Fn inner = expr();
                if (!eat(')')) throw err("Ожидалась «)»");
                return inner;
            }
            if (Character.isDigit(c) || c == '.' || (c == ',' && commaDecimal)) return number();
            if (Character.isLetter(c)) return name();
            throw err(c == '\0' ? "Выражение оборвалось" : "Непонятный символ «" + c + "»");
        }

        Fn number() {
            int start = i;
            boolean dot = false;
            while (!end()) {
                char c = peek();
                if (Character.isDigit(c)) {
                    i++;
                } else if ((c == '.' || (c == ',' && commaDecimal)) && !dot) {
                    dot = true;
                    i++;
                } else {
                    break;
                }
            }
            if (peek() == 'E') {
                i++;
                if (peek() == '+' || peek() == '-') i++;
                if (!Character.isDigit(peek())) throw err("После E ожидались цифры");
                while (!end() && Character.isDigit(peek())) i++;
            }
            String t = s.substring(start, i).replace(',', '.');
            final double v;
            try {
                v = Double.parseDouble(t);
            } catch (NumberFormatException e) {
                throw err("Некорректное число");
            }
            return x -> v;
        }

        Fn name() {
            int start = i;
            while (!end() && (Character.isLetter(peek()) || Character.isDigit(peek()))) i++;
            String n = s.substring(start, i).toLowerCase(Locale.ROOT);
            if (!known(n)) {
                for (int len = n.length() - 1; len >= 1; len--) {
                    String pre = n.substring(0, len);
                    if (known(pre)) {
                        n = pre;
                        i = start + len;
                        break;
                    }
                }
            }
            switch (n) {
                case "x": return x -> x;
                case "y": return x -> y;
                case "z": return x -> z;
                case "w": return x -> w;
                case "pi": return x -> Math.PI;
                case "tau": return x -> 2 * Math.PI;
                case "e": return x -> Math.E;
                case "ans": return x -> ans;
                case "m": return x -> m;
                default: break;
            }
            if (!eat('(')) throw err("После «" + n + "» ожидалась «(»");
            boolean sep = n.equals("ncr") || n.equals("npr") || n.equals("gcd") || n.equals("lcm")
                    || n.equals("root") || n.equals("round") || n.equals("min") || n.equals("max")
                    || n.equals("deriv") || n.equals("int");
            boolean oldComma = commaDecimal;
            commaDecimal = !sep;
            List<Fn> args = new ArrayList<>();
            args.add(expr());
            while (sep && eat(',')) args.add(expr());
            if (!eat(')')) throw err("Ожидалась «)»");
            commaDecimal = oldComma;
            int k = args.size();
            Fn a = args.get(0);
            Fn b = k > 1 ? args.get(1) : null;
            Fn c3 = k > 2 ? args.get(2) : null;
            switch (n) {
                case "sin": need(k, 1); return x -> Math.sin(in(a.eval(x)));
                case "cos": need(k, 1); return x -> Math.cos(in(a.eval(x)));
                case "tan": need(k, 1); return x -> Math.tan(in(a.eval(x)));
                case "asin": need(k, 1); return x -> out(Math.asin(a.eval(x)));
                case "acos": need(k, 1); return x -> out(Math.acos(a.eval(x)));
                case "atan": need(k, 1); return x -> out(Math.atan(a.eval(x)));
                case "sinh": need(k, 1); return x -> Math.sinh(a.eval(x));
                case "cosh": need(k, 1); return x -> Math.cosh(a.eval(x));
                case "tanh": need(k, 1); return x -> Math.tanh(a.eval(x));
                case "sqrt": need(k, 1); return x -> Math.sqrt(a.eval(x));
                case "cbrt": need(k, 1); return x -> Math.cbrt(a.eval(x));
                case "abs": need(k, 1); return x -> Math.abs(a.eval(x));
                case "ln": need(k, 1); return x -> Math.log(a.eval(x));
                case "log": need(k, 1); return x -> Math.log10(a.eval(x));
                case "exp": need(k, 1); return x -> Math.exp(a.eval(x));
                case "floor": need(k, 1); return x -> Math.floor(a.eval(x));
                case "ceil": need(k, 1); return x -> Math.ceil(a.eval(x));
                case "sign": need(k, 1); return x -> Math.signum(a.eval(x));
                case "rand": need(k, 0); return x -> Math.random();
                case "deriv": need(k, 2); return x -> Calculus.derivative(a, b.eval(x));
                case "int": need(k, 3); return x -> Calculus.integral(a, b.eval(x), c3.eval(x));
                case "round":
                    if (k == 1) return x -> (double) Math.round(a.eval(x));
                    need(k, 2);
                    return x -> {
                        double p = Math.pow(10, Math.round(b.eval(x)));
                        return Math.round(a.eval(x) * p) / p;
                    };
                case "root": need(k, 2); return x -> root(a.eval(x), b.eval(x));
                case "ncr": need(k, 2); return x -> nCr(a.eval(x), b.eval(x));
                case "npr": need(k, 2); return x -> nPr(a.eval(x), b.eval(x));
                case "gcd": need(k, 2); return x -> gcd(a.eval(x), b.eval(x));
                case "lcm": need(k, 2); return x -> lcm(a.eval(x), b.eval(x));
                case "min": {
                    Fn[] all = args.toArray(new Fn[0]);
                    return x -> {
                        double r = Double.POSITIVE_INFINITY;
                        for (Fn f : all) r = Math.min(r, f.eval(x));
                        return r;
                    };
                }
                case "max": {
                    Fn[] all = args.toArray(new Fn[0]);
                    return x -> {
                        double r = Double.NEGATIVE_INFINITY;
                        for (Fn f : all) r = Math.max(r, f.eval(x));
                        return r;
                    };
                }
                default: throw err("Неизвестная функция «" + n + "»");
            }
        }

        void need(int got, int want) {
            if (got != want) throw err("Ожидалось аргументов: " + want + ", получено " + got);
        }

        double in(double v) {
            return degrees ? Math.toRadians(v) : v;
        }

        double out(double v) {
            return degrees ? Math.toDegrees(v) : v;
        }
    }

    static double factorial(double v) {
        if (Double.isNaN(v) || v < 0 || v > 170 || v != Math.rint(v)) return Double.NaN;
        double r = 1;
        for (int i = 2; i <= (int) v; i++) r *= i;
        return r;
    }

    static double root(double y, double x) {
        if (y == 0) return Double.NaN;
        if (x >= 0) return Math.pow(x, 1 / y);
        if (y == Math.rint(y) && ((long) y) % 2 != 0) return -Math.pow(-x, 1 / y);
        return Double.NaN;
    }

    static double nCr(double n, double r) {
        if (n != Math.rint(n) || r != Math.rint(r) || n < 0 || r < 0 || r > n || n > 1e6) return Double.NaN;
        long nn = (long) n, rr = (long) r;
        rr = Math.min(rr, nn - rr);
        double res = 1;
        for (long i = 1; i <= rr; i++) res = res * (nn - rr + i) / i;
        return Math.rint(res);
    }

    static double nPr(double n, double r) {
        if (n != Math.rint(n) || r != Math.rint(r) || n < 0 || r < 0 || r > n || n > 1e6) return Double.NaN;
        double res = 1;
        for (long i = (long) n - (long) r + 1; i <= (long) n; i++) res *= i;
        return res;
    }

    static double gcd(double a, double b) {
        long x = Math.abs(Math.round(a)), y = Math.abs(Math.round(b));
        while (y != 0) {
            long t = x % y;
            x = y;
            y = t;
        }
        return x;
    }

    static double lcm(double a, double b) {
        long x = Math.abs(Math.round(a)), y = Math.abs(Math.round(b));
        if (x == 0 || y == 0) return 0;
        return (double) (x / (long) gcd(x, y)) * y;
    }
}
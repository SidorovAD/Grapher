package com.example.grapher;

import java.math.BigDecimal;
import java.util.Locale;

/** Точная дробь на long: знаменатель всегда положителен, знак в числителе. */
public final class Fraction {
    public final long num;
    public final long den;

    public Fraction(long num, long den) {
        if (den == 0) throw new IllegalArgumentException("Знаменатель не может быть нулём");
        if (den < 0) {
            if (num == Long.MIN_VALUE || den == Long.MIN_VALUE) throw tooBig();
            num = -num;
            den = -den;
        }
        long g = gcd(num, den);
        this.num = num / g;
        this.den = den / g;
    }

    public static Fraction of(long num, long den) {
        return new Fraction(num, den);
    }

    // Знаковый Евклид: Math.abs(Long.MIN_VALUE) переполняется, а остаток по модулю — нет.
    public static long gcd(long a, long b) {
        while (b != 0) {
            long t = a % b;
            a = b;
            b = t;
        }
        return Math.abs(a);
    }

    public Fraction add(Fraction o) {
        long g = gcd(den, o.den);
        long d1 = den / g;
        try {
            long n = Math.addExact(Math.multiplyExact(num, o.den / g), Math.multiplyExact(o.num, d1));
            long d = Math.multiplyExact(d1, o.den);
            return new Fraction(n, d);
        } catch (ArithmeticException e) {
            throw tooBig();
        }
    }

    public Fraction sub(Fraction o) {
        long g = gcd(den, o.den);
        long d1 = den / g;
        try {
            long n = Math.subtractExact(Math.multiplyExact(num, o.den / g), Math.multiplyExact(o.num, d1));
            long d = Math.multiplyExact(d1, o.den);
            return new Fraction(n, d);
        } catch (ArithmeticException e) {
            throw tooBig();
        }
    }

    public Fraction mul(Fraction o) {
        long g1 = gcd(num, o.den);
        long g2 = gcd(o.num, den);
        try {
            long n = Math.multiplyExact(num / g1, o.num / g2);
            long d = Math.multiplyExact(den / g2, o.den / g1);
            return new Fraction(n, d);
        } catch (ArithmeticException e) {
            throw tooBig();
        }
    }

    public Fraction div(Fraction o) {
        if (o.num == 0) throw new IllegalArgumentException("Деление на ноль");
        long g1 = gcd(num, o.num);
        long g2 = gcd(den, o.den);
        try {
            long n = Math.multiplyExact(num / g1, o.den / g2);
            long d = Math.multiplyExact(den / g2, o.num / g1);
            return new Fraction(n, d);
        } catch (ArithmeticException e) {
            throw tooBig();
        }
    }

    public String asFraction() {
        return den == 1 ? Long.toString(num) : num + "/" + den;
    }

    public String asMixed() {
        if (den == 1) return asFraction();
        long whole = num / den;
        if (whole == 0) return asFraction();
        long rem = num % den;
        if (rem < 0) rem = -rem;
        return whole + " " + rem + "/" + den;
    }

    public String asDecimal() {
        long d = den;
        while (d % 2 == 0) d /= 2;
        while (d % 5 == 0) d /= 5;
        if (d == 1) {
            String exact = new BigDecimal(num).divide(new BigDecimal(den)).toPlainString();
            if (exact.length() <= 24) return exact;
        }
        return trimG(String.format(Locale.ROOT, "%.10g", (double) num / den));
    }

    private static String trimG(String s) {
        int e = s.indexOf('e');
        String mant = e < 0 ? s : s.substring(0, e);
        String exp = e < 0 ? "" : s.substring(e);
        if (mant.indexOf('.') >= 0) {
            mant = mant.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return mant + exp;
    }

    private static IllegalArgumentException tooBig() {
        return new IllegalArgumentException("Слишком большие числа");
    }
}

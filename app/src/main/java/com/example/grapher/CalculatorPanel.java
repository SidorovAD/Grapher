package com.example.grapher;

import android.content.Context;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Инженерный калькулятор в духе Casio fx-991CW / TI-84: 2nd-слой, DEG/RAD, Ans, память, история. */
public class CalculatorPanel extends LinearLayout {
    private final Context c;
    private TextView exprView, resultView;
    private LinearLayout keypad;
    private LinearLayout historyBox;
    private LinearLayout historyList;
    private Button secondBtn, degBtn;
    private final List<Button> dualKeys = new ArrayList<>();
    private final List<String[]> dualLabels = new ArrayList<>();
    private final List<String[]> dualTokens = new ArrayList<>();
    private boolean second, justEval, historyShown;
    private String expr = "";
    private final List<String[]> history = new ArrayList<>();

    private static final String[] BACK_TOKENS = {
            "deriv(", "int(", "rand()", "sqrt(", "cbrt(", "root(", "asin(", "acos(", "atan(",
            "sinh(", "cosh(", "tanh(", "sin(", "cos(", "tan(", "abs(", "exp(", "log(", "ln(",
            "nCr(", "nPr(", "gcd(", "^(-1)", "10^(", "Ans", "pi", "^2", "^3"
    };

    public CalculatorPanel(Context context) {
        super(context);
        c = context;
        setOrientation(VERTICAL);
        build();
        refresh();
    }

    private void build() {
        LinearLayout display = Ui.card(c);
        exprView = Ui.label(c, "", 15, R.color.dim);
        exprView.setGravity(Gravity.END);
        exprView.setSingleLine(false);
        exprView.setMaxLines(2);
        display.addView(exprView);
        resultView = Ui.title(c, "0", 32);
        resultView.setGravity(Gravity.END);
        resultView.setPadding(0, Ui.dp(c, 6), 0, 0);
        display.addView(resultView);
        addView(display);

        keypad = new LinearLayout(c);
        keypad.setOrientation(VERTICAL);
        LayoutParams kpLp = new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f);
        kpLp.topMargin = Ui.dp(c, 10);
        keypad.setLayoutParams(kpLp);

        row2nd();
        fnRow(new String[]{"sin", "cos", "tan", "π", "÷"},
                new String[]{"asin", "acos", "atan", "e", "÷"},
                new String[]{"sin(", "cos(", "tan(", "pi", "/"},
                new String[]{"asin(", "acos(", "atan(", "e", "/"});
        fnRow(new String[]{"ln", "log", "x²", "xʸ", "×"},
                new String[]{"eˣ", "10ˣ", "x³", "ʸ√x", "×"},
                new String[]{"ln(", "log(", "^2", "^", "*"},
                new String[]{"exp(", "10^(", "^3", "root(", "*"});
        fnRow(new String[]{"√", "1/x", "x!", "nCr", "−"},
                new String[]{"∛", "|x|", "nPr", "gcd", "−"},
                new String[]{"sqrt(", "^(-1)", "!", "nCr(", "-"},
                new String[]{"cbrt(", "abs(", "nPr(", "gcd(", "-"});
        plainRow(new String[]{"d/dx", "∫", ",", "x", "rand"},
                new String[]{"deriv(", "int(", ",", "x", "rand()"});
        plainRow(new String[]{"7", "8", "9", "(", ")"}, new String[]{"7", "8", "9", "(", ")"});
        plainRow(new String[]{"4", "5", "6", "+", "Ans"}, new String[]{"4", "5", "6", "+", "Ans"});

        bottomRows();
        addView(keypad);

        historyBox = new LinearLayout(c);
        historyBox.setOrientation(VERTICAL);
        historyBox.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        historyBox.setVisibility(GONE);
        LinearLayout memRow = new LinearLayout(c);
        memRow.setOrientation(HORIZONTAL);
        String[] memLabels = {"MR", "M+", "M−", "MC", "Очистить"};
        for (int i = 0; i < memLabels.length; i++) {
            final int idx = i;
            Button b = Ui.chip(c, memLabels[i]);
            b.setTextSize(12);
            b.setOnClickListener(v -> {
                if (idx == 0) append(plain(MathParser.m));
                else if (idx == 1) memory(1);
                else if (idx == 2) memory(-1);
                else if (idx == 3) {
                    MathParser.m = 0;
                    toast("Память очищена");
                } else {
                    history.clear();
                    renderHistory();
                }
            });
            memRow.addView(b, Ui.weightLp(c, i == 0 ? 0 : 6, 0));
        }
        historyBox.addView(memRow);
        ScrollView scroll = new ScrollView(c);
        scroll.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        historyList = new LinearLayout(c);
        historyList.setOrientation(VERTICAL);
        scroll.addView(historyList);
        LinearLayout.LayoutParams slp = (LayoutParams) scroll.getLayoutParams();
        slp.topMargin = Ui.dp(c, 8);
        historyBox.addView(scroll);
        addView(historyBox);
    }

    private void row2nd() {
        LinearLayout row = newRow();
        secondBtn = key("2nd", Kind.TOGGLE);
        secondBtn.setOnClickListener(v -> {
            second = !second;
            applySecond();
        });
        addBtn(row, secondBtn);
        degBtn = key("DEG", Kind.TOGGLE);
        degBtn.setOnClickListener(v -> {
            MathParser.degrees = !MathParser.degrees;
            degBtn.setText(MathParser.degrees ? "RAD" : "DEG");
            refresh();
        });
        addBtn(row, degBtn);
        Button hist = key("HIST", Kind.FUNC);
        hist.setOnClickListener(v -> {
            historyShown = !historyShown;
            historyBox.setVisibility(historyShown ? VISIBLE : GONE);
            keypad.setVisibility(historyShown ? GONE : VISIBLE);
            if (historyShown) renderHistory();
        });
        addBtn(row, hist);
        Button back = key("⌫", Kind.AMBER);
        back.setOnClickListener(v -> backspace());
        addBtn(row, back);
        Button ac = key("AC", Kind.DANGER);
        ac.setOnClickListener(v -> {
            expr = "";
            justEval = false;
            refresh();
        });
        addBtn(row, ac);
        keypad.addView(row);
    }

    private void fnRow(String[] base, String[] alt, String[] tokBase, String[] tokAlt) {
        LinearLayout row = newRow();
        for (int i = 0; i < 5; i++) {
            final int idx = dualKeys.size();
            Button b = key(base[i], i == 4 ? Kind.OP : Kind.FUNC);
            b.setOnClickListener(v -> append(second ? dualTokens.get(idx)[1] : dualTokens.get(idx)[0]));
            dualKeys.add(b);
            dualLabels.add(new String[]{base[i], alt[i]});
            dualTokens.add(new String[]{tokBase[i], tokAlt[i]});
            addBtn(row, b);
        }
        keypad.addView(row);
    }

    private void plainRow(String[] labels, String[] tokens) {
        LinearLayout row = newRow();
        for (int i = 0; i < 5; i++) {
            final String tok = tokens[i];
            Kind kind = Character.isDigit(labels[i].charAt(0)) ? Kind.DIGIT
                    : (labels[i].equals("+") ? Kind.OP : Kind.FUNC);
            Button b = key(labels[i], kind);
            b.setOnClickListener(v -> append(tok));
            addBtn(row, b);
        }
        keypad.addView(row);
    }

    private void bottomRows() {
        LinearLayout bottom = new LinearLayout(c);
        bottom.setOrientation(HORIZONTAL);
        bottom.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 2f));
        LinearLayout left = new LinearLayout(c);
        left.setOrientation(VERTICAL);
        left.setLayoutParams(new LayoutParams(0, LayoutParams.MATCH_PARENT, 4f));

        LinearLayout r1 = newRow();
        Button b1 = key("1", Kind.DIGIT);
        b1.setOnClickListener(v -> append("1"));
        addBtn(r1, b1);
        Button b2 = key("2", Kind.DIGIT);
        b2.setOnClickListener(v -> append("2"));
        addBtn(r1, b2);
        Button b3 = key("3", Kind.DIGIT);
        b3.setOnClickListener(v -> append("3"));
        addBtn(r1, b3);
        Button be = key("E", Kind.FUNC);
        be.setOnClickListener(v -> append("E"));
        addBtn(r1, be);
        left.addView(r1);

        LinearLayout r2 = newRow();
        Button b0 = key("0", Kind.DIGIT);
        b0.setOnClickListener(v -> append("0"));
        addBtn(r2, b0);
        Button bd = key(".", Kind.DIGIT);
        bd.setOnClickListener(v -> append("."));
        addBtn(r2, bd);
        Button bp = key("%", Kind.FUNC);
        bp.setOnClickListener(v -> append("%"));
        addBtn(r2, bp);
        Button bm = key("M+", Kind.FUNC);
        bm.setOnClickListener(v -> memory(1));
        addBtn(r2, bm);
        left.addView(r2);

        bottom.addView(left);
        Button eq = key("=", Kind.EQUAL);
        eq.setOnClickListener(v -> equals());
        addBtn(bottom, eq);
        keypad.addView(bottom);
    }

    private enum Kind { DIGIT, OP, FUNC, TOGGLE, AMBER, DANGER, EQUAL }

    private Button key(String text, Kind kind) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setStateListAnimator(null);
        b.setMinWidth(0);
        b.setMinHeight(0);
        b.setPadding(0, 0, 0, 0);
        switch (kind) {
            case DIGIT:
                b.setTextSize(18);
                b.setTextColor(c.getColor(R.color.text));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case OP:
                b.setTextSize(18);
                b.setTextColor(c.getColor(R.color.accent2));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case FUNC:
                b.setTextSize(14);
                b.setTextColor(c.getColor(R.color.dim));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case TOGGLE:
                b.setTextSize(13);
                b.setTypeface(null, Typeface.BOLD);
                b.setTextColor(c.getColor(R.color.accent2));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case AMBER:
                b.setTextSize(16);
                b.setTextColor(c.getColor(R.color.accent2));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case DANGER:
                b.setTextSize(15);
                b.setTypeface(null, Typeface.BOLD);
                b.setTextColor(c.getColor(R.color.accent));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                break;
            case EQUAL:
                b.setTextSize(22);
                b.setTypeface(null, Typeface.BOLD);
                b.setTextColor(c.getColor(R.color.text));
                b.setBackground(Ui.rounded(c, c.getColor(R.color.accent), 12));
                break;
        }
        return b;
    }

    private LinearLayout newRow() {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(HORIZONTAL);
        row.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        return row;
    }

    private void addBtn(LinearLayout row, Button b) {
        LayoutParams lp = new LayoutParams(0, LayoutParams.MATCH_PARENT, 1f);
        lp.setMargins(Ui.dp(c, 3), Ui.dp(c, 3), Ui.dp(c, 3), Ui.dp(c, 3));
        b.setLayoutParams(lp);
        row.addView(b);
    }

    private void applySecond() {
        for (int i = 0; i < dualKeys.size(); i++) {
            Button b = dualKeys.get(i);
            b.setText(second ? dualLabels.get(i)[1] : dualLabels.get(i)[0]);
            b.setTextColor(c.getColor(second ? R.color.accent2 : (i % 5 == 4 ? R.color.accent2 : R.color.dim)));
        }
        secondBtn.setBackground(Ui.rounded(c, c.getColor(second ? R.color.accent2 : R.color.chip), 12));
        secondBtn.setTextColor(c.getColor(second ? R.color.card : R.color.accent2));
    }

    private void append(String tok) {
        if (justEval) {
            char first = tok.charAt(0);
            boolean continues = first == '+' || first == '-' || first == '*' || first == '/'
                    || first == '^' || first == '!' || first == '%';
            expr = continues ? "Ans" : "";
            justEval = false;
        }
        expr += tok;
        refresh();
    }

    private void backspace() {
        justEval = false;
        for (String t : BACK_TOKENS) {
            if (expr.endsWith(t)) {
                expr = expr.substring(0, expr.length() - t.length());
                refresh();
                return;
            }
        }
        if (!expr.isEmpty()) expr = expr.substring(0, expr.length() - 1);
        refresh();
    }

    private void equals() {
        Double v = currentValue();
        if (v == null || v.isNaN() || v.isInfinite()) {
            resultView.setText("Ошибка");
            resultView.setTextColor(c.getColor(R.color.accent));
            return;
        }
        MathParser.ans = v;
        history.add(0, new String[]{pretty(expr), plain(v), EquationSolver.fmt(v)});
        if (history.size() > 50) history.remove(history.size() - 1);
        justEval = true;
        resultView.setTextColor(c.getColor(R.color.text));
        resultView.setText(EquationSolver.fmt(v));
        if (historyShown) renderHistory();
    }

    private void memory(int sign) {
        Double v = currentValue();
        if (v == null || v.isNaN() || v.isInfinite()) {
            toast("Нет значения для памяти");
            return;
        }
        MathParser.m += sign * v;
        toast("M = " + EquationSolver.fmt(MathParser.m));
    }

    private Double currentValue() {
        if (expr.trim().isEmpty()) return null;
        try {
            MathParser.Fn f = MathParser.compile(expr);
            return f.eval(0);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private void refresh() {
        exprView.setText(pretty(expr));
        Double v = currentValue();
        if (expr.trim().isEmpty()) {
            resultView.setText("0");
            resultView.setTextColor(c.getColor(R.color.text));
        } else if (v == null) {
            resultView.setText("…");
            resultView.setTextColor(c.getColor(R.color.faint));
        } else if (v.isNaN() || v.isInfinite()) {
            resultView.setText("не определено");
            resultView.setTextColor(c.getColor(R.color.faint));
        } else {
            resultView.setText(EquationSolver.fmt(v));
            resultView.setTextColor(c.getColor(R.color.text));
        }
    }

    private void renderHistory() {
        historyList.removeAllViews();
        if (history.isEmpty()) {
            historyList.addView(Ui.label(c, "История пуста — нажмите «=», чтобы сохранить пример", 13, R.color.faint));
            return;
        }
        for (String[] h : history) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackground(Ui.rounded(c, c.getColor(R.color.card), 12));
            row.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
            TextView e = Ui.label(c, h[0], 13, R.color.dim);
            e.setSingleLine(true);
            TextView r = Ui.title(c, h[2], 15);
            row.addView(e, Ui.weightLp(c, 0, 0));
            row.addView(r);
            row.setOnClickListener(v -> append(h[1]));
            LinearLayout.LayoutParams lp = Ui.rowLp(c, 0, 6);
            row.setLayoutParams(lp);
            historyList.addView(row);
        }
    }

    private void toast(String msg) {
        Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
    }

    static String plain(double v) {
        if (v == Math.rint(v) && Math.abs(v) < 1e15) return String.valueOf((long) v);
        return String.format(Locale.ROOT, "%.10g", v);
    }

    static String pretty(String s) {
        return s.replace("deriv(", "d/dx(")
                .replace("int(", "∫(")
                .replace("sqrt(", "√(")
                .replace("cbrt(", "∛(")
                .replace("root(", "ʸ√(")
                .replace("pi", "π")
                .replace("*", "×")
                .replace("/", "÷")
                .replace("-", "−");
    }
}
package com.example.grapher;

import android.content.Context;
import android.graphics.Typeface;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Решение уравнений f(x)=g(x) и систем линейных уравнений 2–4 неизвестных. */
public class SolverPanel extends LinearLayout {
    private static final String[] VARS = {"x", "y", "z", "w"};

    private final Context c;
    private LinearLayout eqCard, sysCard;
    private Button tabEq, tabSys;
    private EditText eqInput;
    private TextView eqResult, sysResult;
    private LinearLayout sysRows;
    private EditText[] sysInputs;
    private int sysSize = 2;
    private final Button[] sizeChips = new Button[3];

    public SolverPanel(Context context) {
        super(context);
        c = context;
        setOrientation(VERTICAL);
        build();
    }

    private void build() {
        LinearLayout tabs = new LinearLayout(c);
        tabs.setOrientation(HORIZONTAL);
        tabEq = Ui.chip(c, "Уравнение");
        tabSys = Ui.chip(c, "Система");
        tabEq.setOnClickListener(v -> setTab(true));
        tabSys.setOnClickListener(v -> setTab(false));
        tabs.addView(tabEq, Ui.weightLp(c, 0, 0));
        tabs.addView(tabSys, Ui.weightLp(c, 8, 0));
        addView(tabs);

        eqCard = Ui.card(c);
        eqCard.setLayoutParams(Ui.rowLp(c, 0, 10));
        eqInput = field("x^2 - 5x + 6 = 0");
        eqCard.addView(eqInput, Ui.rowLp(c, 0, 8));
        Button solve = Ui.primary(c, "Решить");
        solve.setOnClickListener(v -> solveEquation());
        eqCard.addView(solve, Ui.rowLp(c, 0, 10));
        addView(eqCard);

        eqResult = Ui.label(c, "", 14, R.color.faint);
        eqResult.setTypeface(Typeface.MONOSPACE);
        LinearLayout eqResCard = Ui.card(c);
        eqResCard.setLayoutParams(Ui.rowLp(c, 0, 10));
        eqResCard.addView(eqResult);
        addView(eqResCard);

        sysCard = Ui.card(c);
        sysCard.setLayoutParams(Ui.rowLp(c, 0, 10));
        sysCard.setVisibility(GONE);
        LinearLayout sizes = new LinearLayout(c);
        sizes.setOrientation(HORIZONTAL);
        for (int i = 0; i < 3; i++) {
            final int n = i + 2;
            Button chip = Ui.chip(c, n + " неизвестных");
            chip.setOnClickListener(v -> {
                sysSize = n;
                styleSizes();
                buildSysRows();
            });
            sizeChips[i] = chip;
            sizes.addView(chip, Ui.weightLp(c, i == 0 ? 0 : 8, 0));
        }
        sysCard.addView(sizes, Ui.rowLp(c, 0, 8));
        sysRows = new LinearLayout(c);
        sysRows.setOrientation(VERTICAL);
        sysCard.addView(sysRows, Ui.rowLp(c, 0, 8));
        Button solveSys = Ui.primary(c, "Решить систему");
        solveSys.setOnClickListener(v -> solveSystem());
        sysCard.addView(solveSys, Ui.rowLp(c, 0, 10));
        sysResult = Ui.label(c, "", 14, R.color.text);
        sysResult.setTypeface(Typeface.MONOSPACE);
        sysCard.addView(sysResult, Ui.rowLp(c, 0, 8));
        addView(sysCard);

        styleSizes();
        buildSysRows();
        setTab(true);
    }

    private void setTab(boolean equation) {
        eqCard.setVisibility(equation ? VISIBLE : GONE);
        sysCard.setVisibility(equation ? GONE : VISIBLE);
        styleTab(tabEq, equation);
        styleTab(tabSys, !equation);
    }

    private void styleTab(Button b, boolean active) {
        b.setBackground(Ui.rounded(c, c.getColor(active ? R.color.accent : R.color.chip), 12));
        b.setTextColor(c.getColor(active ? R.color.text : R.color.dim));
        b.setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void styleSizes() {
        for (int i = 0; i < 3; i++) {
            boolean active = i + 2 == sysSize;
            sizeChips[i].setBackground(Ui.rounded(c, c.getColor(active ? R.color.accent2 : R.color.chip), 12));
            sizeChips[i].setTextColor(c.getColor(active ? R.color.card : R.color.dim));
        }
    }

    private void buildSysRows() {
        sysRows.removeAllViews();
        sysInputs = new EditText[sysSize];
        String hint = sysSize == 2 ? "2x + 3y = 5" : sysSize == 3 ? "x + y + z = 6" : "x + y + z + w = 10";
        for (int i = 0; i < sysSize; i++) {
            EditText f = field(hint);
            f.setInputType(EditorInfo.TYPE_CLASS_TEXT | EditorInfo.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            f.setSingleLine(true);
            sysInputs[i] = f;
            sysRows.addView(f, Ui.rowLp(c, 0, i == 0 ? 0 : 8));
        }
        sysResult.setText("");
    }

    private EditText field(String hint) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setSingleLine(true);
        e.setTextSize(15);
        e.setTextColor(c.getColor(R.color.text));
        e.setHintTextColor(c.getColor(R.color.faint));
        e.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
        e.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        e.setImeOptions(EditorInfo.IME_ACTION_DONE);
        return e;
    }

    private void solveEquation() {
        try {
            String answer = EquationSolver.solve(eqInput.getText().toString(), -100, 100);
            eqResult.setText(answer);
            eqResult.setTextColor(c.getColor(R.color.text));
        } catch (IllegalArgumentException e) {
            eqResult.setText(e.getMessage());
            eqResult.setTextColor(c.getColor(R.color.accent));
        }
    }

    private void solveSystem() {
        try {
            String[] texts = new String[sysSize];
            for (int i = 0; i < sysSize; i++) {
                texts[i] = sysInputs[i].getText().toString().trim();
                if (texts[i].isEmpty()) throw new IllegalArgumentException("Заполните все уравнения");
            }
            double[][] a = new double[sysSize][sysSize];
            double[] b = new double[sysSize];
            double oldY = MathParser.y, oldZ = MathParser.z, oldW = MathParser.w;
            try {
                for (int i = 0; i < sysSize; i++) {
                    String[] parts = texts[i].split("=", -1);
                    if (parts.length != 2) {
                        throw new IllegalArgumentException("В уравнении " + (i + 1) + " должен быть один знак =");
                    }
                    String rhs = parts[1].trim();
                    MathParser.Fn l = MathParser.compile(parts[0].trim());
                    MathParser.Fn r = MathParser.compile(rhs.isEmpty() ? "0" : rhs);
                    MathParser.Fn f = t -> l.eval(t) - r.eval(t);
                    int eq = i + 1;
                    double c0 = evalAt(f, new double[4], eq);
                    double[] coef = new double[sysSize];
                    double scale = Math.abs(c0);
                    for (int j = 0; j < sysSize; j++) {
                        double[] e = new double[4];
                        e[j] = 1;
                        double fj = evalAt(f, e, eq);
                        coef[j] = fj - c0;
                        scale = Math.max(scale, Math.abs(fj));
                        e[j] = 2;
                        double f2 = evalAt(f, e, eq);
                        scale = Math.max(scale, Math.abs(f2));
                        if (Math.abs(f2 - c0 - 2 * coef[j]) >= 1e-9 * (1 + scale)) {
                            throw new IllegalArgumentException("Уравнение " + eq + " не линейное");
                        }
                    }
                    for (int j = 0; j < sysSize; j++) {
                        for (int k = j + 1; k < sysSize; k++) {
                            double[] e = new double[4];
                            e[j] = 1;
                            e[k] = 1;
                            double fij = evalAt(f, e, eq);
                            scale = Math.max(scale, Math.abs(fij));
                            if (Math.abs(fij - c0 - coef[j] - coef[k]) >= 1e-9 * (1 + scale)) {
                                throw new IllegalArgumentException("Уравнение " + eq + " не линейное");
                            }
                        }
                    }
                    for (int k = sysSize; k < 4; k++) {
                        double[] e = new double[4];
                        e[k] = 1;
                        if (Math.abs(evalAt(f, e, eq) - c0) >= 1e-9 * (1 + scale)) {
                            throw new IllegalArgumentException("В уравнении " + eq + " есть лишние неизвестные");
                        }
                    }
                    a[i] = coef;
                    b[i] = -c0;
                }
            } finally {
                MathParser.y = oldY;
                MathParser.z = oldZ;
                MathParser.w = oldW;
            }
            double[] sol = EquationSolver.solveLinear(a, b);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < sol.length; i++) {
                sb.append(VARS[i]).append(" = ").append(EquationSolver.fmt(sol[i])).append('\n');
            }
            sysResult.setText(sb.toString().trim());
            sysResult.setTextColor(c.getColor(R.color.text));
        } catch (IllegalArgumentException e) {
            sysResult.setText(e.getMessage());
            sysResult.setTextColor(c.getColor(R.color.accent));
        }
    }

    private static double evalAt(MathParser.Fn f, double[] v, int eq) {
        MathParser.y = v[1];
        MathParser.z = v[2];
        MathParser.w = v[3];
        double r = f.eval(v[0]);
        if (!Double.isFinite(r)) throw new IllegalArgumentException("Уравнение " + eq + " не линейное");
        return r;
    }
}
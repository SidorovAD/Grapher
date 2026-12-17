package com.example.grapher;

import android.content.Context;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Режим «Дроби»: точный калькулятор дробей в духе Casio fx-991CW. */
public class FractionsPanel extends LinearLayout {
    private static final String[] OPS = {"+", "−", "×", "÷"};

    private final Context c;
    private final Button[] opButtons = new Button[4];
    private int op;
    private EditText aNum, aDen, bNum, bDen;
    private TextView resultMain, resultMixed, resultDecimal, error, hint;

    public FractionsPanel(Context context) {
        super(context);
        c = context;
        setOrientation(VERTICAL);
        build();
        aNum.setText("1");
        aDen.setText("2");
        bNum.setText("1");
        bDen.setText("3");
    }

    private void build() {
        LinearLayout inputCard = Ui.card(c);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        aNum = field("1");
        aDen = field("2");
        bNum = field("1");
        bDen = field("2");
        row.addView(stack(aNum, aDen), Ui.weightLp(c, 0, 0));

        LinearLayout opsCol = new LinearLayout(c);
        opsCol.setOrientation(VERTICAL);
        opsCol.setGravity(Gravity.CENTER_HORIZONTAL);
        for (int i = 0; i < OPS.length; i++) {
            final int idx = i;
            Button b = Ui.chip(c, OPS[i]);
            b.setPadding(Ui.dp(c, 10), Ui.dp(c, 6), Ui.dp(c, 10), Ui.dp(c, 6));
            b.setOnClickListener(v -> {
                op = idx;
                styleOps();
                recompute();
            });
            LayoutParams blp = new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            if (i > 0) blp.topMargin = Ui.dp(c, 6);
            opsCol.addView(b, blp);
            opButtons[i] = b;
        }
        LayoutParams olp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        olp.leftMargin = Ui.dp(c, 10);
        olp.rightMargin = Ui.dp(c, 10);
        row.addView(opsCol, olp);

        row.addView(stack(bNum, bDen), Ui.weightLp(c, 0, 0));
        inputCard.addView(row);
        addView(inputCard);

        LinearLayout resultCard = Ui.card(c);
        resultMain = Ui.title(c, "", 28);
        resultMain.setGravity(Gravity.CENTER);
        resultCard.addView(resultMain);
        resultMixed = Ui.label(c, "", 14, R.color.dim);
        resultMixed.setPadding(0, Ui.dp(c, 6), 0, 0);
        resultCard.addView(resultMixed);
        resultDecimal = Ui.label(c, "", 14, R.color.dim);
        resultDecimal.setPadding(0, Ui.dp(c, 2), 0, 0);
        resultCard.addView(resultDecimal);
        error = Ui.label(c, "", 14, R.color.accent);
        error.setGravity(Gravity.CENTER);
        resultCard.addView(error);
        hint = Ui.label(c, "Заполните дроби", 12, R.color.faint);
        hint.setGravity(Gravity.CENTER);
        resultCard.addView(hint);
        addView(resultCard, Ui.rowLp(c, 0, 10));

        TextWatcher w = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void afterTextChanged(Editable s) {
                recompute();
            }
        };
        aNum.addTextChangedListener(w);
        aDen.addTextChangedListener(w);
        bNum.addTextChangedListener(w);
        bDen.addTextChangedListener(w);
        styleOps();
        recompute();
    }

    private EditText field(String hintText) {
        EditText e = new EditText(c);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        e.setGravity(Gravity.CENTER);
        e.setTextSize(18);
        e.setTextColor(c.getColor(R.color.text));
        e.setHintTextColor(c.getColor(R.color.faint));
        e.setHint(hintText);
        e.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
        e.setPadding(Ui.dp(c, 8), Ui.dp(c, 8), Ui.dp(c, 8), Ui.dp(c, 8));
        e.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        return e;
    }

    private LinearLayout stack(EditText num, EditText den) {
        LinearLayout s = new LinearLayout(c);
        s.setOrientation(VERTICAL);
        s.addView(num, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        View line = new View(c);
        line.setBackgroundColor(c.getColor(R.color.stroke));
        LayoutParams llp = new LayoutParams(LayoutParams.MATCH_PARENT, Ui.dp(c, 2));
        llp.topMargin = Ui.dp(c, 4);
        llp.bottomMargin = Ui.dp(c, 4);
        s.addView(line, llp);
        s.addView(den, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        return s;
    }

    private void styleOps() {
        for (int i = 0; i < opButtons.length; i++) {
            Button b = opButtons[i];
            if (i == op) {
                b.setBackground(Ui.rounded(c, c.getColor(R.color.accent2), 12));
                b.setTextColor(c.getColor(R.color.card));
                b.setTypeface(null, Typeface.BOLD);
            } else {
                b.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
                b.setTextColor(c.getColor(R.color.text));
                b.setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private void recompute() {
        String an = aNum.getText().toString().trim();
        String ad = aDen.getText().toString().trim();
        String bn = bNum.getText().toString().trim();
        String bd = bDen.getText().toString().trim();
        if (ad.isEmpty() || bd.isEmpty()) {
            showHint();
            return;
        }
        Long n1 = parse(an.isEmpty() ? "0" : an);
        Long d1 = parse(ad);
        Long n2 = parse(bn.isEmpty() ? "0" : bn);
        Long d2 = parse(bd);
        if (n1 == null || d1 == null || n2 == null || d2 == null) {
            showError("Только целые числа");
            return;
        }
        try {
            Fraction a = Fraction.of(n1, d1);
            Fraction b = Fraction.of(n2, d2);
            Fraction r;
            switch (op) {
                case 1: r = a.sub(b); break;
                case 2: r = a.mul(b); break;
                case 3: r = a.div(b); break;
                default: r = a.add(b);
            }
            showResult(r);
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private static Long parse(String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void showResult(Fraction r) {
        hint.setVisibility(GONE);
        error.setVisibility(GONE);
        resultMain.setText(r.asFraction());
        resultMain.setVisibility(VISIBLE);
        String mixed = r.asMixed();
        if (mixed.equals(r.asFraction())) {
            resultMixed.setVisibility(GONE);
        } else {
            resultMixed.setText("смешанное: " + mixed);
            resultMixed.setVisibility(VISIBLE);
        }
        resultDecimal.setText("десятичное: " + r.asDecimal());
        resultDecimal.setVisibility(VISIBLE);
    }

    private void showError(String msg) {
        resultMain.setVisibility(GONE);
        resultMixed.setVisibility(GONE);
        resultDecimal.setVisibility(GONE);
        hint.setVisibility(GONE);
        error.setText(msg);
        error.setVisibility(VISIBLE);
    }

    private void showHint() {
        resultMain.setVisibility(GONE);
        resultMixed.setVisibility(GONE);
        resultDecimal.setVisibility(GONE);
        error.setVisibility(GONE);
        hint.setVisibility(VISIBLE);
    }
}

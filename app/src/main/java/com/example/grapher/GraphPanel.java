package com.example.grapher;

import android.content.Context;
import android.graphics.Outline;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Режим «График функции»: ввод f(x), пресеты, интерактивный график. */
public class GraphPanel extends LinearLayout {
    private static final String[] PRESETS = {"x^2", "sin(x)", "x^3-3x", "1/x", "sqrt(x)", "tan(x)", "sin(x)/x", "|x|", "|x-2|"};

    private final Context c;
    private GraphView graphView;
    private EditText input;
    private TextView error;

    public GraphPanel(Context context) {
        super(context);
        c = context;
        setOrientation(VERTICAL);
        build();
        input.setText("sin(x)*x");
    }

    private void build() {
        LinearLayout inputCard = Ui.card(c);
        LinearLayout inputRow = new LinearLayout(c);
        inputRow.setOrientation(HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView fx = Ui.title(c, "f(x) =", 16);
        fx.setTextColor(c.getColor(R.color.accent));
        inputRow.addView(fx);
        input = new EditText(c);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setTextColor(c.getColor(R.color.text));
        input.setHintTextColor(c.getColor(R.color.faint));
        input.setHint("например: sin(x) * x");
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setBackground(Ui.rounded(c, c.getColor(R.color.chip), 12));
        input.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        inputRow.addView(input, Ui.weightLp(c, 10, 0));
        inputCard.addView(inputRow);
        error = Ui.label(c, "", 12, R.color.accent);
        error.setVisibility(GONE);
        error.setPadding(0, Ui.dp(c, 6), 0, 0);
        inputCard.addView(error);
        addView(inputCard);

        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int d) { }
            @Override public void afterTextChanged(Editable s) {
                applyExpression(s.toString());
            }
        });

        HorizontalScrollView presetsScroll = new HorizontalScrollView(c);
        presetsScroll.setHorizontalScrollBarEnabled(false);
        presetsScroll.setLayoutParams(Ui.rowLp(c, 0, 10));
        LinearLayout presetsRow = new LinearLayout(c);
        presetsRow.setOrientation(HORIZONTAL);
        for (String p : PRESETS) {
            Button chip = Ui.chip(c, p);
            chip.setOnClickListener(v -> {
                input.setText(p);
                input.setSelection(input.getText().length());
            });
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = Ui.dp(c, 6);
            chip.setLayoutParams(clp);
            presetsRow.addView(chip);
        }
        presetsScroll.addView(presetsRow);
        addView(presetsScroll);

        graphView = new GraphView(c);
        roundCard(graphView);
        LayoutParams gvLp = new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f);
        gvLp.topMargin = Ui.dp(c, 10);
        graphView.setLayoutParams(gvLp);
        addView(graphView);

        TextView hint = Ui.label(c, "Перетаскивание · щипок — зум · двойной тап — сброс", 11, R.color.faint);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, Ui.dp(c, 8), 0, 0);
        addView(hint);
    }

    private void applyExpression(String text) {
        if (text.trim().isEmpty()) {
            graphView.setFunction(null);
            error.setVisibility(GONE);
            return;
        }
        try {
            graphView.setFunction(MathParser.compile(text));
            error.setVisibility(GONE);
        } catch (IllegalArgumentException ex) {
            graphView.setFunction(null);
            error.setText(ex.getMessage());
            error.setVisibility(VISIBLE);
        }
    }

    private void roundCard(View v) {
        v.setBackground(Ui.cardBg(c));
        v.setClipToOutline(true);
        v.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Ui.dp(c, 16));
            }
        });
    }
}
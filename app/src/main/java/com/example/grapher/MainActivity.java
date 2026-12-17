package com.example.grapher;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Grapher: калькулятор, уравнения, график, физика — вкладки в стиле дашборда. */
public class MainActivity extends Activity {
    private static final String[] TABS = {"Калькулятор", "Дроби", "Уравнения", "График", "Физика"};

    private final TextView[] tabLabels = new TextView[TABS.length];
    private final View[] tabUnderlines = new View[TABS.length];
    private final View[] panels = new View[TABS.length];
    private int current = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
        select(0);
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getColor(R.color.bg));
        int pad = Ui.dp(this, 16);
        root.setPadding(pad, pad, pad, pad);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = Ui.title(this, "Grapher", 26);
        header.addView(title);
        TextView subtitle = Ui.label(this, "калькулятор · дроби · уравнения · графики", 12, R.color.dim);
        subtitle.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), 0, 0);
        header.addView(subtitle);
        root.addView(header);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setLayoutParams(Ui.rowLp(this, 0, 14));
        for (int i = 0; i < TABS.length; i++) {
            final int idx = i;
            LinearLayout tab = new LinearLayout(this);
            tab.setOrientation(LinearLayout.VERTICAL);
            tab.setGravity(Gravity.CENTER_HORIZONTAL);
            tab.setOnClickListener(v -> select(idx));
            TextView label = Ui.label(this, TABS[i], 14, R.color.dim);
            label.setGravity(Gravity.CENTER);
            label.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
            tab.addView(label);
            View underline = new View(this);
            underline.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 3)));
            tab.addView(underline);
            tabLabels[i] = label;
            tabUnderlines[i] = underline;
            tabs.addView(tab, Ui.weightLp(this, 0, 0));
        }
        root.addView(tabs);

        FrameLayout content = new FrameLayout(this);
        LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        contentLp.topMargin = Ui.dp(this, 12);
        content.setLayoutParams(contentLp);

        panels[0] = new CalculatorPanel(this);
        panels[1] = new FractionsPanel(this);
        panels[2] = new SolverPanel(this);
        panels[3] = new GraphPanel(this);
        panels[4] = new PhysicsPanel(this);
        for (View p : panels) {
            p.setLayoutParams(new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
            p.setVisibility(View.GONE);
            content.addView(p);
        }
        root.addView(content);
        setContentView(root);
    }

    private void select(int idx) {
        if (idx == current) return;
        current = idx;
        for (int i = 0; i < TABS.length; i++) {
            boolean active = i == idx;
            panels[i].setVisibility(active ? View.VISIBLE : View.GONE);
            tabLabels[i].setTextColor(getColor(active ? R.color.accent : R.color.dim));
            tabLabels[i].setTypeface(null, active ? Typeface.BOLD : Typeface.NORMAL);
            tabUnderlines[i].setBackgroundColor(getColor(active ? R.color.accent : R.color.bg));
        }
    }
}
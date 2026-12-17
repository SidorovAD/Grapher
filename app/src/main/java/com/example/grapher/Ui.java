package com.example.grapher;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Общие элементы UI в стиле референса: плоские скруглённые карточки, красный/янтарный акценты. */
final class Ui {
    private Ui() {
    }

    static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable rounded(Context c, int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    static GradientDrawable cardBg(Context c) {
        GradientDrawable g = rounded(c, c.getColor(R.color.card), 16);
        g.setStroke(dp(c, 1), c.getColor(R.color.stroke));
        return g;
    }

    static LinearLayout card(Context c) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(cardBg(c));
        card.setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14));
        return card;
    }

    static TextView title(Context c, String text, float sp) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(c.getColor(R.color.text));
        return tv;
    }

    static TextView label(Context c, String text, float sp, int color) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(sp);
        tv.setTextColor(c.getColor(color));
        return tv;
    }

    static Button button(Context c, String text, int bg, int fg, float sp, boolean bold) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(sp);
        if (bold) b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(c.getColor(fg));
        b.setBackground(rounded(c, c.getColor(bg), 12));
        b.setStateListAnimator(null);
        b.setPadding(dp(c, 10), dp(c, 10), dp(c, 10), dp(c, 10));
        b.setMinWidth(0);
        b.setMinHeight(0);
        return b;
    }

    static Button chip(Context c, String text) {
        return button(c, text, R.color.chip, R.color.text, 13, false);
    }

    static Button primary(Context c, String text) {
        return button(c, text, R.color.accent, R.color.text, 15, true);
    }

    static Button amber(Context c, String text) {
        return button(c, text, R.color.accent2, R.color.card, 15, true);
    }

    static Button ghost(Context c, String text) {
        Button b = button(c, text, R.color.card, R.color.dim, 14, false);
        GradientDrawable g = rounded(c, 0x00000000, 12);
        g.setStroke(dp(c, 1), c.getColor(R.color.stroke));
        b.setBackground(g);
        return b;
    }

    static LinearLayout.LayoutParams rowLp(Context c, float leftDp, float topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(c, leftDp);
        lp.topMargin = dp(c, topDp);
        return lp;
    }

    static LinearLayout.LayoutParams weightLp(Context c, float leftDp, float topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(c, leftDp);
        lp.topMargin = dp(c, topDp);
        return lp;
    }
}
package com.example.grapher;

import android.content.Context;
import android.graphics.Outline;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Режим «Полёт тела»: баллистика с ползунками, гравитацией планет и анимацией. */
public class PhysicsPanel extends LinearLayout {
    private static final double[] G = {9.81, 1.62, 3.71, 24.79};
    private static final String[] G_NAMES = {"Земля", "Луна", "Марс", "Юпитер"};

    private final Context c;
    private PhysicsView physicsView;
    private TextView v0Label, angleLabel;
    private final Button[] gravityChips = new Button[G.length];
    private int gravityIndex = 0;
    private double v0 = 30, angle = 45;

    public PhysicsPanel(Context context) {
        super(context);
        c = context;
        setOrientation(VERTICAL);
        build();
        applyPhysics();
    }

    private void build() {
        physicsView = new PhysicsView(c);
        physicsView.setBackground(Ui.cardBg(c));
        physicsView.setClipToOutline(true);
        physicsView.setOutlineProvider(new ViewOutlineProvider() {
            @Override
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Ui.dp(c, 16));
            }
        });
        physicsView.setLayoutParams(new LayoutParams(LayoutParams.MATCH_PARENT, 0, 1f));
        addView(physicsView);

        LinearLayout controls = Ui.card(c);
        controls.setLayoutParams(Ui.rowLp(c, 0, 10));

        v0Label = Ui.label(c, "Скорость: 30 м/с", 13, R.color.text);
        controls.addView(v0Label);
        SeekBar v0Bar = new SeekBar(c);
        v0Bar.setMax(99);
        v0Bar.setProgress(29);
        v0Bar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                v0 = 1 + progress;
                v0Label.setText("Скорость: " + (int) v0 + " м/с");
                applyPhysics();
            }
        });
        controls.addView(v0Bar);

        angleLabel = Ui.label(c, "Угол: 45°", 13, R.color.text);
        angleLabel.setLayoutParams(Ui.rowLp(c, 0, 8));
        controls.addView(angleLabel);
        SeekBar angleBar = new SeekBar(c);
        angleBar.setMax(88);
        angleBar.setProgress(44);
        angleBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override public void onProgressChanged(SeekBar bar, int progress, boolean fromUser) {
                angle = 1 + progress;
                angleLabel.setText("Угол: " + (int) angle + "°");
                applyPhysics();
            }
        });
        controls.addView(angleBar);

        LinearLayout gravityRow = new LinearLayout(c);
        gravityRow.setOrientation(HORIZONTAL);
        gravityRow.setLayoutParams(Ui.rowLp(c, 0, 12));
        for (int i = 0; i < G.length; i++) {
            final int idx = i;
            Button chip = Ui.chip(c, G_NAMES[i]);
            chip.setTextSize(12);
            chip.setOnClickListener(v -> {
                gravityIndex = idx;
                styleGravityChips();
                applyPhysics();
            });
            gravityChips[i] = chip;
            gravityRow.addView(chip, Ui.weightLp(c, i == 0 ? 0 : 6, 0));
        }
        controls.addView(gravityRow);

        LinearLayout buttons = new LinearLayout(c);
        buttons.setOrientation(HORIZONTAL);
        buttons.setLayoutParams(Ui.rowLp(c, 0, 12));
        Button launch = Ui.primary(c, "Пуск");
        launch.setOnClickListener(v -> physicsView.launch());
        Button reset = Ui.ghost(c, "Сброс");
        reset.setOnClickListener(v -> physicsView.resetFlight());
        buttons.addView(launch, Ui.weightLp(c, 0, 0));
        buttons.addView(reset, Ui.weightLp(c, 8, 0));
        controls.addView(buttons);
        addView(controls);

        styleGravityChips();
    }

    private void applyPhysics() {
        physicsView.setParams(v0, angle, G[gravityIndex]);
    }

    private void styleGravityChips() {
        for (int i = 0; i < gravityChips.length; i++) {
            boolean sel = i == gravityIndex;
            gravityChips[i].setBackground(Ui.rounded(c, c.getColor(sel ? R.color.accent2 : R.color.chip), 12));
            gravityChips[i].setTextColor(c.getColor(sel ? R.color.card : R.color.dim));
        }
    }

    private abstract static class SimpleSeek implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar seekBar) { }
        @Override public void onStopTrackingTouch(SeekBar seekBar) { }
    }
}
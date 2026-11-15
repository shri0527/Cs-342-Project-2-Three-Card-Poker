package edu.uic.cs342.poker.ui;

import edu.uic.cs342.poker.service.Phase;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Four-step progress indicator (Betting, Decision, Reveal, Results).
 * Completed steps get a check mark and the current step is bold, so progress is not shown by color alone.
 */
public class PhaseTracker extends HBox {

    private static final String[] NAMES = {"Betting", "Decision", "Reveal", "Results"};

    private final Region[] bars = new Region[NAMES.length];
    private final Label[] labels = new Label[NAMES.length];

    public PhaseTracker() {
        setSpacing(14);
        setAlignment(Pos.CENTER);
        getStyleClass().add("phase-tracker");
        for (int i = 0; i < NAMES.length; i++) {
            Region bar = new Region();
            bar.getStyleClass().add("phase-bar");
            bar.setMinHeight(10);
            bar.setPrefHeight(10);
            bar.setMaxWidth(Double.MAX_VALUE);

            Label label = new Label(NAMES[i]);
            label.getStyleClass().add("phase-label");

            VBox box = new VBox(4, bar, label);
            box.setAlignment(Pos.CENTER);
            HBox.setHgrow(box, Priority.ALWAYS);
            box.setMaxWidth(Double.MAX_VALUE);
            getChildren().add(box);

            bars[i] = bar;
            labels[i] = label;
        }
        setPhase(Phase.BETTING);
    }

    public void setPhase(Phase phase) {
        int current = phase.ordinal();
        for (int i = 0; i < NAMES.length; i++) {
            bars[i].getStyleClass().removeAll("phase-bar-done", "phase-bar-current", "phase-bar-upcoming");
            labels[i].getStyleClass().remove("phase-label-current");
            if (i < current) {
                bars[i].getStyleClass().add("phase-bar-done");
                labels[i].setText("\u2713 " + NAMES[i]);
            } else if (i == current) {
                bars[i].getStyleClass().add("phase-bar-current");
                labels[i].getStyleClass().add("phase-label-current");
                labels[i].setText(NAMES[i]);
            } else {
                bars[i].getStyleClass().add("phase-bar-upcoming");
                labels[i].setText(NAMES[i]);
            }
        }
        setAccessibleText("Round progress: step " + (current + 1) + " of " + NAMES.length
                + ", " + NAMES[current]);
    }
}
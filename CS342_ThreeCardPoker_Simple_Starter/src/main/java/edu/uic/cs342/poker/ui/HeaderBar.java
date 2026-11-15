package edu.uic.cs342.poker.ui;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Header shared by every screen: app title, Reduce motion toggle, theme switch,
 * and optional Rules and Back/Main Menu buttons. Each screen decides which ones to show via setup().
 */
public class HeaderBar extends HBox {

    private final Label title = new Label("Three Card Poker");
    private final CheckBox motionBox = new CheckBox("Reduce motion");
    private final Button themeButton = new Button();
    private final Button rulesButton = new Button("Rules");
    private final Button backButton = new Button();
    private final CheckBox hintsBox = new CheckBox("Show hints");

    public HeaderBar() {
        getStyleClass().add("header-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(12);

        title.getStyleClass().add("app-title");
        for (Button b : new Button[]{themeButton, rulesButton, backButton}) {
            b.getStyleClass().add("pill-button");
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(title, spacer, hintsBox, motionBox, themeButton, rulesButton, backButton);
        hide(backButton);
        hide(hintsBox);
    }

    /** Shows the "Show hints" checkbox. onChange runs after the user toggles it. */
    public void enableHintsToggle(SceneNavigator nav, Runnable onChange) {
        hintsBox.setSelected(nav.isShowHints());
        hintsBox.setOnAction(e -> {
            nav.setShowHints(hintsBox.isSelected());
            onChange.run();
        });
        show(hintsBox);
    }

    /**
     * @param backText     label for the left-most action button (e.g. "Main Menu", "Back")
     * @param backAction   what it does; null hides the button
     * @param rulesAction  what the Rules button does; null hides the button
     */
    public void setup(SceneNavigator nav, String backText, Runnable backAction, Runnable rulesAction) {
        if (backAction == null) {
            hide(backButton);
        } else {
            backButton.setText(backText);
            backButton.setOnAction(e -> backAction.run());
            show(backButton);
        }
        if (rulesAction == null) {
            hide(rulesButton);
        } else {
            rulesButton.setOnAction(e -> rulesAction.run());
            show(rulesButton);
        }

        updateThemeText(nav);
        themeButton.setOnAction(e -> {
            nav.toggleTheme();
            updateThemeText(nav);
        });

        motionBox.setSelected(nav.isReduceMotion());
        motionBox.setOnAction(e -> nav.setReduceMotion(motionBox.isSelected()));
    }

    /** The welcome screen shows a large title of its own. */
    public void hideTitle() {
        hide(title);
    }

    private void updateThemeText(SceneNavigator nav) {
        String next = nav.getTheme().other().getLabel();
        themeButton.setText("Theme: " + next);
        themeButton.setAccessibleText("Switch to the " + next + " theme");
    }

    private static void hide(javafx.scene.Node n) {
        n.setVisible(false);
        n.setManaged(false);
    }

    private static void show(javafx.scene.Node n) {
        n.setVisible(true);
        n.setManaged(true);
    }
}
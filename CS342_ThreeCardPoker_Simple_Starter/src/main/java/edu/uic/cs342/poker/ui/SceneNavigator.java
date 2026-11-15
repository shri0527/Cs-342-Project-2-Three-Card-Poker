package edu.uic.cs342.poker.ui;

import edu.uic.cs342.poker.service.GameService;
import edu.uic.cs342.poker.service.Phase;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Polygon;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;

/**
 * Owns the Stage, the single shared GameService, the active theme, and screen switching.
 * Screens are swapped inside a permanent root, so the theme stylesheets stay attached.
 */
public class SceneNavigator {

    /** Each theme is one stylesheet that only defines colors; base.css holds all shared layout and styling. */
    public enum Theme {
        CLASSIC("theme-classic.css", "Classic"),
        DARK("theme-dark.css", "Dark");

        private final String file;
        private final String label;

        Theme(String file, String label) {
            this.file = file;
            this.label = label;
        }

        public String getLabel() {
            return label;
        }

        public Theme other() {
            return this == CLASSIC ? DARK : CLASSIC;
        }
    }

    private enum Screen { WELCOME, GAME, RESULTS, RULES }

    private static final String FXML_DIR = "/edu/uic/cs342/poker/fxml/";
    private static final String CSS_DIR = "/edu/uic/cs342/poker/css/";

    private final Stage stage;
    private final GameService game;
    private final Scene scene;
    /** Permanent scene root: holds the current screen plus the edge triangles from the wireframes. */
    private final StackPane shell = new StackPane();
    private Theme theme = Theme.CLASSIC;
    private boolean reduceMotion;
    private Screen current = Screen.WELCOME;
    private Screen rulesReturnTo = Screen.WELCOME;
    private boolean introPending = true;
    private boolean showHints = true;
    private final StackPane confirmOverlay = new StackPane();
    private final Label confirmTitle = new Label();
    private final Label confirmMessage = new Label();
    private final Button confirmCancel = new Button("Cancel");
    private final Button confirmOk = new Button();
    private Runnable onConfirm;
    private Runnable onCancel;
    private Node focusBeforeConfirm;
    private final Label confirmIcon = new Label();
    private final VBox confirmCard = new VBox(14);

    public SceneNavigator(Stage stage, GameService game) {
        this.stage = stage;
        this.game = game;
        this.scene = new Scene(shell, 1120, 780);
        shell.getStyleClass().add("screen");
        applyTheme();
//        shell.getChildren().addAll(new StackPane(), edgeTriangle(true), edgeTriangle(false));
        shell.getChildren().add(new StackPane());
        buildConfirmOverlay();
        stage.setScene(scene);
        stage.setMinWidth(1120);
        stage.setMinHeight(720);
        // Closing the window mid-round asks first, so an active game is not lost by accident.
        // Closing the window mid-round asks first, so an active game is not lost by accident.
        stage.setOnCloseRequest(e -> {
            if (game.isRoundInProgress()) {
                e.consume();
                confirm("Quit the game?", "A round is in progress. Quitting will lose it.", "Quit", this::exit);
            }
        });
    }

    // ---------- Screens ----------

    public void showWelcome() {
        show("welcome.fxml", Screen.WELCOME, "Three Card Poker");
    }
    /** True only the first time it is asked, so the menu intro plays once at app start. */
    public boolean takeIntro() {
        boolean pending = introPending;
        introPending = false;
        return pending;
    }

    public void showGame() {
        if (game.getPhase() == Phase.RESULTS) {
            show("results.fxml", Screen.RESULTS, "Three Card Poker - Round Results");
        } else {
            show("game.fxml", Screen.GAME, "Three Card Poker - Game");
        }
    }

    public void showResults() {
        if (game.getPhase() == Phase.RESULTS) {
            show("results.fxml", Screen.RESULTS, "Three Card Poker - Round Results");
        } else {
            show("game.fxml", Screen.GAME, "Three Card Poker - Game");
        }
    }

    /** Opens the rules and remembers where Back should return to. */
    public void showRules() {
        if (current != Screen.RULES) {
            rulesReturnTo = current;
        }
        show("rules.fxml", Screen.RULES, "Three Card Poker - Rules");
    }

    public void closeRules() {
        switch (rulesReturnTo) {
            case GAME -> showGame();
            case RESULTS -> showResults();
            default -> showWelcome();
        }
    }

    private void show(String fxml, Screen screen, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(getClass().getResource(FXML_DIR + fxml), "Missing " + fxml));
            Parent root = loader.load();
            Object controller = loader.getController();
            if (controller instanceof NavigatorAware aware) {
                aware.init(this);
            }
            current = screen;
            stage.setTitle(title);
            shell.getChildren().set(0, root);
            Animations.screenFadeIn(root, this);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load " + fxml, e);
        }
    }

    /** Purely decorative triangle on the left or right edge. Ignored by the mouse and keyboard. */
//    private static Polygon edgeTriangle(boolean left) {
//        Polygon t = left
//                ? new Polygon(0, 0, 34, 33, 0, 66)
//                : new Polygon(34, 0, 0, 33, 34, 66);
//        t.getStyleClass().add("edge-triangle");
//        t.setMouseTransparent(true);
//        t.setFocusTraversable(false);
//        StackPane.setAlignment(t, left ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
//        return t;
//    }

    // ---------- Shared state ----------

    public GameService getGame() {
        return game;
    }

    public Theme getTheme() {
        return theme;
    }

    public void toggleTheme() {
        theme = theme.other();
        applyTheme();
    }

    private void applyTheme() {
        scene.getStylesheets().setAll(css("base.css"), css(theme.file));
    }

    private String css(String name) {
        return Objects.requireNonNull(getClass().getResource(CSS_DIR + name), "Missing " + name)
                .toExternalForm();
    }

    public boolean isReduceMotion() {
        return reduceMotion;
    }

    public boolean isShowHints() {
        return showHints;
    }

    public void setShowHints(boolean showHints) {
        this.showHints = showHints;
    }

    public void setReduceMotion(boolean reduceMotion) {
        this.reduceMotion = reduceMotion;
    }

    // ---------- In-app confirmation popup ----------

    /** Asks the user to confirm. onConfirm runs only if they choose the confirm button. */
    /** Asks the user to confirm. onConfirm runs only if they choose the confirm button. */
    public void confirm(String title, String message, String confirmText, Runnable onConfirm) {
        confirm(title, message, confirmText, onConfirm, null, false);
    }

    /** Same, with an action for when they cancel (or press Esc). */
    public void confirm(String title, String message, String confirmText,
                        Runnable onConfirm, Runnable onCancel) {
        confirm(title, message, confirmText, onConfirm, onCancel, false);
    }

    /**
     * neutral = a plain "are you sure?" (calm theme colors, "?" icon) instead of the red warning style.
     */
    public void confirm(String title, String message, String confirmText,
                        Runnable onConfirm, Runnable onCancel, boolean neutral) {
        confirmTitle.setText(title);
        confirmMessage.setText(message);
        confirmOk.setText(confirmText);
        confirmIcon.setText(neutral ? "?" : "\u26A0");
        confirmCard.getStyleClass().remove("modal-card-neutral");
        if (neutral) {
            confirmCard.getStyleClass().add("modal-card-neutral");
        }
        this.onConfirm = onConfirm;
        this.onCancel = onCancel;
        if (!confirmOverlay.isVisible()) {
            focusBeforeConfirm = scene.getFocusOwner();
        }
        shell.getChildren().get(0).setDisable(true);
        confirmOverlay.setVisible(true);
        confirmOverlay.toFront();
        confirmCancel.requestFocus();
    }

    private void closeConfirm(boolean confirmed) {
        confirmOverlay.setVisible(false);
        shell.getChildren().get(0).setDisable(false);
        Runnable action = confirmed ? onConfirm : onCancel;
        onConfirm = null;
        onCancel = null;
        if (!confirmed && focusBeforeConfirm != null) {
            focusBeforeConfirm.requestFocus();
        }
        if (action != null) {
            action.run();
        }
    }

    private void buildConfirmOverlay() {
        confirmIcon.getStyleClass().add("modal-icon");
        confirmTitle.getStyleClass().addAll("modal-title", "confirm-title");
        confirmTitle.setWrapText(true);
        confirmTitle.setTextAlignment(TextAlignment.CENTER);
        confirmMessage.getStyleClass().add("modal-text");
        confirmMessage.setWrapText(true);

        confirmCancel.getStyleClass().addAll("pill-button", "modal-button");
        confirmOk.getStyleClass().addAll("pill-button", "modal-button-secondary");
        confirmCancel.setOnAction(e -> closeConfirm(false));
        confirmOk.setOnAction(e -> closeConfirm(true));

        HBox buttons = new HBox(14, confirmCancel, confirmOk);
        buttons.setAlignment(Pos.CENTER);
        confirmCard.getChildren().addAll(confirmIcon, confirmTitle, confirmMessage, buttons);
        confirmCard.getStyleClass().add("modal-card");
        confirmCard.setAlignment(Pos.CENTER);
        confirmCard.setMaxSize(520, Region.USE_PREF_SIZE);

        confirmOverlay.getStyleClass().add("modal-backdrop");
        confirmOverlay.getChildren().add(confirmCard);
        confirmOverlay.setVisible(false);
        confirmOverlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeConfirm(false);
            }
        });
        shell.getChildren().add(confirmOverlay);
    }

    public void exit() {
        Platform.exit();
    }
}
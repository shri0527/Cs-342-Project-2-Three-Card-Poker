package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.model.Card;
import edu.uic.cs342.poker.ui.CardView;
import edu.uic.cs342.poker.ui.Format;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

/**
 * One player's area on the game screen (loaded twice via fx:include).
 * It only displays state and reports clicks; GameController decides what they mean.
 */
public class PlayerPanelController {

    private static final int HAND_SIZE = 3;

    @FXML private Label nameLabel;
    @FXML private Label handTypeLabel;
    @FXML private Label decisionLabel;
    @FXML private Label winningsLabel;
    @FXML private Label anteLabel;
    @FXML private Label pairPlusLabel;
    @FXML private HBox cardBox;
    @FXML private Button playButton;
    @FXML private Button foldButton;
    @FXML private TextField anteField;
    @FXML private TextField pairPlusField;
    @FXML private Label playTag;
    @FXML private Label foldTag;

    private final List<CardView> cards = new ArrayList<>();
    private Runnable onPlay = () -> { };
    private Runnable onFold = () -> { };
    private String playerName = "Player";

    @FXML
    private void initialize() {
        for (int i = 0; i < HAND_SIZE; i++) {
            CardView card = new CardView();
            cards.add(card);
            cardBox.getChildren().add(card);
        }
        digitsOnly(anteField);
        digitsOnly(pairPlusField);
        anteLabel.setLabelFor(anteField);
        pairPlusLabel.setLabelFor(pairPlusField);
        playButton.setTooltip(new Tooltip("Place a Play wager equal to your Ante and stay in the round"));
        foldButton.setTooltip(new Tooltip("Give up this hand and lose your Ante and Pair Plus"));
    }

    /** Allows only up to two digits, so letters and symbols can never be entered. */
    private static void digitsOnly(TextField field) {
        field.setTextFormatter(new TextFormatter<String>(
                change -> change.getControlNewText().matches("\\d{0,2}") ? change : null));
    }

    public void setup(String playerName, Runnable onPlay, Runnable onFold, Runnable onPairPlusEnter) {
        this.playerName = playerName;
        this.onPlay = onPlay;
        this.onFold = onFold;
        nameLabel.setText(playerName);
        anteField.setAccessibleText(playerName + " Ante wager, 5 to 25 dollars");
        pairPlusField.setAccessibleText(playerName + " Pair Plus wager, optional, 5 to 25 dollars");
        playButton.setAccessibleText(playerName + ": Play");
        foldButton.setAccessibleText(playerName + ": Fold");
        anteField.setOnAction(e -> pairPlusField.requestFocus());
        pairPlusField.setOnAction(e -> onPairPlusEnter.run());
    }

    /** Shows the recommendation tag next to Play (true) or Fold (false). Null hides both. */
    public void setBestPlay(Boolean play) {
        boolean showPlay = Boolean.TRUE.equals(play);
        boolean showFold = Boolean.FALSE.equals(play);
        setShown(playTag, showPlay);
        setShown(foldTag, showFold);
        playButton.setAccessibleText(playerName + ": Play" + (showPlay ? ", recommended" : ""));
        foldButton.setAccessibleText(playerName + ": Fold" + (showFold ? ", recommended" : ""));
    }

    private static void setShown(javafx.scene.Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }

    @FXML
    private void handlePlay() {
        onPlay.run();
    }

    @FXML
    private void handleFold() {
        onFold.run();
    }

    // ---------- Cards ----------

    public List<CardView> cardViews() {
        return cards;
    }

    public void showCards(List<Card> hand) {
        for (int i = 0; i < HAND_SIZE; i++) {
            cards.get(i).showFace(hand.get(i));
        }
    }

    public void showEmpty() {
        cards.forEach(CardView::showEmpty);
    }

    public void setFolded(boolean folded) {
        cards.forEach(c -> c.setFolded(folded));
    }

    // ---------- Text ----------

    public void setHandType(String text) {
        handTypeLabel.setText(text);
    }

    public void setDecisionText(String text) {
        decisionLabel.setText(text);
    }

    public void setWinnings(int total) {
        winningsLabel.setText("Winnings: " + Format.signed(total));
        winningsLabel.setAccessibleText(nameLabel.getText() + " cumulative winnings " + Format.signed(total));
    }

    // ---------- Wager inputs ----------

    public String anteText() {
        return anteField.getText().trim();
    }

    public String pairPlusText() {
        return pairPlusField.getText().trim();
    }

    public void setAnteText(String text) {
        anteField.setText(text);
    }

    public void setPairPlusText(String text) {
        pairPlusField.setText(text);
    }

    public void setBettingInputs(boolean anteEnabled, boolean pairPlusEnabled) {
        anteField.setDisable(!anteEnabled);
        pairPlusField.setDisable(!pairPlusEnabled);
    }

    public boolean isAnteEnabled() {
        return !anteField.isDisabled();
    }

    public void focusAnte() {
        anteField.requestFocus();
    }

    // ---------- Decision buttons ----------

    public void setDecisionEnabled(boolean enabled) {
        playButton.setDisable(!enabled);
        foldButton.setDisable(!enabled);
    }

    public void focusPlay() {
        playButton.requestFocus();
    }

    public boolean canFocusPlay() {
        return !playButton.isDisabled();
    }
}
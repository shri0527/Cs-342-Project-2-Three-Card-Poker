package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.model.Card;
import edu.uic.cs342.poker.model.Player;
import edu.uic.cs342.poker.service.Outcome;
import edu.uic.cs342.poker.service.PlayerResult;
import edu.uic.cs342.poker.ui.CardView;
import edu.uic.cs342.poker.ui.Format;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import java.util.List;

/** One player's outcome on the Results screen (loaded twice via fx:include). Display only. */
public class ResultPanelController {

    @FXML private Label nameLabel;
    @FXML private Label badgeLabel;
    @FXML private Label handTypeLabel;
    @FXML private HBox cardBox;
    @FXML private Label anteAndPlayLabel;
    @FXML private Label pairPlusLabel;
    @FXML private Label roundNetLabel;
    @FXML private Label totalLabel;
    @FXML private Label summaryLabel;

    public void show(PlayerResult result, Player player) {
        nameLabel.setText(result.playerName());
        handTypeLabel.setText("Hand: " + result.handName());

        cardBox.getChildren().clear();
        List<Card> hand = player.getHand();
        for (Card card : hand) {
            CardView view = new CardView();
            view.showFace(card);
            view.setFolded(result.outcome() == Outcome.FOLD);
            cardBox.getChildren().add(view);
        }

        badgeLabel.setText(badgeText(result.outcome()));
        badgeLabel.getStyleClass().removeAll("badge-win", "badge-loss", "badge-neutral");
        badgeLabel.getStyleClass().add(badgeStyle(result.outcome()));

        anteAndPlayLabel.setText(Format.signed(result.anteAndPlayNet()) + anteAndPlayNote(result));
        pairPlusLabel.setText(player.getPairPlusBet() == 0
                ? "No bet" : Format.signed(result.pairPlusNet()));
        roundNetLabel.setText(Format.signed(result.roundNet()));
        totalLabel.setText(Format.signed(result.totalWinnings()));
        summaryLabel.setText(result.summary());

        badgeLabel.setAccessibleText(result.playerName() + " result: " + badgeText(result.outcome()));
        roundNetLabel.setAccessibleText(result.playerName() + " this round " + Format.signed(result.roundNet()));
    }

    public Node badge() {
        return badgeLabel;
    }

    public Node roundNet() {
        return roundNetLabel;
    }

    /** Words plus a symbol, so the outcome never relies on color alone. */
    private static String badgeText(Outcome outcome) {
        return switch (outcome) {
            case WIN -> "✔ Win";
            case LOSE -> "✕ Loss";
            case PUSH -> "= Push";
            case FOLD -> "⊘ Folded";
            case DEALER_NOT_QUALIFIED -> "↻ Dealer didn't qualify";
        };
    }

    private static String badgeStyle(Outcome outcome) {
        return switch (outcome) {
            case WIN -> "badge-win";
            case LOSE, FOLD -> "badge-loss";
            case PUSH, DEALER_NOT_QUALIFIED -> "badge-neutral";
        };
    }

    private static String anteAndPlayNote(PlayerResult result) {
        return switch (result.outcome()) {
            case DEALER_NOT_QUALIFIED -> " (Play returned, Ante carries over)";
            case PUSH -> " (returned)";
            case FOLD -> " (folded)";
            default -> "";
        };
    }
}
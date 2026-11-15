package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.model.Card;
import edu.uic.cs342.poker.service.GameService;
import edu.uic.cs342.poker.service.Phase;
import edu.uic.cs342.poker.service.RoundResult;
import edu.uic.cs342.poker.ui.Animations;
import edu.uic.cs342.poker.ui.CardView;
import edu.uic.cs342.poker.ui.HeaderBar;
import edu.uic.cs342.poker.ui.NavigatorAware;
import edu.uic.cs342.poker.ui.PhaseTracker;
import edu.uic.cs342.poker.ui.SceneNavigator;
import javafx.animation.SequentialTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/** Results screen: shows the resolved round from GameService.getLastResult(). */
public class ResultsController implements NavigatorAware {

    @FXML private HeaderBar header;
    @FXML private PhaseTracker tracker;
    @FXML private Label statusLabel;
    @FXML private HBox dealerCards;
    @FXML private Label dealerTitle;
    @FXML private Button playAgainButton;
    @FXML private ResultPanelController result0Controller;
    @FXML private ResultPanelController result1Controller;

    private SceneNavigator nav;

    @Override
    public void init(SceneNavigator navigator) {
        this.nav = navigator;
        GameService game = nav.getGame();
        RoundResult round = game.getLastResult();

        header.setup(nav, null, null, nav::showRules);
        tracker.setPhase(Phase.RESULTS);

        for (Card card : game.getDealerHand()) {
            CardView view = new CardView(100, 140);
            view.showFace(card);
            dealerCards.getChildren().add(view);
        }
        dealerTitle.setText("Dealer's Hand: " + round.dealerHandName()
                + (round.dealerQualified()
                ? " (qualifies)" : " (does not qualify: needs Queen-high or better)"));

        result0Controller.show(round.getPlayerResult(0), game.getPlayer(0));
        result1Controller.show(round.getPlayerResult(1), game.getPlayer(1));
        statusLabel.setText("Round complete. Review the results, then play another round "
                + "or return to the main menu.");

        // Start after the new screen is showing, so the user sees the badges and winnings appear.
        Platform.runLater(() -> {
            SequentialTransition reveal = new SequentialTransition(
                    Animations.revealResult(result0Controller.badge(), result0Controller.roundNet()),
                    Animations.revealResult(result1Controller.badge(), result1Controller.roundNet()));
            Animations.play(reveal, nav);
            playAgainButton.requestFocus();
        });
    }

    @FXML
    private void handlePlayAgain() {
        nav.getGame().nextRound();
        nav.showGame();
    }

    @FXML
    private void handleMainMenu() {
        nav.confirm("Return to the main menu?",
                "This ends the current game. Both players' winnings will be reset.", "Main Menu",
                () -> {
                    nav.getGame().newGame();
                    nav.showWelcome();
                });
    }
}
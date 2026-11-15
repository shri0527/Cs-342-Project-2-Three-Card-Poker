package edu.uic.cs342.poker.controller;

import edu.uic.cs342.poker.logic.ThreeCardLogic;
import edu.uic.cs342.poker.model.Card;
import edu.uic.cs342.poker.model.Player;
import edu.uic.cs342.poker.service.GameService;
import edu.uic.cs342.poker.service.Phase;
import edu.uic.cs342.poker.ui.Animations;
import edu.uic.cs342.poker.ui.CardView;
import edu.uic.cs342.poker.ui.HeaderBar;
import edu.uic.cs342.poker.ui.NavigatorAware;
import edu.uic.cs342.poker.ui.PhaseTracker;
import edu.uic.cs342.poker.ui.SceneNavigator;
import javafx.animation.Animation;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * The game screen: Betting, Decision and Reveal all happen here.
 * This controller only reads GameService state and calls its actions.
 * It never evaluates hands or computes payouts.
 */
public class GameController implements NavigatorAware {

    private static final int PLAYERS = GameService.NUM_PLAYERS;

    @FXML private HeaderBar header;
    @FXML private PhaseTracker tracker;
    @FXML private Label statusLabel;
    @FXML private HBox dealerCards;
    @FXML private Label dealerTitle;
    @FXML private Label totalWagersLabel;
    @FXML private Button actionButton;
    @FXML private StackPane deckPile;
    @FXML private PlayerPanelController player0Controller;
    @FXML private PlayerPanelController player1Controller;
    @FXML private Node mainContent;
    @FXML private StackPane errorOverlay;
    @FXML private Label errorMessage;
    @FXML private Button errorContinueButton;

    private final List<CardView> dealerViews = new ArrayList<>();
    private PlayerPanelController[] panels;
    private SceneNavigator nav;
    private boolean animating;
    private String busyMessage = "";
    private PlayerPanelController focusAfterError;
    private PauseTransition pending;


    @FXML
    private void initialize() {
        for (int i = 0; i < 3; i++) {
            CardView card = new CardView(100, 140);
            dealerViews.add(card);
            dealerCards.getChildren().add(card);
        }
        CardView deck = new CardView();
        deck.showBack();
        deck.setAccessibleText("Deck");
        deckPile.getChildren().add(deck);

        panels = new PlayerPanelController[]{player0Controller, player1Controller};
        errorOverlay.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                closeError();
            }
        });
    }

    @Override
    public void init(SceneNavigator navigator) {
        this.nav = navigator;
        GameService game = nav.getGame();

        header.setup(nav, "Main Menu", this::onMainMenu, this::onRules);
        header.enableHintsToggle(nav, this::refresh);

        for (int i = 0; i < PLAYERS; i++) {
            final int index = i;
            Runnable submit;
            if (i == 0) {
                submit = () -> panels[1].focusAnte();
            } else {
                submit = () -> {
                    if (!actionButton.isDisabled()) {
                        actionButton.fire();
                    }
                };
            }
            panels[i].setup(game.getPlayer(i).getName(), () -> onPlay(index), () -> onFold(index), submit);
        }
        prefillWagerFields(game);
        refresh();

        Platform.runLater(() -> {
            if (game.getPhase() == Phase.BETTING && panels[0].isAnteEnabled()) {
                panels[0].focusAnte();
            } else if (game.getPhase() == Phase.BETTING && panels[1].isAnteEnabled()) {
                panels[1].focusAnte();
            } else {
                actionButton.requestFocus();
            }
        });
    }

    /** Restores wager text when returning from the Rules screen mid-betting, or for a carried Ante. */
    private void prefillWagerFields(GameService game) {
        for (int i = 0; i < PLAYERS; i++) {
            Player p = game.getPlayer(i);
            if (game.hasCarriedAnte(i) || game.hasPlacedWagers(i)) {
                panels[i].setAnteText(String.valueOf(p.getAnteBet()));
                if (p.getPairPlusBet() > 0) {
                    panels[i].setPairPlusText(String.valueOf(p.getPairPlusBet()));
                }
            }
        }
    }

    // =====================================================================
    // Rendering: everything is derived from GameService state
    // =====================================================================

    private void refresh() {
        GameService game = nav.getGame();
        Phase phase = game.getPhase();
        tracker.setPhase(phase);
        if (!animating) {
            renderCards(game, phase);
        }

        int onTable = 0;
        for (int i = 0; i < PLAYERS; i++) {
            Player p = game.getPlayer(i);
            PlayerPanelController panel = panels[i];
            boolean betting = phase == Phase.BETTING;
            boolean carried = game.hasCarriedAnte(i);

            panel.setWinnings(p.getTotalWinnings());
            panel.setBettingInputs(betting && !carried, betting);
            if (betting && carried) {
                panel.setAnteText(String.valueOf(p.getAnteBet()));
            }
            panel.setDecisionEnabled(!animating && game.canDecide(i));
            panel.setBestPlay(nav.isShowHints() && !animating && game.canDecide(i)
                    ? ThreeCardLogic.isBestPlay(new ArrayList<>(p.getHand())) : null);
            panel.setDecisionText(decisionText(game, i, phase));
            panel.setHandType(!animating && phase != Phase.BETTING ? "Hand: " + handNameOf(p.getHand()) : "");
            onTable += p.getAnteBet() + p.getPairPlusBet() + p.getPlayBet();
        }
        totalWagersLabel.setText("Total wagers: " + "$" + onTable);

        boolean dealerUp = !animating && (phase == Phase.REVEAL || phase == Phase.RESULTS);
        if (dealerUp) {
            dealerTitle.setText("Dealer's Hand: " + handNameOf(game.getDealerHand())
                    + (game.isDealerQualified() ? " (qualifies)" : " (does not qualify)"));
        } else {
            dealerTitle.setText("Dealer's Hand");
        }

        statusLabel.setText(animating ? busyMessage : statusText(game, phase));
        configureActionButton(game, phase);
    }

    private void renderCards(GameService game, Phase phase) {
        boolean dealt = phase != Phase.BETTING;
        for (int i = 0; i < PLAYERS; i++) {
            if (dealt) {
                panels[i].showCards(game.getPlayer(i).getHand());
                panels[i].setFolded(game.getPlayer(i).hasFolded());
            } else {
                panels[i].showEmpty();
                panels[i].setFolded(false);
            }
        }
        boolean dealerUp = phase == Phase.REVEAL || phase == Phase.RESULTS;
        List<Card> dealerHand = game.getDealerHand();
        for (int k = 0; k < dealerViews.size(); k++) {
            if (dealerUp) {
                dealerViews.get(k).showFace(dealerHand.get(k));
            } else {
                dealerViews.get(k).showBack();
            }
        }
    }

    private void configureActionButton(GameService game, Phase phase) {
        switch (phase) {
            case BETTING -> {
                actionButton.setText("Deal");
                actionButton.setDisable(animating);
            }
            case DECISION -> {
                actionButton.setText("Reveal Dealer");
                actionButton.setDisable(animating || !game.canRevealDealer());
            }
            case REVEAL -> {
                actionButton.setText("See Results");
                actionButton.setDisable(animating);
            }
            default -> actionButton.setDisable(true);
        }
    }

    private String statusText(GameService game, Phase phase) {
        switch (phase) {
            case BETTING:
                return "Betting: enter an Ante ($5\u2013$25) for each player and, if you like, a Pair Plus "
                        + "($5\u2013$25). Then press Deal.";
            case DECISION: {
                int decided = (game.hasDecided(0) ? 1 : 0) + (game.hasDecided(1) ? 1 : 0);
                if (decided == 0) {
                    return "Decision: look at your cards. Each player chooses Play (adds a Play wager equal "
                            + "to your Ante) or Fold (forfeits your Ante and Pair Plus).";
                }
                if (decided == 1) {
                    int waiting = game.hasDecided(0) ? 1 : 0;
                    return game.getPlayer(waiting).getName() + ": choose Play or Fold. "
                            + game.getPlayer(1 - waiting).getName() + " has decided.";
                }
                return "Both players have decided. The dealer's hand will be revealed in a moment, or press Reveal Dealer now.";
            }
            case REVEAL:
                return "Reveal: the dealer has " + handNameOf(game.getDealerHand())
                        + (game.isDealerQualified()
                        ? " and qualifies, so each hand is compared with the dealer's."
                        : " and does not qualify (needs Queen-high or better).")
                        + " Results appear automatically, or press See Results now.";
            default:
                return "";
        }
    }

    private String decisionText(GameService game, int index, Phase phase) {
        if (phase == Phase.BETTING) {
            return game.hasCarriedAnte(index)
                    ? "Ante $" + game.getPlayer(index).getAnteBet() + " carried over (locked)"
                    : "";
        }
        Player p = game.getPlayer(index);
        if (!game.hasDecided(index)) {
            return "Choose Play or Fold";
        }
        return p.hasFolded() ? "Folded" : "Playing (Play wager $" + p.getPlayBet() + ")";
    }

    private static String handNameOf(List<Card> hand) {
        return ThreeCardLogic.handName(ThreeCardLogic.evalHand(new ArrayList<>(hand)));
    }

    // =====================================================================
    // Actions
    // =====================================================================

    @FXML
    private void handleAction() {
        if (animating) {
            return;
        }
        switch (nav.getGame().getPhase()) {
            case BETTING -> deal();
            case DECISION -> revealDealer();
            case REVEAL -> showResults();
            default -> { }
        }
    }

    private void deal() {
        GameService game = nav.getGame();
        List<String> errors = new ArrayList<>();
        PlayerPanelController firstBad = null;

        for (int i = 0; i < PLAYERS; i++) {
            String name = game.getPlayer(i).getName();
            String anteText = panels[i].anteText();
            String pairPlusText = panels[i].pairPlusText();
            String error = null;
            if (anteText.isEmpty()) {
                error = "enter an Ante between $" + GameService.MIN_BET + " and $" + GameService.MAX_BET + ".";
            } else {
                int ante = Integer.parseInt(anteText);
                int pairPlus = pairPlusText.isEmpty() ? 0 : Integer.parseInt(pairPlusText);
                String message = game.placeWagers(i, ante, pairPlus);
                if (message != null) {
                    error = message;
                }
            }
            if (error != null) {
                errors.add(error.startsWith(name) ? error : name + ": " + error);
                if (firstBad == null) {
                    firstBad = panels[i];
                }
            }
        }
        if (!errors.isEmpty()) {
            showError(errors, firstBad);
            return;
        }

        game.deal();
        animating = true;
        busyMessage = "Dealing cards\u2026";
        renderCards(game, game.getPhase());
        refresh();

        List<CardView> order = new ArrayList<>();
        order.addAll(panels[0].cardViews());
        order.addAll(panels[1].cardViews());
        order.addAll(dealerViews);
        Animation dealing = Animations.dealCards(order, deckPile, () -> {
            animating = false;
            refresh();
            focusNextDecision();
        });
        Animations.play(dealing, nav);
    }

    private void onPlay(int index) {
        GameService game = nav.getGame();
        if (animating || !game.canDecide(index)) {
            return;
        }
        game.play(index);
        refresh();
        focusNextDecision();
        if (game.canRevealDealer()) {
            autoAdvance(1000, this::revealDealer);
        }
    }

    private void onFold(int index) {
        GameService game = nav.getGame();
        if (animating || !game.canDecide(index)) {
            return;
        }
        String name = game.getPlayer(index).getName();
        nav.confirm("Fold this hand?",
                name + " will lose the Ante and any Pair Plus wager.", "Fold", () -> {
                    if (!game.canDecide(index)) {
                        return;
                    }
                    game.fold(index);
                    refresh();
                    focusNextDecision();
                    if (game.canRevealDealer()) {
                        autoAdvance(1000, this::revealDealer);
                    }
                }, null, true);
    }

    private void focusNextDecision() {
        GameService game = nav.getGame();
        if (game.canRevealDealer()) {
            actionButton.requestFocus();
        } else {
            for (PlayerPanelController panel : panels) {
                if (panel.canFocusPlay()) {
                    panel.focusPlay();
                    return;
                }
            }
        }
    }


    private void revealDealer() {
        cancelPending();
        GameService game = nav.getGame();
        animating = true;
        busyMessage = "Revealing the dealer's cards\u2026";
        game.revealDealer();
        refresh();

        Animation flip = Animations.flipReveal(dealerViews, game.getDealerHand(), () -> {
            animating = false;
            refresh();
            actionButton.requestFocus();
            autoAdvance(2500, this::showResults);
        });
        Animations.play(flip, nav);

    }

    private void showResults() {
        cancelPending();
        nav.getGame().resolveRound();
        nav.showResults();
    }

    private void onMainMenu() {
        if (animating) {
            return;
        }
        GameService game = nav.getGame();
        boolean hasProgress = game.isRoundInProgress()
                || game.hasPlacedWagers(0) || game.hasPlacedWagers(1)
                || game.getPlayer(0).getTotalWinnings() != 0
                || game.getPlayer(1).getTotalWinnings() != 0;
        Runnable leave = () -> {
            cancelPending();
            game.newGame();
            nav.showWelcome();
        };
        if (!hasProgress) {
            leave.run();
            return;
        }
        if (pending != null) {
            pending.pause();      // don't auto-advance while the popup is open
        }
        nav.confirm("Return to the main menu?",
                "This ends the current game. Both players' wagers and winnings will be reset.",
                "Main Menu", leave, () -> {
                    if (pending != null) {
                        pending.play();
                    }
                });
    }

    /** Runs the next step after a short pause. Cancelled if the user clicks first or leaves the screen. */
    private void autoAdvance(double millis, Runnable next) {
        cancelPending();
        pending = new PauseTransition(Duration.millis(millis));
        pending.setOnFinished(e -> {
            pending = null;
            next.run();
        });
        pending.play();
    }

    private void cancelPending() {
        if (pending != null) {
            pending.stop();
            pending = null;
        }
    }

    // =====================================================================
    // Invalid wager message
    // =====================================================================

    private void showError(List<String> errors, PlayerPanelController focusTarget) {
        errorMessage.setText(String.join("\n", errors));
        focusAfterError = focusTarget;
        mainContent.setDisable(true);
        errorOverlay.setVisible(true);
        errorOverlay.toFront();
        errorContinueButton.requestFocus();
    }

    @FXML
    private void handleErrorContinue() {
        closeError();
    }

    private void closeError() {
        errorOverlay.setVisible(false);
        mainContent.setDisable(false);
        if (focusAfterError != null) {
            focusAfterError.focusAnte();
        }
    }

    private void onRules() {
        if (animating) {
            return;
        }
        cancelPending();
        nav.showRules();
    }
}
package edu.uic.cs342.poker.service;

import edu.uic.cs342.poker.logic.ThreeCardLogic;
import edu.uic.cs342.poker.model.Card;
import edu.uic.cs342.poker.model.Dealer;
import edu.uic.cs342.poker.model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates a game of two players against the dealer and controls round progression.
 * Controllers call these methods and read state back; they never evaluate hands or
 * calculate payouts themselves.
 *
 * Player indexes: 0 = Player 1, 1 = Player 2.
 *
 * Round flow:
 *   BETTING   placeWagers(0, ...), placeWagers(1, ...), then deal()
 *   DECISION  play(i) or fold(i) for each player, then revealDealer()
 *   REVEAL    resolveRound()
 *   RESULTS   nextRound()  (or newGame() to start over)
 *
 * Error handling:
 * - placeWagers() validates user input and returns an error message (null if OK),
 *   so the UI can show it to the user.
 * - Calling an action in the wrong phase throws IllegalStateException. The UI should
 *   prevent this by disabling controls; use the can...() methods to decide.
 */
public class GameService {

    public static final int NUM_PLAYERS = 2;
    public static final int MIN_BET = 5;
    public static final int MAX_BET = 25;

    private final Dealer dealer;
    private final Player[] players = new Player[NUM_PLAYERS];
    private final boolean[] wagersPlaced = new boolean[NUM_PLAYERS];
    private final boolean[] decisionMade = new boolean[NUM_PLAYERS];
    private final boolean[] anteCarried = new boolean[NUM_PLAYERS];

    private Phase phase;
    private boolean dealerQualified;
    private RoundResult lastResult;

    public GameService() {
        this(new Dealer());
    }

    /** Lets tests supply their own Dealer. */
    public GameService(Dealer dealer) {
        this.dealer = dealer;
        for (int i = 0; i < NUM_PLAYERS; i++) {
            players[i] = new Player("Player " + (i + 1));
        }
        newGame();
    }

    // =====================================================================
    // Game / round control
    // =====================================================================

    /** Starts a fresh game: winnings reset to 0, fresh deck, phase BETTING. */
    public void newGame() {
        for (int i = 0; i < NUM_PLAYERS; i++) {
            players[i].resetAll();
            anteCarried[i] = false;
        }
        dealer.getDeck().newDeck();
        startBettingPhase();
    }

    /** Moves from RESULTS to the next round's BETTING phase. Carried Antes stay in place. */
    public void nextRound() {
        requirePhase(Phase.RESULTS, "start the next round");
        for (int i = 0; i < NUM_PLAYERS; i++) {
            players[i].resetForNewRound(anteCarried[i]);
        }
        startBettingPhase();
    }

    private void startBettingPhase() {
        for (int i = 0; i < NUM_PLAYERS; i++) {
            wagersPlaced[i] = false;
            decisionMade[i] = false;
        }
        dealer.setDealersHand(new ArrayList<>());
        dealerQualified = false;
        lastResult = null;
        phase = Phase.BETTING;
    }

    // =====================================================================
    // BETTING
    // =====================================================================

    /**
     * Records a player's wagers. Can be called again during BETTING to change them.
     *
     * @param ante     required, $5-$25. If the Ante was carried over from last round,
     *                 it must equal the carried amount.
     * @param pairPlus 0 for no Pair Plus bet, otherwise $5-$25
     * @return null if accepted, otherwise a message explaining what is wrong
     */
    public String placeWagers(int playerIndex, int ante, int pairPlus) {
        checkIndex(playerIndex);
        requirePhase(Phase.BETTING, "place wagers");
        Player p = players[playerIndex];

        if (anteCarried[playerIndex] && ante != p.getAnteBet()) {
            return p.getName() + "'s Ante of $" + p.getAnteBet()
                    + " carried over from last round and can't be changed.";
        }
        if (ante < MIN_BET || ante > MAX_BET) {
            return "Ante must be between $" + MIN_BET + " and $" + MAX_BET + ".";
        }
        if (pairPlus != 0 && (pairPlus < MIN_BET || pairPlus > MAX_BET)) {
            return "Pair Plus must be $0 (no bet) or between $" + MIN_BET + " and $" + MAX_BET + ".";
        }

        p.setAnteBet(ante);
        p.setPairPlusBet(pairPlus);
        wagersPlaced[playerIndex] = true;
        return null;
    }

    public boolean hasPlacedWagers(int playerIndex) {
        checkIndex(playerIndex);
        return wagersPlaced[playerIndex];
    }

    /** True if this player's Ante was carried over (UI should lock the Ante field). */
    public boolean hasCarriedAnte(int playerIndex) {
        checkIndex(playerIndex);
        return anteCarried[playerIndex];
    }

    /** True when both players have valid wagers and cards can be dealt. */
    public boolean canDeal() {
        return phase == Phase.BETTING && wagersPlaced[0] && wagersPlaced[1];
    }

    /** Deals three cards to each player and the dealer. Moves to DECISION. */
    public void deal() {
        if (!canDeal()) {
            throw new IllegalStateException("Cannot deal: both players must place wagers during BETTING.");
        }
        for (Player p : players) {
            p.setHand(dealer.dealHand());
        }
        dealer.dealDealerHand();
        phase = Phase.DECISION;
    }

    // =====================================================================
    // DECISION
    // =====================================================================

    public boolean canDecide(int playerIndex) {
        checkIndex(playerIndex);
        return phase == Phase.DECISION && !decisionMade[playerIndex];
    }

    /** Player continues: places a Play wager equal to the Ante. */
    public void play(int playerIndex) {
        requireCanDecide(playerIndex);
        Player p = players[playerIndex];
        p.setPlayBet(p.getAnteBet());
        decisionMade[playerIndex] = true;
    }

    /** Player folds: forfeits Ante and Pair Plus. */
    public void fold(int playerIndex) {
        requireCanDecide(playerIndex);
        players[playerIndex].setFolded(true);
        decisionMade[playerIndex] = true;
    }

    public boolean hasDecided(int playerIndex) {
        checkIndex(playerIndex);
        return decisionMade[playerIndex];
    }

    /** True when both players have chosen Play or Fold. */
    public boolean canRevealDealer() {
        return phase == Phase.DECISION && decisionMade[0] && decisionMade[1];
    }

    /**
     * Reveals the dealer's hand and checks whether it qualifies. Moves to REVEAL.
     * @return true if the dealer has Queen-high or better
     */
    public boolean revealDealer() {
        if (!canRevealDealer()) {
            throw new IllegalStateException("Cannot reveal: both players must Play or Fold first.");
        }
        dealerQualified = ThreeCardLogic.dealerQualifies(dealer.getDealersHand());
        phase = Phase.REVEAL;
        return dealerQualified;
    }

    // =====================================================================
    // REVEAL -> RESULTS
    // =====================================================================

    /**
     * Settles every wager, updates cumulative winnings, and moves to RESULTS.
     *
     * Rules:
     * - Fold: lose Ante and Pair Plus.
     * - Pair Plus (not folded): paid by ThreeCardLogic.evalPPWinnings, else the bet is lost.
     *   Independent of the dealer.
     * - Dealer doesn't qualify: Play returned, Ante carried to next round (no win/loss now).
     * - Dealer qualifies: win = Ante and Play each pay 1:1; lose = both lost; tie = push.
     */
    public RoundResult resolveRound() {
        requirePhase(Phase.REVEAL, "resolve the round");
        ArrayList<Card> dealerHand = dealer.getDealersHand();
        int dealerCode = ThreeCardLogic.evalHand(dealerHand);

        List<PlayerResult> results = new ArrayList<>(NUM_PLAYERS);
        for (int i = 0; i < NUM_PLAYERS; i++) {
            results.add(settlePlayer(i, dealerHand));
        }

        lastResult = new RoundResult(dealerCode, ThreeCardLogic.handName(dealerCode),
                dealerQualified, results);
        phase = Phase.RESULTS;
        return lastResult;
    }

    private PlayerResult settlePlayer(int i, ArrayList<Card> dealerHand) {
        Player p = players[i];
        int handCode = ThreeCardLogic.evalHand(p.getHand());
        String handName = ThreeCardLogic.handName(handCode);
        int ante = p.getAnteBet();
        int pp = p.getPairPlusBet();

        int anteAndPlayNet;
        int pairPlusNet;
        Outcome outcome;
        boolean carry = false;
        String summary;

        if (p.hasFolded()) {
            outcome = Outcome.FOLD;
            anteAndPlayNet = -ante;
            pairPlusNet = -pp;
            summary = p.getName() + " folded and lost $" + (ante + pp) + ".";
        } else {
            int ppWin = ThreeCardLogic.evalPPWinnings(p.getHand(), pp);
            pairPlusNet = ppWin > 0 ? ppWin : -pp;

            if (!dealerQualified) {
                outcome = Outcome.DEALER_NOT_QUALIFIED;
                anteAndPlayNet = 0;
                carry = true;
                summary = "Dealer did not qualify. " + p.getName()
                        + "'s Play wager is returned and the $" + ante + " Ante carries over.";
            } else {
                int cmp = ThreeCardLogic.compareHands(dealerHand, p.getHand());
                int atRisk = ante + p.getPlayBet();
                if (cmp == ThreeCardLogic.PLAYER_WINS) {
                    outcome = Outcome.WIN;
                    anteAndPlayNet = atRisk;
                    summary = p.getName() + " beat the dealer with " + article(handName) + ".";
                } else if (cmp == ThreeCardLogic.DEALER_WINS) {
                    outcome = Outcome.LOSE;
                    anteAndPlayNet = -atRisk;
                    summary = "Dealer beat " + p.getName() + ".";
                } else {
                    outcome = Outcome.PUSH;
                    anteAndPlayNet = 0;
                    summary = p.getName() + " tied the dealer. Ante and Play are returned.";
                }
            }
            if (pp > 0) {
                summary += pairPlusNet > 0
                        ? " Pair Plus won $" + pairPlusNet + "."
                        : " Pair Plus lost $" + pp + ".";
            }
        }

        anteCarried[i] = carry;
        int roundNet = anteAndPlayNet + pairPlusNet;
        p.addWinnings(roundNet);

        return new PlayerResult(p.getName(), handCode, handName, outcome,
                anteAndPlayNet, pairPlusNet, roundNet, p.getTotalWinnings(), carry, summary);
    }

    // =====================================================================
    // Read-only state for the UI
    // =====================================================================

    public Phase getPhase() {
        return phase;
    }

    public Player getPlayer(int playerIndex) {
        checkIndex(playerIndex);
        return players[playerIndex];
    }

    /** Dealer's cards. Only show them face-up once the phase is REVEAL or RESULTS. */
    public ArrayList<Card> getDealerHand() {
        return dealer.getDealersHand();
    }

    public Dealer getDealer() {
        return dealer;
    }

    /** Only meaningful in REVEAL or RESULTS. */
    public boolean isDealerQualified() {
        return dealerQualified;
    }

    /** The most recent RoundResult, or null if the current round isn't resolved yet. */
    public RoundResult getLastResult() {
        return lastResult;
    }

    /** True while a round is in progress (useful for "are you sure you want to quit?"). */
    public boolean isRoundInProgress() {
        return phase == Phase.DECISION || phase == Phase.REVEAL;
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private void requirePhase(Phase expected, String action) {
        if (phase != expected) {
            throw new IllegalStateException("Cannot " + action + " during " + phase
                    + " (expected " + expected + ").");
        }
    }

    private void requireCanDecide(int playerIndex) {
        checkIndex(playerIndex);
        if (!canDecide(playerIndex)) {
            throw new IllegalStateException(players[playerIndex].getName()
                    + " cannot Play or Fold right now.");
        }
    }

    private static void checkIndex(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= NUM_PLAYERS) {
            throw new IllegalArgumentException("Player index must be 0 or 1, got " + playerIndex);
        }
    }

    private static String article(String handName) {
        return (handName.startsWith("A") || handName.startsWith("E") ? "an " : "a ") + handName;
    }
}
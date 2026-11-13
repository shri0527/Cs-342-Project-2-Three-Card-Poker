package edu.uic.cs342.poker.service;

/**
 * Everything the Results screen needs about one player's round.
 * All money values are net amounts (positive = won, negative = lost).
 *
 * @param playerName     e.g. "Player 1"
 * @param handCode       ThreeCardLogic.evalHand code
 * @param handName       e.g. "Pair"
 * @param outcome        how the Ante/Play wagers ended
 * @param anteAndPlayNet net result of Ante + Play for this round
 * @param pairPlusNet    net result of Pair Plus for this round (0 if no bet)
 * @param roundNet       anteAndPlayNet + pairPlusNet
 * @param totalWinnings  cumulative winnings after this round
 * @param anteCarried    true if the Ante stays on the table for next round
 * @param summary        one-line plain-English description for the UI
 */
public record PlayerResult(
        String playerName,
        int handCode,
        String handName,
        Outcome outcome,
        int anteAndPlayNet,
        int pairPlusNet,
        int roundNet,
        int totalWinnings,
        boolean anteCarried,
        String summary) {
}
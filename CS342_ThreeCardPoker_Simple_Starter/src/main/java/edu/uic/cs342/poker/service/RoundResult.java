package edu.uic.cs342.poker.service;

import java.util.List;

/**
 * Result of a resolved round: the dealer's hand plus one PlayerResult per player.
 *
 * @param dealerHandCode ThreeCardLogic.evalHand code for the dealer
 * @param dealerHandName e.g. "High Card"
 * @param dealerQualified true if the dealer had Queen-high or better
 * @param playerResults  index 0 = Player 1, index 1 = Player 2
 */
public record RoundResult(
        int dealerHandCode,
        String dealerHandName,
        boolean dealerQualified,
        List<PlayerResult> playerResults) {

    public RoundResult {
        playerResults = List.copyOf(playerResults);
    }

    public PlayerResult getPlayerResult(int playerIndex) {
        return playerResults.get(playerIndex);
    }
}
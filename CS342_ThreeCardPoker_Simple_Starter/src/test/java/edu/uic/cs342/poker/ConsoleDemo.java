package edu.uic.cs342.poker;

import edu.uic.cs342.poker.service.GameService;
import edu.uic.cs342.poker.service.PlayerResult;
import edu.uic.cs342.poker.service.RoundResult;

/** Plays one round in the console to show the backend working. Not part of the real app. */
public class ConsoleDemo {
    public static void main(String[] args) {
        GameService game = new GameService();

        System.out.println("Phase: " + game.getPhase());
        System.out.println("Bad wager test: " + game.placeWagers(0, 100, 0));
        game.placeWagers(0, 10, 5);   // Player 1: $10 Ante, $5 Pair Plus
        game.placeWagers(1, 15, 0);   // Player 2: $15 Ante, no Pair Plus

        game.deal();
        System.out.println("\nPhase: " + game.getPhase());
        System.out.println("Player 1 hand: " + game.getPlayer(0).getHand());
        System.out.println("Player 2 hand: " + game.getPlayer(1).getHand());

        game.play(0);
        game.fold(1);

        boolean qualified = game.revealDealer();
        System.out.println("\nPhase: " + game.getPhase());
        System.out.println("Dealer hand:   " + game.getDealerHand()
                + (qualified ? "  (qualifies)" : "  (does NOT qualify)"));

        RoundResult result = game.resolveRound();
        System.out.println("\nPhase: " + game.getPhase());
        System.out.println("Dealer has: " + result.dealerHandName());
        for (PlayerResult p : result.playerResults()) {
            System.out.println(p.playerName() + " (" + p.handName() + "): " + p.summary()
                    + "  Round: $" + p.roundNet() + "  Total: $" + p.totalWinnings());
        }
    }
}
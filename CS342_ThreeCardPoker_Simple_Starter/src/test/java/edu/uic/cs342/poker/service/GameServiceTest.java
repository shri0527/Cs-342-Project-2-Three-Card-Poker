package edu.uic.cs342.poker.service;

import edu.uic.cs342.poker.model.Card;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {

    private GameService game;

    @BeforeEach
    void setUp() {
        game = new GameService();
    }

    private static ArrayList<Card> hand(Card a, Card b, Card c) {
        ArrayList<Card> h = new ArrayList<>();
        h.add(a);
        h.add(b);
        h.add(c);
        return h;
    }

    /** Places wagers, deals, then swaps in known hands so outcomes are predictable. */
    private void dealKnownHands(ArrayList<Card> dealer, ArrayList<Card> p1, ArrayList<Card> p2,
                                int ante, int pairPlus) {
        assertNull(game.placeWagers(0, ante, pairPlus));
        assertNull(game.placeWagers(1, ante, pairPlus));
        game.deal();
        game.getPlayer(0).setHand(p1);
        game.getPlayer(1).setHand(p2);
        game.getDealer().setDealersHand(dealer);
    }

    // Reusable hands
    private final ArrayList<Card> kingHigh = hand(new Card('C', 13), new Card('H', 9), new Card('S', 3));
    private final ArrayList<Card> jackHigh = hand(new Card('C', 11), new Card('H', 9), new Card('S', 3));
    private final ArrayList<Card> pairOfFives = hand(new Card('D', 5), new Card('S', 5), new Card('H', 2));
    private final ArrayList<Card> tenHigh = hand(new Card('D', 10), new Card('S', 7), new Card('C', 2));

    @Test
    void startsInBettingPhase() {
        assertEquals(Phase.BETTING, game.getPhase());
        assertFalse(game.canDeal());
    }

    @Test
    void placeWagers_rejectsAnteOutOfRange() {
        assertNotNull(game.placeWagers(0, 4, 0));
        assertNotNull(game.placeWagers(0, 26, 0));
        assertFalse(game.hasPlacedWagers(0));
    }

    @Test
    void placeWagers_acceptsBoundaryValues() {
        assertNull(game.placeWagers(0, 5, 25));
        assertNull(game.placeWagers(1, 25, 5));
    }

    @Test
    void placeWagers_rejectsPairPlusOutOfRange() {
        assertNotNull(game.placeWagers(0, 10, 3));
        assertNotNull(game.placeWagers(0, 10, 30));
    }

    @Test
    void cannotDealUntilBothPlayersWager() {
        game.placeWagers(0, 10, 0);
        assertFalse(game.canDeal());
        assertThrows(IllegalStateException.class, game::deal);
        game.placeWagers(1, 10, 0);
        assertTrue(game.canDeal());
    }

    @Test
    void deal_givesEveryoneThreeCardsAndMovesToDecision() {
        game.placeWagers(0, 10, 0);
        game.placeWagers(1, 10, 0);
        game.deal();
        assertEquals(Phase.DECISION, game.getPhase());
        assertEquals(3, game.getPlayer(0).getHand().size());
        assertEquals(3, game.getPlayer(1).getHand().size());
        assertEquals(3, game.getDealerHand().size());
    }

    @Test
    void cannotPlayBeforeDeal() {
        assertThrows(IllegalStateException.class, () -> game.play(0));
    }

    @Test
    void play_setsPlayBetEqualToAnte() {
        game.placeWagers(0, 15, 0);
        game.placeWagers(1, 10, 0);
        game.deal();
        game.play(0);
        assertEquals(15, game.getPlayer(0).getPlayBet());
        assertThrows(IllegalStateException.class, () -> game.play(0)); // can't decide twice
    }

    @Test
    void cannotRevealUntilBothDecide() {
        game.placeWagers(0, 10, 0);
        game.placeWagers(1, 10, 0);
        game.deal();
        game.play(0);
        assertFalse(game.canRevealDealer());
        game.fold(1);
        assertTrue(game.canRevealDealer());
    }

    @Test
    void playerWins_anteAndPlayPay1to1() {
        dealKnownHands(kingHigh, pairOfFives, pairOfFives, 10, 0);
        game.play(0);
        game.play(1);
        assertTrue(game.revealDealer());
        RoundResult r = game.resolveRound();
        PlayerResult p1 = r.getPlayerResult(0);
        assertEquals(Outcome.WIN, p1.outcome());
        assertEquals(20, p1.roundNet());
        assertEquals(20, game.getPlayer(0).getTotalWinnings());
        assertEquals(Phase.RESULTS, game.getPhase());
    }

    @Test
    void dealerWins_playerLosesAnteAndPlay() {
        dealKnownHands(pairOfFives, kingHigh, kingHigh, 10, 0);
        game.play(0);
        game.play(1);
        game.revealDealer();
        PlayerResult p1 = game.resolveRound().getPlayerResult(0);
        assertEquals(Outcome.LOSE, p1.outcome());
        assertEquals(-20, p1.roundNet());
    }

    @Test
    void fold_losesAnteAndPairPlusEvenWithGoodHand() {
        dealKnownHands(kingHigh, pairOfFives, pairOfFives, 10, 5);
        game.fold(0);
        game.play(1);
        game.revealDealer();
        PlayerResult p1 = game.resolveRound().getPlayerResult(0);
        assertEquals(Outcome.FOLD, p1.outcome());
        assertEquals(-15, p1.roundNet());
    }

    @Test
    void pairPlusPaysEvenWhenDealerWins() {
        // Player has a pair (Pair Plus pays 1:1) but dealer has a higher pair.
        ArrayList<Card> dealerPairOfKings = hand(new Card('C', 13), new Card('D', 13), new Card('S', 4));
        dealKnownHands(dealerPairOfKings, pairOfFives, tenHigh, 10, 10);
        game.play(0);
        game.play(1);
        game.revealDealer();
        PlayerResult p1 = game.resolveRound().getPlayerResult(0);
        assertEquals(10, p1.pairPlusNet());
        assertEquals(-20, p1.anteAndPlayNet());
        assertEquals(-10, p1.roundNet());
    }

    @Test
    void dealerNotQualified_playReturnedAndAnteCarried() {
        dealKnownHands(jackHigh, kingHigh, kingHigh, 10, 0);
        game.play(0);
        game.play(1);
        assertFalse(game.revealDealer());
        PlayerResult p1 = game.resolveRound().getPlayerResult(0);
        assertEquals(Outcome.DEALER_NOT_QUALIFIED, p1.outcome());
        assertEquals(0, p1.roundNet());
        assertTrue(p1.anteCarried());

        game.nextRound();
        assertTrue(game.hasCarriedAnte(0));
        assertEquals(10, game.getPlayer(0).getAnteBet());
        assertNotNull(game.placeWagers(0, 20, 0));   // can't change a carried Ante
        assertNull(game.placeWagers(0, 10, 5));      // same Ante is fine
    }

    @Test
    void tie_isAPush() {
        ArrayList<Card> sameRanks = hand(new Card('D', 13), new Card('C', 9), new Card('H', 3));
        dealKnownHands(kingHigh, sameRanks, sameRanks, 10, 0);
        game.play(0);
        game.play(1);
        game.revealDealer();
        PlayerResult p1 = game.resolveRound().getPlayerResult(0);
        assertEquals(Outcome.PUSH, p1.outcome());
        assertEquals(0, p1.roundNet());
    }

    @Test
    void winningsAccumulateAcrossRounds() {
        dealKnownHands(kingHigh, pairOfFives, pairOfFives, 10, 0);
        game.play(0);
        game.play(1);
        game.revealDealer();
        game.resolveRound();
        game.nextRound();

        dealKnownHands(kingHigh, pairOfFives, pairOfFives, 5, 0);
        game.play(0);
        game.play(1);
        game.revealDealer();
        game.resolveRound();
        assertEquals(30, game.getPlayer(0).getTotalWinnings());
    }

    @Test
    void nextRound_onlyAllowedAfterResults() {
        assertThrows(IllegalStateException.class, game::nextRound);
    }

    @Test
    void newGame_resetsWinningsAndPhase() {
        dealKnownHands(kingHigh, pairOfFives, pairOfFives, 10, 0);
        game.play(0);
        game.play(1);
        game.revealDealer();
        game.resolveRound();
        game.newGame();
        assertEquals(0, game.getPlayer(0).getTotalWinnings());
        assertEquals(Phase.BETTING, game.getPhase());
        assertNull(game.getLastResult());
    }

    @Test
    void invalidPlayerIndexThrows() {
        assertThrows(IllegalArgumentException.class, () -> game.placeWagers(2, 10, 0));
    }
}
package edu.uic.cs342.poker.logic;

import edu.uic.cs342.poker.model.Card;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ThreeCardLogicTest {

    /** Builds a hand from codes like "QH", "10S", "AD". */
    static ArrayList<Card> hand(String... codes) {
        ArrayList<Card> cards = new ArrayList<>();
        for (String code : codes) {
            char suit = code.charAt(code.length() - 1);
            String rank = code.substring(0, code.length() - 1);
            int value = switch (rank) {
                case "J" -> 11;
                case "Q" -> 12;
                case "K" -> 13;
                case "A" -> 14;
                default -> Integer.parseInt(rank);
            };
            cards.add(new Card(suit, value));
        }
        return cards;
    }

    // ---------------- evalHand ----------------

    @Test
    void evalHand_straightFlush() {
        assertEquals(ThreeCardLogic.STRAIGHT_FLUSH, ThreeCardLogic.evalHand(hand("5H", "6H", "7H")));
    }

    @Test
    void evalHand_threeOfAKind() {
        assertEquals(ThreeCardLogic.THREE_OF_A_KIND, ThreeCardLogic.evalHand(hand("9C", "9D", "9S")));
    }

    @Test
    void evalHand_straightMixedSuits() {
        assertEquals(ThreeCardLogic.STRAIGHT, ThreeCardLogic.evalHand(hand("8C", "10D", "9S")));
    }

    @Test
    void evalHand_flush() {
        assertEquals(ThreeCardLogic.FLUSH, ThreeCardLogic.evalHand(hand("2D", "9D", "KD")));
    }

    @Test
    void evalHand_pair() {
        assertEquals(ThreeCardLogic.PAIR, ThreeCardLogic.evalHand(hand("JC", "4H", "JS")));
    }

    @Test
    void evalHand_highCard() {
        assertEquals(ThreeCardLogic.HIGH_CARD, ThreeCardLogic.evalHand(hand("2C", "7H", "KS")));
    }

    @Test
    void evalHand_aceLowStraight() {
        assertEquals(ThreeCardLogic.STRAIGHT, ThreeCardLogic.evalHand(hand("AC", "2H", "3S")));
    }

    @Test
    void evalHand_aceHighStraight() {
        assertEquals(ThreeCardLogic.STRAIGHT, ThreeCardLogic.evalHand(hand("QC", "KH", "AS")));
    }

    @Test
    void evalHand_kingAceTwoIsNotAStraight() {
        // No wrap-around straights.
        assertEquals(ThreeCardLogic.HIGH_CARD, ThreeCardLogic.evalHand(hand("KC", "AH", "2S")));
    }

    @Test
    void evalHand_aceLowStraightFlush() {
        assertEquals(ThreeCardLogic.STRAIGHT_FLUSH, ThreeCardLogic.evalHand(hand("AS", "2S", "3S")));
    }

    @Test
    void evalHand_cardOrderDoesNotMatter() {
        assertEquals(ThreeCardLogic.evalHand(hand("7H", "5H", "6H")),
                ThreeCardLogic.evalHand(hand("5H", "6H", "7H")));
    }

    @Test
    void evalHand_doesNotModifyInputOrder() {
        ArrayList<Card> h = hand("KS", "2C", "7H");
        List<Card> before = new ArrayList<>(h);
        ThreeCardLogic.evalHand(h);
        assertEquals(before, h);
    }

    @Test
    void evalHand_rejectsWrongHandSize() {
        assertThrows(IllegalArgumentException.class, () -> ThreeCardLogic.evalHand(hand("2C", "3C")));
    }

    // ---------------- evalPPWinnings ----------------

    @Test
    void ppWinnings_straightFlushPays40to1() {
        assertEquals(400, ThreeCardLogic.evalPPWinnings(hand("5H", "6H", "7H"), 10));
    }

    @Test
    void ppWinnings_threeOfAKindPays30to1() {
        assertEquals(150, ThreeCardLogic.evalPPWinnings(hand("9C", "9D", "9S"), 5));
    }

    @Test
    void ppWinnings_straightPays6to1() {
        assertEquals(60, ThreeCardLogic.evalPPWinnings(hand("8C", "10D", "9S"), 10));
    }

    @Test
    void ppWinnings_flushPays3to1() {
        assertEquals(75, ThreeCardLogic.evalPPWinnings(hand("2D", "9D", "KD"), 25));
    }

    @Test
    void ppWinnings_pairPays1to1() {
        assertEquals(20, ThreeCardLogic.evalPPWinnings(hand("JC", "4H", "JS"), 20));
    }

    @Test
    void ppWinnings_highCardPaysNothing() {
        assertEquals(0, ThreeCardLogic.evalPPWinnings(hand("2C", "7H", "AS"), 25));
    }

    @Test
    void ppWinnings_zeroBetPaysNothing() {
        assertEquals(0, ThreeCardLogic.evalPPWinnings(hand("5H", "6H", "7H"), 0));
    }

    // ---------------- compareHands ----------------

    @Test
    void compare_higherCategoryWins_player() {
        // Player flush beats dealer pair.
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("KC", "KD", "2S"), hand("2H", "6H", "9H")));
    }

    @Test
    void compare_higherCategoryWins_dealer() {
        // Dealer straight flush beats player three of a kind.
        assertEquals(ThreeCardLogic.DEALER_WINS,
                ThreeCardLogic.compareHands(hand("4C", "5C", "6C"), hand("QD", "QH", "QS")));
    }

    @Test
    void compare_straightBeatsFlush() {
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("2D", "9D", "KD"), hand("4C", "5H", "6S")));
    }

    @Test
    void compare_highCard_highestCardWins() {
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("QC", "8H", "3S"), hand("KD", "4C", "2H")));
    }

    @Test
    void compare_highCard_secondCardBreaksTie() {
        assertEquals(ThreeCardLogic.DEALER_WINS,
                ThreeCardLogic.compareHands(hand("KC", "9H", "3S"), hand("KD", "8C", "7H")));
    }

    @Test
    void compare_highCard_thirdCardBreaksTie() {
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("KC", "9H", "3S"), hand("KD", "9C", "4H")));
    }

    @Test
    void compare_pair_higherPairWins() {
        // Pair of 8s beats pair of 5s even though the 5s have an Ace kicker.
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("5C", "5H", "AS"), hand("8D", "8C", "2H")));
    }

    @Test
    void compare_pair_samePairKickerDecides() {
        assertEquals(ThreeCardLogic.DEALER_WINS,
                ThreeCardLogic.compareHands(hand("10C", "10H", "KS"), hand("10D", "10S", "QH")));
    }

    @Test
    void compare_aceLowStraightLosesToTwoThreeFour() {
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("AC", "2H", "3S"), hand("2D", "3C", "4H")));
    }

    @Test
    void compare_aceHighStraightBeatsKingHighStraight() {
        assertEquals(ThreeCardLogic.DEALER_WINS,
                ThreeCardLogic.compareHands(hand("QC", "KH", "AS"), hand("JD", "QS", "KC")));
    }

    @Test
    void compare_identicalRanksDifferentSuitsTie() {
        assertEquals(ThreeCardLogic.TIE,
                ThreeCardLogic.compareHands(hand("KC", "9H", "3S"), hand("KD", "9S", "3C")));
    }

    @Test
    void compare_flushTieBrokenByHighCard() {
        assertEquals(ThreeCardLogic.PLAYER_WINS,
                ThreeCardLogic.compareHands(hand("2D", "9D", "KD"), hand("3S", "5S", "AS")));
    }

    // ---------------- dealerQualifies / handName ----------------

    @Test
    void dealerQualifies_queenHighQualifies() {
        assertTrue(ThreeCardLogic.dealerQualifies(hand("QC", "5H", "2S")));
    }

    @Test
    void dealerQualifies_jackHighDoesNotQualify() {
        assertFalse(ThreeCardLogic.dealerQualifies(hand("JC", "9H", "2S")));
    }

    @Test
    void dealerQualifies_lowPairQualifies() {
        assertTrue(ThreeCardLogic.dealerQualifies(hand("2C", "2H", "7S")));
    }

    @Test
    void handName_returnsReadableNames() {
        assertEquals("Straight Flush", ThreeCardLogic.handName(ThreeCardLogic.STRAIGHT_FLUSH));
        assertEquals("High Card", ThreeCardLogic.handName(ThreeCardLogic.HIGH_CARD));
    }

    // ---------------- isBestPlay ----------------

    @Test
    void bestPlay_queenSixFourPlays() {
        assertTrue(ThreeCardLogic.isBestPlay(hand("QC", "6H", "4S")));
    }

    @Test
    void bestPlay_queenSixThreeFolds() {
        assertFalse(ThreeCardLogic.isBestPlay(hand("QC", "6H", "3S")));
    }

    @Test
    void bestPlay_queenSevenTwoPlays() {
        // Second card beats the 6, so it is better than Q-6-4.
        assertTrue(ThreeCardLogic.isBestPlay(hand("QC", "7H", "2S")));
    }

    @Test
    void bestPlay_kingHighAlwaysPlays() {
        assertTrue(ThreeCardLogic.isBestPlay(hand("KC", "3H", "2S")));
    }

    @Test
    void bestPlay_jackHighFolds() {
        assertFalse(ThreeCardLogic.isBestPlay(hand("JC", "9H", "4S")));
    }

    @Test
    void bestPlay_lowPairPlays() {
        assertTrue(ThreeCardLogic.isBestPlay(hand("2C", "2H", "5S")));
    }

    @Test
    void bestPlay_lowStraightPlays() {
        assertTrue(ThreeCardLogic.isBestPlay(hand("AC", "2H", "3S")));
    }
}
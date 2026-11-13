package edu.uic.cs342.poker.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DeckAndDealerTest {

    // ---------------- Deck ----------------

    @Test
    void newDeck_has52Cards() {
        assertEquals(52, new Deck().size());
    }

    @Test
    void newDeck_allCardsUnique() {
        assertEquals(52, new HashSet<>(new Deck()).size());
    }

    @Test
    void newDeck_has13OfEachSuit() {
        Deck deck = new Deck();
        for (char suit : Card.SUITS) {
            long count = deck.stream().filter(c -> c.getSuit() == suit).count();
            assertEquals(13, count, "suit " + suit);
        }
    }

    @Test
    void newDeck_hasFourOfEachValue2Through14() {
        Deck deck = new Deck();
        for (int v = 2; v <= 14; v++) {
            final int value = v;
            assertEquals(4, deck.stream().filter(c -> c.getValue() == value).count(), "value " + v);
        }
    }

    @Test
    void shuffle_keepsSameCards() {
        Deck deck = new Deck();
        Set<Card> before = new HashSet<>(deck);
        deck.shuffle();
        assertEquals(52, deck.size());
        assertEquals(before, new HashSet<>(deck));
    }

    @Test
    void shuffle_changesOrder() {
        Deck deck = new Deck(new Random(42));
        List<Card> before = new ArrayList<>(deck);
        deck.shuffle();
        assertNotEquals(before, new ArrayList<>(deck));
    }

    @Test
    void draw_removesOneCard() {
        Deck deck = new Deck();
        Card top = deck.get(deck.size() - 1);
        assertEquals(top, deck.draw());
        assertEquals(51, deck.size());
        assertFalse(deck.contains(top));
    }

    @Test
    void reset_restoresFullDeckAfterDrawing() {
        Deck deck = new Deck();
        for (int i = 0; i < 20; i++) {
            deck.draw();
        }
        deck.reset();
        assertEquals(52, deck.size());
        assertEquals(52, new HashSet<>(deck).size());
    }

    @Test
    void draw_fromEmptyDeckThrows() {
        Deck deck = new Deck();
        deck.clear();
        assertThrows(IllegalStateException.class, deck::draw);
    }

    // ---------------- Dealer ----------------

    @Test
    void dealHand_returnsThreeCards() {
        assertEquals(3, new Dealer().dealHand().size());
    }

    @Test
    void dealHand_removesCardsFromDeck() {
        Dealer dealer = new Dealer();
        dealer.dealHand();
        assertEquals(49, dealer.cardsRemaining());
    }

    @Test
    void dealHand_cardsAreUniqueAcrossHands() {
        Dealer dealer = new Dealer();
        Set<Card> seen = new HashSet<>();
        for (int i = 0; i < 3; i++) {          // 2 players + dealer
            seen.addAll(dealer.dealHand());
        }
        assertEquals(9, seen.size());
    }

    @Test
    void dealHand_dealtCardsNoLongerInDeck() {
        Dealer dealer = new Dealer();
        ArrayList<Card> hand = dealer.dealHand();
        for (Card c : hand) {
            assertFalse(dealer.getDeck().contains(c));
        }
    }

    @Test
    void dealHand_reshufflesWhen34OrFewerCardsRemain() {
        Dealer dealer = new Dealer();
        for (int i = 0; i < 6; i++) {          // 52 - 18 = 34 left
            dealer.dealHand();
        }
        assertEquals(34, dealer.cardsRemaining());
        dealer.dealHand();                      // triggers a fresh deck, then deals 3
        assertEquals(49, dealer.cardsRemaining());
    }

    @Test
    void dealDealerHand_storesDealersHand() {
        Dealer dealer = new Dealer();
        ArrayList<Card> hand = dealer.dealDealerHand();
        assertEquals(3, dealer.getDealersHand().size());
        assertEquals(hand, dealer.getDealersHand());
    }

    // ---------------- Card ----------------

    @Test
    void card_rejectsInvalidValue() {
        assertThrows(IllegalArgumentException.class, () -> new Card('H', 15));
        assertThrows(IllegalArgumentException.class, () -> new Card('H', 1));
    }

    @Test
    void card_labelsFaceCards() {
        assertEquals("A", new Card('S', 14).getRankLabel());
        assertEquals("QH.png", new Card('H', 12).getImageName());
    }
}
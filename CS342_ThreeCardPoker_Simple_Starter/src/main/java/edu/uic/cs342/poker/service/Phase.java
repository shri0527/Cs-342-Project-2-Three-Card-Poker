package edu.uic.cs342.poker.service;

/**
 * Stages of a round. Matches the wireframe's flow:
 * BETTING -> DECISION -> REVEAL -> RESULTS -> (next round) BETTING.
 */
public enum Phase {
    /** Players enter Ante (required) and Pair Plus (optional) wagers. Then deal. */
    BETTING,
    /** Cards are dealt; each player chooses Play or Fold. Dealer cards hidden. */
    DECISION,
    /** Dealer's cards are shown and qualification is known. Then resolve. */
    REVEAL,
    /** Round is resolved; results and payouts are available. */
    RESULTS
}
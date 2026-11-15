package edu.uic.cs342.poker.ui;

/** Text formatting helpers shared by the screens. */
public final class Format {

    private Format() {
    }

    /**
     * Money with the sign spelled out: "+$20", "-$15", "$0".
     * The sign is part of the text so win/loss never depends on color alone.
     */
    public static String signed(int amount) {
        if (amount > 0) {
            return "+$" + amount;
        }
        if (amount < 0) {
            return "-$" + Math.abs(amount);
        }
        return "$0";
    }

    public static String money(int amount) {
        return "$" + amount;
    }
}
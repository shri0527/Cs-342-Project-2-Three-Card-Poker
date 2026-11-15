package edu.uic.cs342.poker.ui;

import edu.uic.cs342.poker.model.Card;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.util.Duration;

import java.util.List;

/**
 * Every animation in the app. Each one explains a game event:
 *  - screenFadeIn: tells the user the screen changed.
 *  - dealCards:    shows where the cards came from and who got them.
 *  - flipReveal:   shows the dealer's hidden cards being turned over.
 *  - revealResult: draws the eye to each player's outcome and winnings change.
 *
 * "Reduce motion" runs the same animation at a very high rate, so the end state is always
 * identical and the app stays understandable with motion off.
 */
public final class Animations {

    private static final double REDUCED_RATE = 100;

    private Animations() {
    }

    /** Plays an animation, honoring the Reduce motion setting. */
    public static void play(Animation animation, SceneNavigator nav) {
        animation.setRate(nav.isReduceMotion() ? REDUCED_RATE : 1);
        animation.play();
    }

    public static void screenFadeIn(Node root, SceneNavigator nav) {
        root.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(350), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.setOnFinished(e -> root.setOpacity(1));
        play(fade, nav);
    }

    /** Slides each card from the deck to its slot, one after another. */
    public static Animation dealCards(List<CardView> cards, Node deck, Runnable onDone) {
        if (deck.getScene() != null) {
            Parent root = deck.getScene().getRoot();
            root.applyCss();
            root.layout();
        }
        Point2D deckCenter = deck.localToScene(
                deck.getLayoutBounds().getWidth() / 2, deck.getLayoutBounds().getHeight() / 2);

        SequentialTransition sequence = new SequentialTransition();
        for (CardView card : cards) {
            Point2D cardCenter = card.localToScene(card.getWidth() / 2, card.getHeight() / 2);
            card.setTranslateX(deckCenter.getX() - cardCenter.getX());
            card.setTranslateY(deckCenter.getY() - cardCenter.getY());
            card.setOpacity(0);

            FadeTransition fade = new FadeTransition(Duration.millis(100), card);
            fade.setToValue(1);
            TranslateTransition slide = new TranslateTransition(Duration.millis(260), card);
            slide.setToX(0);
            slide.setToY(0);
            sequence.getChildren().add(new ParallelTransition(fade, slide));
        }
        sequence.setOnFinished(e -> {
            for (CardView card : cards) {
                card.setTranslateX(0);
                card.setTranslateY(0);
                card.setOpacity(1);
            }
            onDone.run();
        });
        return sequence;
    }

    /** Turns the dealer's cards over one at a time, swapping to the face at the halfway point. */
    public static Animation flipReveal(List<CardView> cards, List<Card> faces, Runnable onDone) {
        SequentialTransition sequence = new SequentialTransition();
        for (int i = 0; i < cards.size(); i++) {
            CardView view = cards.get(i);
            Card face = faces.get(i);

            ScaleTransition close = new ScaleTransition(Duration.millis(160), view);
            close.setToX(0);
            close.setOnFinished(e -> view.showFace(face));
            ScaleTransition open = new ScaleTransition(Duration.millis(160), view);
            open.setToX(1);

            sequence.getChildren().addAll(close, open, new PauseTransition(Duration.millis(80)));
        }
        sequence.setOnFinished(e -> {
            for (int i = 0; i < cards.size(); i++) {
                cards.get(i).setScaleX(1);
                cards.get(i).showFace(faces.get(i));
            }
            onDone.run();
        });
        return sequence;
    }

    /** Briefly enlarges a node, then returns it to normal size. */
    public static Animation emphasize(Node node) {
        ScaleTransition pulse = new ScaleTransition(Duration.millis(220), node);
        pulse.setFromX(1);
        pulse.setFromY(1);
        pulse.setToX(1.3);
        pulse.setToY(1.3);
        pulse.setCycleCount(2);
        pulse.setAutoReverse(true);
        pulse.setOnFinished(e -> {
            node.setScaleX(1);
            node.setScaleY(1);
        });
        return pulse;
    }

    /** Fades in an outcome badge, then pulses the round's net winnings. */
    public static Animation revealResult(Node badge, Node amount) {
        badge.setOpacity(0);
        FadeTransition fade = new FadeTransition(Duration.millis(300), badge);
        fade.setToValue(1);
        SequentialTransition sequence = new SequentialTransition(fade, emphasize(amount));
        sequence.setOnFinished(e -> badge.setOpacity(1));
        return sequence;
    }
}
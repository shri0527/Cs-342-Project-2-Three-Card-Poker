package edu.uic.cs342.poker.ui;

import edu.uic.cs342.poker.model.Card;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A card drawn with CSS: an empty slot, a face-down card, or a face-up card showing
 * a rank and a suit symbol. The suit symbol (not just red/black) tells suits apart.
 */
public class CardView extends StackPane {

    public static final double WIDTH = 76;
    public static final double HEIGHT = 106;

    public enum Mode { EMPTY, BACK, FACE }

    private final Label rankLabel = new Label();
    private final Label suitLabel = new Label();
    private final VBox face = new VBox(0, rankLabel, suitLabel);
    private Mode mode = Mode.EMPTY;
    private Card card;
    private final DotPattern dots = new DotPattern();

    public CardView() {
        this(WIDTH, HEIGHT);
    }

    /** A card of a custom size, e.g. the larger dealer cards. */
    public CardView(double width, double height) {
        setMinSize(width, height);
        setPrefSize(width, height);
        setMaxSize(width, height);
        getStyleClass().add("card");
        if (width > WIDTH) {
            getStyleClass().add("card-large");
        }
        rankLabel.getStyleClass().add("card-rank");
        suitLabel.getStyleClass().add("card-suit");
        face.setAlignment(Pos.CENTER);
        getChildren().addAll(dots, face);
        showEmpty();
    }

    public void showEmpty() {
        apply(Mode.EMPTY, null);
        setAccessibleText("Empty card slot");
    }

    public void showBack() {
        apply(Mode.BACK, null);
        setAccessibleText("Face-down card");
    }

    public void showFace(Card c) {
        apply(Mode.FACE, c);
        rankLabel.setText(c.getRankLabel());
        suitLabel.setText(symbol(c.getSuit()));
        setAccessibleText(c.toString());
    }

    /** Dims the card for a folded hand. Set from code so it never fights CSS or animations. */
    public void setFolded(boolean folded) {
        setOpacity(folded ? 0.5 : 1.0);
    }

    public Mode getMode() {
        return mode;
    }

    public Card getCard() {
        return card;
    }

    private void apply(Mode newMode, Card newCard) {
        mode = newMode;
        card = newCard;
        getStyleClass().removeAll("card-empty", "card-back", "card-face", "card-red", "card-black");
        switch (newMode) {
            case EMPTY -> getStyleClass().add("card-empty");
            case BACK -> getStyleClass().add("card-back");
            case FACE -> {
                getStyleClass().add("card-face");
                char s = newCard.getSuit();
                getStyleClass().add(s == 'H' || s == 'D' ? "card-red" : "card-black");
            }
        }
        face.setVisible(newMode == Mode.FACE);
        dots.setVisible(newMode == Mode.BACK);
    }

    public static String symbol(char suit) {
        return switch (suit) {
            case 'C' -> "\u2663";
            case 'D' -> "\u2666";
            case 'H' -> "\u2665";
            default -> "\u2660";
        };
    }
}
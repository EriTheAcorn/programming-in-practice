import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Deck implements Iterable<Card> {
    ArrayList<Card> deck;

    public Deck() {
        deck = new ArrayList<Card>(Rank.values().length * Suit.values().length);

        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
    }

    public Deck shuffle() {
        Collections.shuffle(deck);
        return this;
    }

    public List<Card> getCards() {
        return List.copyOf(deck);
    }

    @Override
    public Iterator<Card> iterator() {
        return deck.iterator();
    }
}

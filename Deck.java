import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

public class Deck implements Iterable<Card>{
    ArrayList<Card> deck;

    public Deck() {
        deck = new ArrayList<Card>(Rank.values().length * Suit.values().length); //for efficiency

        for(Suit s : Suit.values())
            for(Rank r : Rank.values())
                deck.add(new Card(s,r));
    }

    public Deck shuffle() {
        Collections.shuffle(deck);
        return this;
    }

    @Override
    public Iterator<Card> iterator() {
        return deck.iterator();
    }
}

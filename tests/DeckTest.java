import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

class DeckTest {
    @Test
    void createsOneCardForEverySuitAndRank() {
        Deck deck = new Deck();
        List<Card> cards = deck.getCards();
        Set<String> uniqueCards = new HashSet<>();

        for (Card card : cards) {
            uniqueCards.add(card.toString());
        }

        assertEquals(Suit.values().length * Rank.values().length, cards.size());
        assertEquals(cards.size(), uniqueCards.size());
    }

    @Test
    void exposesAnImmutableCardListAndIterableCards() {
        Deck deck = new Deck();
        List<Card> cards = deck.getCards();

        assertThrows(UnsupportedOperationException.class, () -> cards.add(new Card(Suit.HEARTS, Rank.ACE)));
        assertEquals(cards, toList(deck));
    }

    @Test
    void shuffleReturnsTheDeckAndKeepsAllCards() {
        Deck deck = new Deck();

        assertSame(deck, deck.shuffle());
        assertEquals(Suit.values().length * Rank.values().length, deck.getCards().size());
        assertEquals(deck.getCards().size(), deck.getCards().stream()
                .map(Card::toString).collect(Collectors.toSet()).size());
    }

    private static List<Card> toList(Deck deck) {
        java.util.ArrayList<Card> cards = new java.util.ArrayList<>();
        for (Card card : deck) {
            cards.add(card);
        }
        return cards;
    }
}

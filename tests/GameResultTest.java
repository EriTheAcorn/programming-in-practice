import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class GameResultTest {
    @Test
    void storesRoundDetailsAndCountsCardsDealt() {
        List<Card> cards = cards(Rank.TWO, Rank.ACE, Rank.KING, Rank.ACE);
        GameResult result = new GameResult(1.0, "Morgan", cards, Rank.ACE, 2, 2, UUID.randomUUID());

        assertEquals(1.0, result.getScore());
        assertEquals("Morgan", result.getPlayerName());
        assertEquals(cards, result.getCards());
        assertEquals(Rank.ACE, result.getRankToSearchFor());
        assertEquals(2, result.getNumberOfMatchesToSearchFor());
        assertEquals(2, result.getNumberOfCardsNeededGuess());
        assertEquals(4, result.getNumberOfCardsDealt());
    }

    @Test
    void copiesCardsWhenCreatedAndReturnsAnImmutableList() {
        List<Card> cards = new ArrayList<>(cards(Rank.ACE, Rank.TWO, Rank.ACE));
        GameResult result = new GameResult(0.0, "Morgan", cards, Rank.ACE, 2, 3, UUID.randomUUID());

        cards.clear();

        assertEquals(3, result.getCards().size());
        assertThrows(UnsupportedOperationException.class,
                () -> result.getCards().add(new Card(Suit.HEARTS, Rank.ACE)));
    }

    private static List<Card> cards(Rank... ranks) {
        List<Card> cards = new ArrayList<>();
        for (Rank rank : ranks) {
            cards.add(new Card(Suit.DIAMONDS, rank));
        }
        return cards;
    }
}

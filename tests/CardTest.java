import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CardTest {
    @Test
    void storesSuitAndRank() {
        Card card = new Card(Suit.HEARTS, Rank.QUEEN);

        assertEquals(Suit.HEARTS, card.getSuit());
        assertEquals(Rank.QUEEN, card.getRank());
    }

    @Test
    void formatsSuitAndRankForDisplay() {
        Card card = new Card(Suit.HEARTS, Rank.QUEEN);

        assertEquals("HEARTS: QUEEN", card.toString());
    }
}

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class SuitTest {
    @Test
    void providesAllSuitsInDeckOrder() {
        assertArrayEquals(new Suit[]{Suit.DIAMONDS, Suit.CLUBS, Suit.SPADES, Suit.HEARTS}, Suit.values());
    }
}

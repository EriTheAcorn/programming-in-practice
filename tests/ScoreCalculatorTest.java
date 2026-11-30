import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ScoreCalculatorTest {
    @Test
    void returnsZeroWhenGuessMatchesActualCount() {
        assertEquals(0.0, ScoreCalculator.calculateScore(14, 14, 2));
    }

    @Test
    void calculatesAbsoluteDifferencePerMatch() {
        assertEquals(2.0, ScoreCalculator.calculateScore(10, 16, 3));
        assertEquals(2.0, ScoreCalculator.calculateScore(16, 10, 3));
    }

    @Test
    void roundsScoresToOneDecimalPlace() {
        assertEquals(1.7, ScoreCalculator.calculateScore(10, 15, 3));
    }
}

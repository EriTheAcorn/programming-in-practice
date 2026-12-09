import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class LeaderboardTest {
    @Test
    void returnsAtMostFiveMatchingResultsOrderedByScore() {
        List<GameResult> results = new ArrayList<>();
        for (int score : List.of(5, 2, 4, 1, 3, 0)) {
            results.add(result("Player " + score, score, 2));
        }
        results.add(result("Different round", 0, 3));

        List<GameResult> topFive = Leaderboard.topFive(results, 2);

        assertEquals(List.of("Player 0", "Player 1", "Player 2", "Player 3", "Player 4"),
                topFive.stream().map(GameResult::getPlayerName).toList());
    }

    @Test
    void preservesInputOrderForTiedScores() {
        GameResult first = result("First", 1, 3);
        GameResult second = result("Second", 1, 3);

        assertEquals(List.of(first, second), Leaderboard.topFive(List.of(first, second), 3));
    }

    @Test
    void rejectsUnsupportedMatchCounts() {
        for (int matchCount : List.of(1, 5)) {
            assertThrows(IllegalArgumentException.class,
                    () -> Leaderboard.topFive(List.of(), matchCount));
        }
    }

    private static GameResult result(String name, double score, int matches) {
        return new GameResult(score, name, List.of(new Card(Suit.DIAMONDS, Rank.ACE)), Rank.ACE, matches, 2,
                UUID.randomUUID());
    }
}

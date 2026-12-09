import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class AchievementsTest {
    @Test
    void countsResultsCaseInsensitivelyAndAwardsExactPredictionsAndMilestones() {
        List<GameResult> results = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            results.add(result(i == 0 ? " Alice " : "ALICE", 2, i == 0 ? 2 : 3, UUID.randomUUID()));
        }

        Achievements.Progress progress = Achievements.forPlayer("alice", results);

        assertEquals(20, progress.gamesPlayed());
        assertEquals(Set.of("Perfect prediction", "1 game played", "5 games played",
                "10 games played", "20 games played"), progress.badges());
        assertTrue(progress.winningMatchCounts().isEmpty());
        assertTrue(Achievements.forPlayer("Computer", results).badges().isEmpty());
    }

    @Test
    void awardsOnlyThresholdsActuallyReached() {
        List<GameResult> results = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            results.add(result("Alice", 2, 3, UUID.randomUUID()));
        }
        assertEquals(Set.of("1 game played"), Achievements.forPlayer("Alice", results).badges());
        results.add(result("Alice", 2, 3, UUID.randomUUID()));
        assertEquals(Set.of("1 game played", "5 games played"),
                Achievements.forPlayer("Alice", results).badges());
    }

    @Test
    void onlyCountsCompletedGamesAndSoleMultiplayerWins() {
        List<GameResult> results = new ArrayList<>();
        UUID two = UUID.randomUUID();
        UUID three = UUID.randomUUID();
        UUID four = UUID.randomUUID();
        UUID tie = UUID.randomUUID();
        UUID solo = UUID.randomUUID();
        addGame(results, two, 2, 2, 4, "Computer");
        addGame(results, three, 3, 3, 5, "Bob");
        addGame(results, tie, 4, 4, 4, "Bob");
        results.add(result("Alice", 4, 4, solo));

        Achievements.Progress beforeLastWin = Achievements.forPlayer("Alice", results);
        assertEquals(4, beforeLastWin.gamesPlayed());
        assertEquals(Set.of(2, 3), beforeLastWin.winningMatchCounts());
        assertFalse(beforeLastWin.badges().contains("Winner with every match count"));

        addGame(results, four, 4, 4, 6, "Bob");
        Achievements.Progress afterLastWin = Achievements.forPlayer("Alice", results);
        assertEquals(5, afterLastWin.gamesPlayed());
        assertEquals(Set.of(2, 3, 4), afterLastWin.winningMatchCounts());
        assertTrue(afterLastWin.badges().contains("Winner with every match count"));
    }

    @Test
    void computerCanWin() {
        UUID finished = UUID.randomUUID();
        List<GameResult> results = new ArrayList<>();
        addGame(results, finished, 2, 4, 2, "Computer");

        Achievements.Progress progress = Achievements.forPlayer("Alice", results);
        assertEquals(1, progress.gamesPlayed());
        assertFalse(progress.perfectPrediction());
        assertTrue(progress.winningMatchCounts().isEmpty());
    }

    private static void addGame(List<GameResult> results, UUID id, int matches, int aliceGuess,
                                int opponentGuess, String opponent) {
        results.add(result("Alice", matches, aliceGuess, id));
        results.add(result(opponent, matches, opponentGuess, id));
    }

    private static GameResult result(String name, int matches, int guess, UUID id) {
        List<Card> cards = List.of(new Card(Suit.HEARTS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE),
                new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.SPADES, Rank.ACE));
        return new GameResult(ScoreCalculator.calculateScore(matches, guess, matches),
                name, cards, Rank.ACE, matches, guess, id);
    }
}

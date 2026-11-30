import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PlayGameTest {
    private final PrintStream originalOutput = System.out;
    private final PrintStream originalError = System.err;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private final ByteArrayOutputStream error = new ByteArrayOutputStream();

    @TempDir
    Path tempDir;

    @BeforeEach
    void captureOutput() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(error, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOutput);
        System.setErr(originalError);
    }

    @Test
    void savesEveryPlayerResultAndAnnouncesTheWinner() {
        List<GameResult> savedResults = new ArrayList<>();
        RecordingConsoleInput consoleInput = new RecordingConsoleInput(
                List.of("Alice", "Bob"), List.of(3, 5));

        new PlayGame(consoleInput, new FixedDeck(), new ResultStore(tempDir.resolve("results.csv")), savedResults);

        assertEquals(2, savedResults.size());
        assertEquals(List.of("Alice", "Bob"), savedResults.stream().map(GameResult::getPlayerName).toList());
        assertEquals(2, consoleInput.replayedResults.size());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Winner: Alice with a score of 0.0"));
        assertTrue(error.toString(StandardCharsets.UTF_8).isEmpty());
    }

    @Test
    void announcesATieWhenPlayersHaveEqualScores() {
        RecordingConsoleInput consoleInput = new RecordingConsoleInput(
                List.of("Alice", "Bob"), List.of(3, 3));

        new PlayGame(consoleInput, new FixedDeck(), new ResultStore(tempDir.resolve("results.csv")),
                new ArrayList<>());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Winners (tie): Alice, Bob with a score of 0.0"));
    }

    @Test
    void reportsSaveErrorsAndContinuesToReplayOffer() {
        RecordingConsoleInput consoleInput = new RecordingConsoleInput(List.of("Alice"), List.of(3));
        List<GameResult> savedResults = new ArrayList<>();
        Path invalidPath = tempDir.resolve("missing-directory/results.csv");

        new PlayGame(consoleInput, new FixedDeck(), new ResultStore(invalidPath), savedResults);

        assertTrue(savedResults.isEmpty());
        assertEquals(1, consoleInput.replayedResults.size());
        assertTrue(error.toString(StandardCharsets.UTF_8).contains("Could not save result for Alice:"));
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Winner:"));
    }

    private static class FixedDeck extends Deck {
        private final List<Card> cards = List.of(
                new Card(Suit.DIAMONDS, Rank.ACE),
                new Card(Suit.DIAMONDS, Rank.TWO),
                new Card(Suit.DIAMONDS, Rank.ACE),
                new Card(Suit.DIAMONDS, Rank.THREE));

        @Override
        public Deck shuffle() {
            return this;
        }

        @Override
        public List<Card> getCards() {
            return cards;
        }

        @Override
        public Iterator<Card> iterator() {
            return cards.iterator();
        }
    }

    private static class RecordingConsoleInput extends ConsoleInput {
        private final List<String> names;
        private final List<Integer> guesses;
        private int activePlayer;
        private List<GameResult> replayedResults = List.of();

        private RecordingConsoleInput(List<String> names, List<Integer> guesses) {
            this.names = names;
            this.guesses = guesses;
        }

        @Override
        public void setNumberOfPlayers() {
        }

        @Override
        public int getNumberOfPlayers() {
            return names.size();
        }

        @Override
        public void setPlayerName(int playerNumber) {
            activePlayer = playerNumber - 1;
        }

        @Override
        public String getPlayerName() {
            return names.get(activePlayer);
        }

        @Override
        public void setRankToSearchFor(String playerName) {
            activePlayer = names.indexOf(playerName);
        }

        @Override
        public void setNumberOfMatchesToSearchFor() {
        }

        @Override
        public void setNumberOfCardsGuess() {
        }

        @Override
        public Rank getRankToSearchFor() {
            return Rank.ACE;
        }

        @Override
        public int getNumberOfMatchesToSearchFor() {
            return 2;
        }

        @Override
        public int getNumberOfCardsNeededGuess() {
            return guesses.get(activePlayer);
        }

        @Override
        public void resultMessage(GameResult result) {
        }

        @Override
        public void offerReplay(List<GameResult> results) {
            replayedResults = results;
        }
    }
}

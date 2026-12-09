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
import java.util.Scanner;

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
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Alice | rank: ACE | matches: 2 | guess: 3 | dealt: 3 | score: 0.0"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Bob | rank: ACE | matches: 2 | guess: 5 | dealt: 3 | score: 1.0"));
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
        assertTrue(error.toString(StandardCharsets.UTF_8).contains("Could not save game"));
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Winner:"));
    }

    @Test
    void clearsBetweenTurnsOnlyAfterThePreviousPlayerCanReadTheirResult() {
        ConsoleInput input = new ConsoleInput(new Scanner("2\nAlice\nBob\nA\n2\n3\n\nA\n2\n3\nN\n"),
                () -> {}, true);
        List<GameResult> savedResults = new ArrayList<>();

        new PlayGame(input, new FixedDeck(), new ResultStore(tempDir.resolve("results.csv")), savedResults);

        String text = output.toString(StandardCharsets.UTF_8);
        String clear = "\033[2J\033[H";
        assertEquals(2, savedResults.size());
        assertTrue(text.contains("Score: 0.0 (lower is better)\nNext player: Bob\n"
                + "Press Enter to continue.\n" + clear + "Turn 2 of 2: Bob\n"));
        assertEquals(3, text.split("\033\\[2J\033\\[H", -1).length - 1);
    }

    @Test
    void cancellingDuringSetupDoesNotPlayOrSaveAnyRounds() {
        for (String setup : List.of("b\n\n", "2\nAlice\nB\n\n")) {
            List<GameResult> savedResults = new ArrayList<>();
            FixedDeck deck = new FixedDeck();
            ConsoleInput input = new ConsoleInput(new Scanner(setup), () -> {}, false);
            Path path = tempDir.resolve("cancelled-results.csv");

            new PlayGame(input, deck, new ResultStore(path), savedResults);

            assertTrue(savedResults.isEmpty());
            assertFalse(java.nio.file.Files.exists(path));
        }
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Game setup cancelled."));
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Turn 1 of"));
    }

    @Test
    void cancelCommandDoesNotInterruptAnActiveTurn() {
        List<GameResult> savedResults = new ArrayList<>();
        ConsoleInput input = new ConsoleInput(new Scanner("1\nAlice\nb\nA\n2\n3\nN\n"),
                () -> {}, false);

        new PlayGame(input, new FixedDeck(), new ResultStore(tempDir.resolve("results.csv")), savedResults);

        assertEquals(1, savedResults.size());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Enter a rank name"));
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Game setup cancelled."));
    }

    @Test
    void asksForAnotherNameWhenHumanNamesMatchIgnoringCase() {
        ConsoleInput input = new ConsoleInput(new Scanner(
                "2\nAlice\nALICE\nBob\nA\n2\n3\n\nA\n2\n3\nN\n"), () -> {}, false);
        List<GameResult> results = new ArrayList<>();

        new PlayGame(input, new FixedDeck(), new ResultStore(tempDir.resolve("results.csv")), results);

        assertEquals(List.of("Alice", "Bob"), results.stream().map(GameResult::getPlayerName).toList());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Each human player must use a different name."));
    }

    @Test
    void interruptedGameDoesNotSaveAnyTurnsOrAwardAchievements() throws Exception {
        Path path = tempDir.resolve("results.csv");
        ConsoleInput input = new ConsoleInput(new Scanner("1\n2\nAlice\nBob\nA\n2\n3\n\n"), () -> {}, false);

        new Application(input, new Deck(), new ResultStore(path)).run();

        ResultStore store = new ResultStore(path);
        List<GameResult> loaded = store.load();
        assertTrue(loaded.isEmpty());
        assertFalse(java.nio.file.Files.exists(path));
        assertEquals(0, Achievements.forPlayer("Alice", loaded).gamesPlayed());
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Achievement unlocked"));
    }

    @Test
    void completionSaveFailureDoesNotAnnounceOrCreditBadges() throws Exception {
        Path path = tempDir.resolve("results.csv");
        java.nio.file.Files.createDirectory(path);
        ConsoleInput input = new ConsoleInput(new Scanner("1\nAlice\nA\n2\n3\nN\n"), () -> {}, false);
        List<GameResult> results = new ArrayList<>();

        new PlayGame(input, new Deck(), new ResultStore(path), results);

        assertTrue(results.isEmpty());
        assertTrue(error.toString(StandardCharsets.UTF_8).contains("Could not save game"));
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Achievement unlocked"));
        assertEquals(0, Achievements.forPlayer("Alice", results).gamesPlayed());
    }

    @Test
    void announcesEachBadgeOnlyWhenFirstEarned() {
        ResultStore store = new ResultStore(tempDir.resolve("results.csv"));
        List<GameResult> results = new ArrayList<>();
        new PlayGame(new RecordingConsoleInput(List.of("Alice"), List.of(3)), new FixedDeck(),
                store, results);
        String firstGame = output.toString(StandardCharsets.UTF_8);
        assertTrue(firstGame.contains("Achievement unlocked for Alice: Perfect prediction"));
        assertTrue(firstGame.contains("Achievement unlocked for Alice: 1 game played"));

        output.reset();
        new PlayGame(new RecordingConsoleInput(List.of("alice"), List.of(3)), new FixedDeck(),
                store, results);
        assertFalse(output.toString(StandardCharsets.UTF_8).contains("Achievement unlocked"));
        assertEquals(2, Achievements.forPlayer("Alice", results).gamesPlayed());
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
            super(new Scanner(""), () -> {});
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

        @Override
        void waitForContinue() {
        }
    }
}

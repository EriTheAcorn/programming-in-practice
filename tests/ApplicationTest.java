import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationTest {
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
    void handlesInvalidMenuChoiceAndLeaderboardThenExits() throws Exception {
        QueueConsoleInput consoleInput = new QueueConsoleInput("invalid", "2", "b");

        new Application(consoleInput, new Deck(), new ResultStore(tempDir.resolve("results.csv"))).run();

        assertEquals(1, consoleInput.leaderboardCalls);
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Please select 1, 2, 3, 4 or B."));
    }

    @Test
    void clearsBetweenMenusWithoutErasingInvalidChoiceFeedback() {
        ConsoleInput input = new ConsoleInput(new java.util.Scanner("bad\n2\n2\nb\nb\nb\n"), () -> {}, true);

        new Application(input, new Deck(), new ResultStore(tempDir.resolve("results.csv"))).run();

        String text = output.toString(StandardCharsets.UTF_8);
        String clear = "\033[2J\033[H";
        assertTrue(text.startsWith(clear));
        int feedback = text.indexOf("Please select 1, 2, 3, 4 or B.");
        int nextMenu = text.indexOf("1. Play a game", feedback);
        assertTrue(feedback >= 0 && nextMenu > feedback);
        assertFalse(text.substring(feedback, nextMenu).contains(clear));
        assertTrue(text.contains("No saved results.\nEnter B to go back:\n" + clear));
    }

    @Test
    void playsAGameAndReturnsToTheMenu() throws Exception {
        Path resultsPath = tempDir.resolve("results.csv");
        ConsoleInput consoleInput = new ConsoleInput(new java.util.Scanner(
                "1\n1\nAlice\nACE\n2\n2\nN\nB\n"), () -> {});

        new Application(consoleInput, new Deck(), new ResultStore(resultsPath)).run();

        List<GameResult> results = new ResultStore(resultsPath).load();
        assertEquals(1, results.size());
        assertEquals("Alice", results.get(0).getPlayerName());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("1. Play a game"));
    }

    @Test
    void showsAchievementsAfterRestartWithoutCountingReplay() throws Exception {
        Path resultsPath = tempDir.resolve("results.csv");
        ConsoleInput first = new ConsoleInput(new java.util.Scanner(
                "1\n1\nAlice\nACE\n2\n2\nY\nB\n"), () -> {}, false);
        new Application(first, new Deck(), new ResultStore(resultsPath)).run();

        output.reset();
        ConsoleInput second = new ConsoleInput(new java.util.Scanner("4\nALICE\nb\nb\n"), () -> {}, false);
        new Application(second, new Deck(), new ResultStore(resultsPath)).run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Achievements for ALICE:"));
        assertTrue(text.contains("1 game played"));
        assertTrue(text.contains("Games played: 1"));
    }

    @Test
    void showsRulesAndReturnsToTheMenu() {
        ConsoleInput input = new ConsoleInput(new java.util.Scanner("3\nb\nb\n"), () -> {}, false);

        new Application(input, new Deck(), new ResultStore(tempDir.resolve("results.csv"))).run();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("How to play"));
        assertTrue(text.contains("Computer as a name"));
        assertTrue(text.contains("Lower is better."));
        assertTrue(text.contains("divided\n   by the number of matches"));
    }

    @Test
    void reportsLoadErrorsAndStops() throws Exception {
        Path resultsPath = tempDir.resolve("invalid.csv");
        Files.writeString(resultsPath, "invalid record\n");

        new Application(new QueueConsoleInput("B"), new Deck(), new ResultStore(resultsPath)).run();

        assertTrue(error.toString(StandardCharsets.UTF_8).contains("Could not load saved results:"));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void reportsEndOfInputWithoutPropagatingTheException() throws Exception {
        new Application(new QueueConsoleInput("invalid"), new Deck(),
                new ResultStore(tempDir.resolve("results.csv"))).run();

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Input ended. Exiting game."));
    }

    private static class QueueConsoleInput extends ConsoleInput {
        private final List<String> choices;
        private int nextChoice;
        private int leaderboardCalls;

        private QueueConsoleInput(String... choices) {
            this.choices = new ArrayList<>(List.of(choices));
        }

        @Override
        public String readLine() {
            if (nextChoice == choices.size()) {
                throw new InputEndedException();
            }
            return choices.get(nextChoice++);
        }

        @Override
        public void showLeaderboard(List<GameResult> results) {
            leaderboardCalls++;
        }
    }
}

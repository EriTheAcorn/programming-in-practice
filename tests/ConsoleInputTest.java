import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleInputTest {
    private final PrintStream originalOutput = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    @BeforeEach
    void captureOutput() {
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void restoreOutput() {
        System.setOut(originalOutput);
    }

    @Test
    void trimsInputAndReportsEndOfInput() {
        ConsoleInput input = input("  hello  \n");

        assertEquals("hello", input.readLine());
        assertThrows(ConsoleInput.InputEndedException.class, input::readLine);
    }

    @Test
    void retriesPlayerCountAndEmptyPlayerNames() {
        ConsoleInput input = input("not a number\n0\n4\n\n  Erin  \n");

        input.setNumberOfPlayers();
        input.setPlayerName(1);

        assertEquals(4, input.getNumberOfPlayers());
        assertEquals("Erin", input.getPlayerName());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Enter a nonempty player name."));
    }

    @Test
    void acceptsRankAliasesAndRetriesInvalidRanks() {
        ConsoleInput input = input("invalid\nq\n10\n");

        input.setRankToSearchFor("Sam");
        assertEquals(Rank.QUEEN, input.getRankToSearchFor());

        input.setRankToSearchFor("Sam");
        assertEquals(Rank.TEN, input.getRankToSearchFor());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Enter a rank name"));
    }

    @Test
    void validatesMatchCountAndGuessRanges() {
        ConsoleInput input = input("1\n3\n2\n10\n");

        input.setNumberOfMatchesToSearchFor();
        input.setNumberOfCardsGuess();

        assertEquals(3, input.getNumberOfMatchesToSearchFor());
        assertEquals(10, input.getNumberOfCardsNeededGuess());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Enter a whole number from 2 to 4."));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Enter a whole number from 3 to 52."));
    }

    @Test
    void retriesInvalidReplayChoiceAndAcceptsNo() {
        ConsoleInput input = input("maybe\nn\n");

        input.offerReplay(List.of());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Please enter Y or N."));
    }

    @Test
    void displaysLeaderboardAndReplaysSelectedEntry() {
        List<Card> cards = List.of(new Card(Suit.DIAMONDS, Rank.ACE),
                new Card(Suit.CLUBS, Rank.ACE));
        GameResult result = new GameResult(0.0, "Morgan", cards, Rank.ACE, 2, 2);
        ConsoleInput input = input("2\n1\n");

        input.showLeaderboard(List.of(result));

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("2-match leaderboard:"));
        assertTrue(text.contains("Morgan - 0.0 (2 matches)"));
        assertTrue(text.contains("Replay for Morgan:"));
    }

    @Test
    void reportsResultDetails() {
        GameResult result = new GameResult(0.5, "Morgan",
                List.of(new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE)),
                Rank.ACE, 2, 3);

        input("").resultMessage(result);

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "It took 2 cards to find 2 matches of rank ACE. You guessed it would take 3. Your score is 0.5"));
    }

    private static ConsoleInput input(String text) {
        return new ConsoleInput(new Scanner(text));
    }
}

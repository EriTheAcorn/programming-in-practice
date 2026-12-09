import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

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
        ConsoleInput input = input("invalid\nq\n10\n1\n");

        input.setRankToSearchFor("Sam");
        assertEquals(Rank.QUEEN, input.getRankToSearchFor());

        input.setRankToSearchFor("Sam");
        assertEquals(Rank.TEN, input.getRankToSearchFor());

        input.setRankToSearchFor("Sam");
        assertEquals(Rank.ACE, input.getRankToSearchFor());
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

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Please enter Y, N or B."));
    }

    @Test
    void displaysLeaderboardAndReplaysSelectedEntry() {
        List<Card> cards = List.of(new Card(Suit.DIAMONDS, Rank.ACE),
                new Card(Suit.CLUBS, Rank.ACE));
        GameResult result = new GameResult(0.0, "Morgan", cards, Rank.ACE, 2, 2, UUID.randomUUID());
        ConsoleInput input = input("2\n1\n\n");

        input.showLeaderboard(List.of(result));

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("2-match leaderboard:"));
        assertTrue(text.contains("Player  Score (lower is better)"));
        assertTrue(text.contains("1.   Morgan  0.0"));
        assertTrue(text.contains("Replay for Morgan:"));
    }

    @Test
    void replayUsesTheSamePacedCardDisplay() {
        GameResult result = new GameResult(0.0, "Morgan",
                List.of(new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE)),
                Rank.ACE, 2, 2, UUID.randomUUID());
        AtomicInteger pauses = new AtomicInteger();
        ConsoleInput input = new ConsoleInput(new Scanner("\n"), pauses::incrementAndGet, true);

        input.replay(result);

        assertEquals(1, pauses.get());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Dealt card 2:"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("| CLUBS      |"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("\033[1;32mDealt card 1:"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("*** MATCH FOUND (2/2) ***\n\033[0m"));
        assertEquals(1, output.toString(StandardCharsets.UTF_8).split("\033\\[2J\033\\[H", -1).length - 1);
        assertTrue(output.toString(StandardCharsets.UTF_8).endsWith("Press Enter to continue.\n"));
    }

    @Test
    void displaysRankSymbolsAndMatchProgressWithoutAnsiWhenDisabled() {
        List<Card> cards = List.of(new Card(Suit.HEARTS, Rank.TEN),
                new Card(Suit.CLUBS, Rank.TWO),
                new Card(Suit.SPADES, Rank.TEN));
        AtomicInteger pauses = new AtomicInteger();
        ConsoleInput input = new ConsoleInput(new Scanner(""), pauses::incrementAndGet, false);

        assertEquals(3, input.dealCards(cards, Rank.TEN, 2));

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("| 10         |\n| HEARTS     |\n|         10 |"));
        assertTrue(text.contains("| 2          |\n| CLUBS      |"));
        assertTrue(text.contains("*** MATCH FOUND (1/2) ***"));
        assertTrue(text.contains("*** MATCH FOUND (2/2) ***"));
        assertFalse(text.contains("\033["));
        assertEquals(2, pauses.get());
    }

    @Test
    void leavesRedirectedOutputFreeOfClearSequences() {
        ConsoleInput input = new ConsoleInput(new Scanner(""), () -> {}, false);

        input.clearScreen();

        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void returnsFromAnEmptyLeaderboardToSelection() {
        ConsoleInput input = new ConsoleInput(new Scanner("2\nb\nB\n"), () -> {}, true);

        input.showLeaderboard(List.of());

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("No saved results.\nEnter B to go back:\n"));
        assertEquals(3, text.split("\033\\[2J\033\\[H", -1).length - 1);
    }

    @Test
    void reportsResultDetails() {
        GameResult result = new GameResult(0.5, "Morgan",
                List.of(new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE)),
                Rank.ACE, 2, 3, UUID.randomUUID());

        input("").resultMessage(result);

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Round result for Morgan:\n  Rank: ACE\n  Matches: 2\n  Guess: 3\n"
                + "  Cards dealt: 2\n  Score: 0.5 (lower is better)"));
    }

    @Test
    void retriesLeaderboardAndReplaySelectionsWithoutLeavingTheScreen() {
        GameResult result = new GameResult(0.0, "Morgan",
                List.of(new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE)),
                Rank.ACE, 2, 2, UUID.randomUUID());
        ConsoleInput input = input("bad\n5\n2\nbad\n3\n1\n\n");

        input.showLeaderboard(List.of(result));

        String text = output.toString(StandardCharsets.UTF_8);
        assertEquals(2, text.split("Please select 2, 3, 4 or B\\.", -1).length - 1);
        assertEquals(2, text.split("Please select a displayed entry or B\\.", -1).length - 1);
        assertTrue(text.contains("Replay for Morgan:"));
    }

    @Test
    void backFromLeaderboardResultsReturnsToSelection() {
        GameResult result = new GameResult(0.0, "Morgan",
                List.of(new Card(Suit.DIAMONDS, Rank.ACE), new Card(Suit.CLUBS, Rank.ACE)),
                Rank.ACE, 2, 2, UUID.randomUUID());
        ConsoleInput input = input("2\nb\n3\nb\nb\n");

        input.showLeaderboard(List.of(result));

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("2-match leaderboard:"));
        assertTrue(text.contains("3-match leaderboard:\nNo saved results."));
        assertEquals(3, text.split("Choose a leaderboard:", -1).length - 1);
    }

    @Test
    void backSkipsTheReplayOffer() {
        input("b\n").offerReplay(List.of());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("B = back to menu"));
    }

    @Test
    void offersRangesAndExamplesBeforeInput() {
        ConsoleInput input = input("2\nSam\nq\n3\n10\n");

        input.setNumberOfPlayers();
        input.setPlayerName(1);
        input.setRankToSearchFor("Sam");
        input.setNumberOfMatchesToSearchFor();
        input.setNumberOfCardsGuess();

        String text = output.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("players (1-4)"));
        assertTrue(text.contains("or Computer"));
        assertTrue(text.contains("A, 2-10, J, Q, K"));
        assertTrue(text.contains("matches are required (2-4)"));
        assertTrue(text.contains("(enter 3-52)"));
    }

    private static ConsoleInput input(String text) {
        return new ConsoleInput(new Scanner(text), () -> {});
    }
}

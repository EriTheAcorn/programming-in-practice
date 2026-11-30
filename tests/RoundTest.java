import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RoundTest {
    private static final Rank TARGET_RANK = Rank.ACE;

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
    void searchDeckReturnsCardsDealtThroughRequestedMatchAndDisplaysCards() {
        List<Card> cards = cards(Rank.ACE, Rank.TWO, Rank.ACE, Rank.KING, Rank.ACE);

        int cardsDealt = Round.searchDeck(cards, TARGET_RANK, 3);

        assertEquals(5, cardsDealt);
        assertEquals("Dealt: DIAMONDS: ACE\n"
                + "Match found\n"
                + "Dealt: DIAMONDS: TWO\n"
                + "Dealt: DIAMONDS: ACE\n"
                + "Match found\n"
                + "Dealt: DIAMONDS: KING\n"
                + "Dealt: DIAMONDS: ACE\n"
                + "Match found\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void countCardsReturnsCardsDealtWithoutDisplayingCards() {
        List<Card> cards = cards(Rank.TWO, Rank.ACE, Rank.KING, Rank.ACE);

        int cardsDealt = Round.countCards(cards, TARGET_RANK, 2);

        assertEquals(4, cardsDealt);
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void searchDeckAcceptsMinimumAndMaximumMatchCounts() {
        List<Card> cards = cards(Rank.ACE, Rank.TWO, Rank.ACE, Rank.THREE, Rank.ACE, Rank.FOUR, Rank.ACE);

        assertEquals(3, Round.searchDeck(cards, TARGET_RANK, 2));
        assertEquals(7, Round.searchDeck(cards, TARGET_RANK, 4));
    }

    @Test
    void countCardsAcceptsMinimumAndMaximumMatchCounts() {
        List<Card> cards = cards(Rank.ACE, Rank.TWO, Rank.ACE, Rank.THREE, Rank.ACE, Rank.FOUR, Rank.ACE);

        assertEquals(3, Round.countCards(cards, TARGET_RANK, 2));
        assertEquals(5, Round.countCards(cards, TARGET_RANK, 3));
        assertEquals(7, Round.countCards(cards, TARGET_RANK, 4));
    }

    @Test
    void searchDeckRejectsMatchCountsOutsideSupportedRange() {
        List<Card> cards = cards(Rank.ACE);

        for (int matchCount : List.of(0, 1, 5, 6)) {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> Round.searchDeck(cards, TARGET_RANK, matchCount));
            assertEquals("The number of matches must be 2, 3 or 4.", exception.getMessage());
        }
    }

    @Test
    void countCardsRejectsMatchCountsOutsideSupportedRange() {
        List<Card> cards = cards(Rank.ACE);

        for (int matchCount : List.of(0, 1, 5, 6)) {
            IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                    () -> Round.countCards(cards, TARGET_RANK, matchCount));
            assertEquals("The number of matches must be 2, 3 or 4.", exception.getMessage());
        }
    }

    @Test
    void searchDeckRejectsDeckWithoutEnoughMatchingCards() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Round.searchDeck(cards(Rank.ACE, Rank.TWO, Rank.ACE), TARGET_RANK, 3));

        assertEquals("Not enough cards match the target rank.", exception.getMessage());
    }

    @Test
    void countCardsRejectsDeckWithoutEnoughMatchingCards() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> Round.countCards(cards(Rank.ACE, Rank.TWO, Rank.ACE), TARGET_RANK, 3));

        assertEquals("Not enough cards match the target rank.", exception.getMessage());
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void playGameUsesHumanChoicesAndReportsTheResult() {
        List<Card> cards = cards(Rank.ACE, Rank.TWO, Rank.ACE, Rank.THREE);
        FixedDeck deck = new FixedDeck(cards);
        RecordingConsoleInput consoleInput = new RecordingConsoleInput(TARGET_RANK, 2, 4);

        GameResult result = Round.playGame(consoleInput, deck, "Alice");

        assertTrue(deck.wasShuffled());
        assertEquals(List.of("rank", "matches", "guess", "result"), consoleInput.actions);
        assertEquals("Alice", result.getPlayerName());
        assertEquals(TARGET_RANK, result.getRankToSearchFor());
        assertEquals(2, result.getNumberOfMatchesToSearchFor());
        assertEquals(4, result.getNumberOfCardsNeededGuess());
        assertEquals(cards, result.getCards());
        assertEquals(3, result.getNumberOfCardsDealt());
        assertEquals(0.5, result.getScore());
        assertEquals(result, consoleInput.reportedResult);
    }

    @Test
    void playGameUsesRandomChoicesForComputerNameRegardlessOfCase() {
        List<Card> cards = fullDeck();
        FixedDeck deck = new FixedDeck(cards);
        RecordingConsoleInput consoleInput = new RecordingConsoleInput(TARGET_RANK, 2, 2);

        GameResult result = Round.playGame(consoleInput, deck, "cOmPuTeR");

        assertTrue(deck.wasShuffled());
        assertEquals(List.of("result"), consoleInput.actions);
        assertEquals("cOmPuTeR", result.getPlayerName());
        assertTrue(result.getNumberOfMatchesToSearchFor() >= 2);
        assertTrue(result.getNumberOfMatchesToSearchFor() <= 4);
        assertNotNull(result.getRankToSearchFor());
        assertTrue(result.getNumberOfCardsDealt() >= result.getNumberOfMatchesToSearchFor());

        int expectedCards = (int) Math.round(result.getNumberOfMatchesToSearchFor() * 53.0 / 5);
        int minimumGuess = Math.max(result.getNumberOfMatchesToSearchFor(), expectedCards - 10);
        int maximumGuess = Math.min(48 + result.getNumberOfMatchesToSearchFor(), expectedCards + 10);
        assertTrue(result.getNumberOfCardsNeededGuess() >= minimumGuess);
        assertTrue(result.getNumberOfCardsNeededGuess() <= maximumGuess);
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("cOmPuTeR chose rank "));
        assertEquals(result, consoleInput.reportedResult);
    }

    private static List<Card> cards(Rank... ranks) {
        List<Card> cards = new ArrayList<>();
        for (Rank rank : ranks) {
            cards.add(new Card(Suit.DIAMONDS, rank));
        }
        return cards;
    }

    private static List<Card> fullDeck() {
        List<Card> cards = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        return cards;
    }

    private static class FixedDeck extends Deck {
        private final List<Card> cards;
        private boolean shuffled;

        private FixedDeck(List<Card> cards) {
            this.cards = List.copyOf(cards);
        }

        @Override
        public Deck shuffle() {
            shuffled = true;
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

        private boolean wasShuffled() {
            return shuffled;
        }
    }

    private static class RecordingConsoleInput extends ConsoleInput {
        private final Rank rank;
        private final int matchCount;
        private final int guess;
        private final List<String> actions = new ArrayList<>();
        private GameResult reportedResult;

        private RecordingConsoleInput(Rank rank, int matchCount, int guess) {
            this.rank = rank;
            this.matchCount = matchCount;
            this.guess = guess;
        }

        @Override
        public void setRankToSearchFor(String playerName) {
            actions.add("rank");
        }

        @Override
        public void setNumberOfMatchesToSearchFor() {
            actions.add("matches");
        }

        @Override
        public void setNumberOfCardsGuess() {
            actions.add("guess");
        }

        @Override
        public Rank getRankToSearchFor() {
            return rank;
        }

        @Override
        public int getNumberOfMatchesToSearchFor() {
            return matchCount;
        }

        @Override
        public int getNumberOfCardsNeededGuess() {
            return guess;
        }

        @Override
        public void resultMessage(GameResult result) {
            actions.add("result");
            reportedResult = result;
        }
    }
}

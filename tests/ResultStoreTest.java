import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResultStoreTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsAnEmptyOrMissingResultsFile() throws Exception {
        Path missingPath = tempDir.resolve("missing.csv");
        ResultStore missingStore = new ResultStore(missingPath);

        assertTrue(missingStore.load().isEmpty());

        Files.createFile(missingPath);
        assertTrue(missingStore.load().isEmpty());
    }

    @Test
    void appendsAndLoadsQuotedPlayerNamesAndRoundDetails() throws Exception {
        ResultStore store = new ResultStore(tempDir.resolve("results.csv"));
        GameResult result = result("Morgan, \"Ace\"", 2, 18);

        store.append(result);

        List<GameResult> loaded = store.load();
        assertEquals(1, loaded.size());
        assertEquals(result.getPlayerName(), loaded.get(0).getPlayerName());
        assertEquals(result.getScore(), loaded.get(0).getScore());
        assertEquals(result.getRankToSearchFor(), loaded.get(0).getRankToSearchFor());
        assertEquals(result.getNumberOfMatchesToSearchFor(), loaded.get(0).getNumberOfMatchesToSearchFor());
        assertEquals(result.getNumberOfCardsNeededGuess(), loaded.get(0).getNumberOfCardsNeededGuess());
        assertEquals(result.getCards().stream().map(Card::toString).collect(Collectors.toList()),
                loaded.get(0).getCards().stream().map(Card::toString).collect(Collectors.toList()));
    }

    @Test
    void loadsTheOriginalSevenFieldRecordFormatAndCarriageReturns() throws Exception {
        Path path = tempDir.resolve("legacy.csv");
        List<Card> cards = fullDeck();
        Files.writeString(path, "\"Legacy Player\",0.0,ACE,2,14,14," + serializeCards(cards) + "\r\n");

        List<GameResult> loaded = new ResultStore(path).load();

        assertEquals(1, loaded.size());
        assertEquals("Legacy Player", loaded.get(0).getPlayerName());
        assertEquals(14, loaded.get(0).getNumberOfCardsDealt());
    }

    @Test
    void rejectsIncompleteFinalRecords() throws Exception {
        Path path = tempDir.resolve("incomplete.csv");
        new ResultStore(path).append(result("Morgan", 2, 18));
        String content = Files.readString(path);
        Files.writeString(path, content.substring(0, content.length() - 1));

        IOException exception = assertThrows(IOException.class, () -> new ResultStore(path).load());

        assertTrue(exception.getMessage().contains("Incomplete result record"));
    }

    @Test
    void rejectsInvalidCsvAndInconsistentRounds() throws Exception {
        List<Card> cards = fullDeck();
        String cardData = serializeCards(cards);
        List<String> invalidRecords = List.of(
                "\"Morgan,2.0,ACE,2,18," + cardData + "\n",
                "\"Morgan\",2.0,ACE,2,18,13," + cardData + "\n",
                "\"Morgan\",9.0,ACE,2,18," + cardData + "\n",
                "\"Morgan\",2.0,ACE,1,18," + cardData + "\n",
                "\"Morgan\",NaN,ACE,2,18," + cardData + "\n",
                "\"Morgan\",2.0,NOT_A_RANK,2,18," + cardData + "\n");

        for (int i = 0; i < invalidRecords.size(); i++) {
            Path path = tempDir.resolve("invalid-" + i + ".csv");
            Files.writeString(path, invalidRecords.get(i));

            assertThrows(IOException.class, () -> new ResultStore(path).load());
        }
    }

    @Test
    void rejectsDuplicateCards() throws Exception {
        List<Card> cards = fullDeck();
        cards.set(1, cards.get(0));
        Path path = tempDir.resolve("duplicate.csv");
        Files.writeString(path, "\"Morgan\",2.0,ACE,2,18," + serializeCards(cards) + "\n");

        IOException exception = assertThrows(IOException.class, () -> new ResultStore(path).load());

        assertTrue(exception.getMessage().contains("invalid or duplicate card"));
    }

    @Test
    void rejectsPlayerNamesContainingLineBreaksWhenAppending() {
        ResultStore store = new ResultStore(tempDir.resolve("results.csv"));

        assertThrows(IOException.class, () -> store.append(result("Morgan\nSmith", 2, 18)));
        assertThrows(IOException.class, () -> store.append(result("Morgan\rSmith", 2, 18)));
    }

    private static GameResult result(String playerName, int matchCount, int guess) {
        List<Card> cards = fullDeck();
        int dealt = Round.countCards(cards, Rank.ACE, matchCount);
        double score = ScoreCalculator.calculateScore(dealt, guess, matchCount);
        return new GameResult(score, playerName, cards, Rank.ACE, matchCount, guess);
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

    private static String serializeCards(List<Card> cards) {
        return cards.stream()
                .map(card -> card.getSuit() + ":" + card.getRank())
                .collect(Collectors.joining("|"));
    }
}

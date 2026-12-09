import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ResultStoreTest {
    @TempDir
    Path tempDir;

    @Test
    void loadsMissingOrEmptyFile() throws Exception {
        Path path = tempDir.resolve("results.csv");
        ResultStore store = new ResultStore(path);
        assertTrue(store.load().isEmpty());
        Files.createFile(path);
        assertTrue(store.load().isEmpty());
    }

    @Test
    void savesAndLoadsCompletedGamesInOneCsv() throws Exception {
        Path path = tempDir.resolve("results.csv");
        ResultStore store = new ResultStore(path);
        UUID gameId = UUID.randomUUID();
        GameResult alice = result("Morgan, \"Ace\"", gameId);
        GameResult bob = result("Bob", gameId);
        store.appendGame(List.of(result("Alice", UUID.randomUUID())));
        byte[] existing = Files.readAllBytes(path);
        try (InputStream previousSnapshot = Files.newInputStream(path)) {
            store.appendGame(List.of(alice, bob));
            assertArrayEquals(existing, previousSnapshot.readAllBytes());
        }

        List<GameResult> loaded = new ResultStore(path).load();
        assertEquals(3, loaded.size());
        assertEquals("Alice", loaded.get(0).getPlayerName());
        assertEquals(alice.getPlayerName(), loaded.get(1).getPlayerName());
        assertEquals(alice.getScore(), loaded.get(1).getScore());
        assertEquals(alice.getNumberOfCardsDealt(), loaded.get(1).getNumberOfCardsDealt());
        assertEquals(gameId, loaded.get(1).getGameId());
        assertEquals(gameId, loaded.get(2).getGameId());
        assertEquals(1, Achievements.forPlayer("Bob", loaded).gamesPlayed());
    }

    @Test
    void rejectsInvalidInputWithoutChangingSavedResults() throws IOException {
        Path path = tempDir.resolve("results.csv");
        ResultStore store = new ResultStore(path);
        store.appendGame(List.of(result("Existing", UUID.randomUUID())));
        byte[] existing = Files.readAllBytes(path);
        UUID id = UUID.randomUUID();
        assertThrows(IOException.class, () -> store.appendGame(List.of(
                result("Alice", id), result("Alice\nSmith", id))));
        assertThrows(IOException.class, () -> store.appendGame(List.of(
                result("Alice", id), result("Bob", UUID.randomUUID()))));
        assertArrayEquals(existing, Files.readAllBytes(path));
    }

    @Test
    void rejectsIncompleteOrInvalidSavedResults() throws Exception {
        Path path = tempDir.resolve("results.csv");
        ResultStore store = new ResultStore(path);
        store.appendGame(List.of(result("Alice", UUID.randomUUID())));
        String content = Files.readString(path);
        Files.writeString(path, content.substring(0, content.length() - 1));
        assertThrows(IOException.class, store::load);
        Files.writeString(path, "invalid,record\n");
        assertThrows(IOException.class, store::load);
        Files.writeString(path, content.replace("0.0,ACE", "9.0,ACE"));
        assertThrows(IOException.class, store::load);
    }

    private static GameResult result(String name, UUID gameId) {
        List<Card> cards = new ArrayList<>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
        int dealt = Round.countCards(cards, Rank.ACE, 2);
        return new GameResult(0.0, name, cards, Rank.ACE, 2, dealt, gameId);
    }
}

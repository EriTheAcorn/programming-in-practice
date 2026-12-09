import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class ResultStore {
    private final Path path;

    public ResultStore(Path path) {
        this.path = path;
    }

    public List<GameResult> load() throws IOException {
        if (Files.notExists(path)) {
            return new ArrayList<>();
        }

        String content = Files.readString(path, StandardCharsets.UTF_8);
        if (!content.isEmpty() && !content.endsWith("\n")) {
            throw new IOException("Incomplete result record in " + path);
        }

        String[] lines = content.split("\n", -1);
        List<GameResult> results = new ArrayList<>();

        // The final newline leaves an empty entry after the last record.
        for (int lineNumber = 0; lineNumber < lines.length - 1; lineNumber++) {
            String line = lines[lineNumber];
            if (line.endsWith("\r")) {
                line = line.substring(0, line.length() - 1);
            }

            try {
                results.add(parseResult(line));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid result in " + path + " at line " + (lineNumber + 1)
                        + ": " + exception.getMessage(), exception);
            }
        }

        return results;
    }

    public void appendGame(List<GameResult> results) throws IOException {
        if (results.isEmpty()) {
            throw new IOException("Invalid completed game.");
        }

        UUID gameId = results.get(0).getGameId();
        StringBuilder lines = new StringBuilder();

        for (GameResult result : results) {
            String name = result.getPlayerName();
            if (!gameId.equals(result.getGameId()) || name.contains("\n") || name.contains("\r")) {
                throw new IOException("Invalid player or game ID in completed game.");
            }

            StringBuilder cards = new StringBuilder();
            for (Card card : result.getCards()) {
                if (!cards.isEmpty()) {
                    cards.append('|');
                }
                cards.append(card.getSuit()).append(':').append(card.getRank());
            }

            String escapedName = name.replace("\"", "\"\"");
            lines.append('"').append(escapedName).append("\",")
                    .append(result.getScore()).append(',')
                    .append(result.getRankToSearchFor()).append(',')
                    .append(result.getNumberOfMatchesToSearchFor()).append(',')
                    .append(result.getNumberOfCardsNeededGuess()).append(',')
                    .append(cards).append(',')
                    .append(gameId).append('\n');
        }

        Path target = path.toAbsolutePath();
        String existing = Files.notExists(target) ? "" : Files.readString(target, StandardCharsets.UTF_8);

        // Write the whole game to a temporary file before replacing the saved results in one move.
        Path staged = Files.createTempFile(target.getParent(), "game-results-", ".tmp");
        try {
            Files.writeString(staged, existing + lines, StandardCharsets.UTF_8);
            Files.move(staged, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException failure) {
            try {
                Files.deleteIfExists(staged);
            } catch (IOException cleanupFailure) {
                failure.addSuppressed(cleanupFailure);
            }
            throw failure;
        }
    }

    private static GameResult parseResult(String line) {
        List<String> fields = parseCsvLine(line);
        if (fields.size() != 7) {
            throw new IllegalArgumentException("expected seven fields in the current format");
        }

        double score = Double.parseDouble(fields.get(1));
        Rank rank = Rank.valueOf(fields.get(2));
        int matches = Integer.parseInt(fields.get(3));
        int guess = Integer.parseInt(fields.get(4));
        UUID gameId = UUID.fromString(fields.get(6));
        if (!Double.isFinite(score)) {
            throw new IllegalArgumentException("invalid score");
        }

        List<Card> cards = parseCards(fields.get(5));

        // Recount the saved deck in order to check that it gives the recorded score to stop cheating
        int dealt = Round.countCards(cards, rank, matches);
        if (Double.compare(score, ScoreCalculator.calculateScore(dealt, guess, matches)) != 0) {
            throw new IllegalArgumentException("result does not match the recorded round");
        }

        return new GameResult(score, fields.get(0), cards, rank, matches, guess, gameId);
    }

    private static List<Card> parseCards(String savedCards) {
        List<Card> cards = new ArrayList<>();
        Set<String> cardNames = new HashSet<>();

        for (String cardName : savedCards.split("\\|", -1)) {
            String[] parts = cardName.split(":", -1);
            if (parts.length != 2 || !cardNames.add(cardName)) {
                throw new IllegalArgumentException("invalid or duplicate card");
            }
            cards.add(new Card(Suit.valueOf(parts[0]), Rank.valueOf(parts[1])));
        }

        if (cards.size() != Rank.values().length * Suit.values().length) {
            throw new IllegalArgumentException("invalid deck");
        }

        return cards;
    }

    private static List<String> parseCsvLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;
        boolean quoteClosed = false;

        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (insideQuotes) {
                if (character != '"') {
                    field.append(character);
                } else if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Two quotes in a row represent one quote in the field, not the end of it.
                    field.append('"');
                    i++;
                } else {
                    insideQuotes = false;
                    quoteClosed = true;
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                quoteClosed = false;
            } else if (character == '"' && field.isEmpty() && !quoteClosed) {
                insideQuotes = true;
            } else if (character == '"' || quoteClosed) {
                throw new IllegalArgumentException("invalid CSV quoting");
            } else {
                field.append(character);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("unterminated CSV field");
        }

        fields.add(field.toString());
        return fields;
    }
}

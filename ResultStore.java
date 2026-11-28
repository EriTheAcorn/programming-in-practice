import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
        List<GameResult> results = new ArrayList<>();
        String[] lines = content.split("\n", -1);
        for (int i = 0; i < lines.length - 1; i++) {
            String line = lines[i];
            if (line.endsWith("\r")) {
                line = line.substring(0, line.length() - 1);
            }
            try {
                results.add(parseResult(line));
            } catch (IllegalArgumentException exception) {
                throw new IOException("Invalid result in " + path + " at line " + (i + 1)
                        + ": " + exception.getMessage(), exception);
            }
        }
        return results;
    }

    public void append(GameResult result) throws IOException {
        String name = result.getPlayerName();
        if (name.indexOf('\n') >= 0 || name.indexOf('\r') >= 0) {
            throw new IOException("Player names cannot contain line breaks.");
        }
        StringBuilder cards = new StringBuilder();
        for (Card card : result.getCards()) {
            if (cards.length() > 0) {
                cards.append('|');
            }
            cards.append(card.getSuit()).append(':').append(card.getRank());
        }
        String line = csv(name) + "," + result.getScore() + "," + result.getRankToSearchFor()
                + "," + result.getNumberOfMatchesToSearchFor() + "," + result.getNumberOfCardsNeededGuess()
                + "," + cards + "\n";
        Files.writeString(path, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static GameResult parseResult(String line) {
        List<String> fields = parseCsv(line);
        if (fields.size() != 6 && fields.size() != 7) {
            throw new IllegalArgumentException("expected six fields (or seven in the original format)");
        }
        double score = Double.parseDouble(fields.get(1));
        Rank rank = Rank.valueOf(fields.get(2));
        int matches = Integer.parseInt(fields.get(3));
        int guess = Integer.parseInt(fields.get(4));
        if (!Double.isFinite(score) || matches < 1 || matches > 4) {
            throw new IllegalArgumentException("invalid score or match count");
        }
        List<Card> cards = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String token : fields.get(fields.size() - 1).split("\\|", -1)) {
            String[] parts = token.split(":", -1);
            if (parts.length != 2 || !seen.add(token)) {
                throw new IllegalArgumentException("invalid or duplicate card");
            }
            cards.add(new Card(Suit.valueOf(parts[0]), Rank.valueOf(parts[1])));
        }
        if (cards.size() != Rank.values().length * Suit.values().length) {
            throw new IllegalArgumentException("invalid deck");
        }
        int dealt = Round.countCards(cards, rank, matches);
        if ((fields.size() == 7 && Integer.parseInt(fields.get(5)) != dealt)
                || Double.compare(score, ScoreCalculator.calculateScore(dealt, guess, matches)) != 0) {
            throw new IllegalArgumentException("result does not match the recorded round");
        }
        return new GameResult(score, fields.get(0), cards, rank, matches, guess);
    }

    private static List<String> parseCsv(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closedQuote = false;
        for (int i = 0; i < line.length(); i++) {
            char character = line.charAt(i);
            if (quoted) {
                if (character == '"') {
                    if (i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        quoted = false;
                        closedQuote = true;
                    }
                } else {
                    field.append(character);
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closedQuote = false;
            } else if (character == '"' && field.length() == 0 && !closedQuote) {
                quoted = true;
            } else if (character == '"' || closedQuote) {
                throw new IllegalArgumentException("invalid CSV quoting");
            } else {
                field.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("unterminated CSV field");
        }
        fields.add(field.toString());
        return fields;
    }
}

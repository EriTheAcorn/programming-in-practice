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
        String[] lines = content.split("\n", -1);
        List<GameResult> results = new ArrayList<>();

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

    public void append(GameResult result) throws IOException {
        String playerName = result.getPlayerName();
        if (playerName.contains("\n") || playerName.contains("\r")) {
            throw new IOException("Player names cannot contain line breaks.");
        }
        StringBuilder cards = new StringBuilder();
        for (Card card : result.getCards()) {
            if (cards.length() > 0) {
                cards.append('|');
            }
            cards.append(card.getSuit()).append(':').append(card.getRank());
        }
        String line = quoteCsvField(playerName) + "," + result.getScore() + "," + result.getRankToSearchFor()
                + "," + result.getNumberOfMatchesToSearchFor() + "," + result.getNumberOfCardsNeededGuess()
                + "," + cards + "\n";
        Files.writeString(path, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private static String quoteCsvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private static GameResult parseResult(String line) {
        List<String> fields = parseCsvLine(line);
        if (fields.size() != 6 && fields.size() != 7) {
            throw new IllegalArgumentException("expected six fields (or seven in the original format)");
        }
        double score = Double.parseDouble(fields.get(1));
        String playerName = fields.get(0);
        Rank rankToSearchFor = Rank.valueOf(fields.get(2));
        int numberOfMatchesToSearchFor = Integer.parseInt(fields.get(3));
        int numberOfCardsNeededGuess = Integer.parseInt(fields.get(4));
        if (!Double.isFinite(score) || numberOfMatchesToSearchFor < 2 || numberOfMatchesToSearchFor > 4) {
            throw new IllegalArgumentException("invalid score or match count");
        }
        List<Card> cards = parseCards(fields.get(fields.size() - 1));
        int numberOfCardsDealt = Round.countCards(cards, rankToSearchFor, numberOfMatchesToSearchFor);
        double calculatedScore = ScoreCalculator.calculateScore(numberOfCardsDealt,
                numberOfCardsNeededGuess, numberOfMatchesToSearchFor);

        if ((fields.size() == 7 && Integer.parseInt(fields.get(5)) != numberOfCardsDealt)
                || Double.compare(score, calculatedScore) != 0) {
            throw new IllegalArgumentException("result does not match the recorded round");
        }
        return new GameResult(score, playerName, cards, rankToSearchFor, numberOfMatchesToSearchFor,
                numberOfCardsNeededGuess);
    }

    private static List<Card> parseCards(String savedCards) {
        List<Card> cards = new ArrayList<>();
        Set<String> cardNames = new HashSet<>();

        for (String cardName : savedCards.split("\\|", -1)) {
            String[] cardParts = cardName.split(":", -1);
            if (cardParts.length != 2 || !cardNames.add(cardName)) {
                throw new IllegalArgumentException("invalid or duplicate card");
            }
            cards.add(new Card(Suit.valueOf(cardParts[0]), Rank.valueOf(cardParts[1])));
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
            } else if (character == '"' && field.length() == 0 && !quoteClosed) {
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

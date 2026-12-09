import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class GameResult {

    private final double score;
    private final String playerName;
    private final List<Card> cards;
    private final int numberOfMatchesToSearchFor;
    private final int numberOfCardsNeededGuess;
    private final Rank rankToSearchFor;
    private final UUID gameId;

    public GameResult(double score, String playerName, List<Card> cards, Rank rankToSearchFor,
                      int numberOfMatchesToSearchFor, int numberOfCardsNeededGuess, UUID gameId) {
        this.score = score;
        this.playerName = playerName;
        this.cards = List.copyOf(cards);
        this.rankToSearchFor = rankToSearchFor;
        this.numberOfMatchesToSearchFor = numberOfMatchesToSearchFor;
        this.numberOfCardsNeededGuess = numberOfCardsNeededGuess;
        this.gameId = Objects.requireNonNull(gameId);
    }

    public double getScore() {
        return score;
    }

    public String getPlayerName() {
        return playerName;
    }

    public List<Card> getCards() {
        return cards;
    }

    public int getNumberOfMatchesToSearchFor() {
        return numberOfMatchesToSearchFor;
    }

    public int getNumberOfCardsNeededGuess() {
        return numberOfCardsNeededGuess;
    }

    public Rank getRankToSearchFor() {
        return rankToSearchFor;
    }

    public int getNumberOfCardsDealt() {
        return Round.countCards(cards, rankToSearchFor, numberOfMatchesToSearchFor);
    }

    public UUID getGameId() {
        return gameId;
    }

    static List<GameResult> multiplayerWinners(List<GameResult> game) {
        if (game.size() < 2) {
            return List.of();
        }
        double lowestScore = game.stream().mapToDouble(GameResult::getScore).min().orElseThrow();
        return game.stream().filter(result -> result.getScore() == lowestScore).toList();
    }
}

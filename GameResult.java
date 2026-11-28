import java.util.ArrayList;
import java.util.List;

public class GameResult {

    private final double score;
    private final String playerName;
    private final List<Card> cards;
    private final int numberOfMatchesToSearchFor;
    private final int numberOfCardsNeededGuess;
    private final Rank rankToSearchFor;

    public GameResult(double score, String playerName, Deck deck, Rank rankToSearchFor,
                      int numberOfMatchesToSearchFor, int numberOfCardsNeededGuess) {
        this(score, playerName, copyCards(deck), rankToSearchFor, numberOfMatchesToSearchFor,
                numberOfCardsNeededGuess);
    }

    public GameResult(double score, String playerName, List<Card> cards, Rank rankToSearchFor,
                      int numberOfMatchesToSearchFor, int numberOfCardsNeededGuess) {
        this.score = score;
        this.playerName = playerName;
        this.cards = List.copyOf(cards);
        this.rankToSearchFor = rankToSearchFor;
        this.numberOfMatchesToSearchFor = numberOfMatchesToSearchFor;
        this.numberOfCardsNeededGuess = numberOfCardsNeededGuess;
    }

    private static List<Card> copyCards(Deck deck) {
        List<Card> cards = new ArrayList<>();
        for (Card card : deck) {
            cards.add(card);
        }
        return cards;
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
}

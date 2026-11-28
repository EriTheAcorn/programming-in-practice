public class GameResult {

    private double score;
    private String playerName;
    private Deck deck = new Deck();
    private int numberOfMatchesToSearchFor = 0;
    private int numberOfCardsNeededGuess = 0;
    private Rank rankToSearchFor;

    public GameResult(double score, String playerName, Deck deck, Rank rankToSearchFor,
                           int numberOfMatchesToSearchFor, int numberOfCardsNeededGuess) {
        this.score = score;
        this.playerName = playerName;
        this.deck = deck;
        this.rankToSearchFor = rankToSearchFor;
        this.numberOfMatchesToSearchFor = numberOfMatchesToSearchFor;
        this.numberOfCardsNeededGuess = numberOfCardsNeededGuess;
    }

    public void resultMessage(int numberOfCardsDealt){
        System.out.println("It took " + numberOfCardsDealt + " cards to find " +
                this.numberOfMatchesToSearchFor + " matches of rank " + this.rankToSearchFor +
                ". You guessed it would take " + this.numberOfCardsNeededGuess +". Your score is " + this.score);
    }

    public double getScore() {
        return score;
    }

    public String getPlayerName() {
        return playerName;
    }
}

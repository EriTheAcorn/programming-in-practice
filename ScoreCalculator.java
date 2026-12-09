public class ScoreCalculator {
    public static double calculateScore(int numberOfCardsDealt, int guessedNumberOfCards, int numberOfMatchesToSearchFor) {
        double score = (double) Math.round(((double) Math.abs(numberOfCardsDealt
                - guessedNumberOfCards) / (double) numberOfMatchesToSearchFor) * 10) / 10;

        return score;
    }
}

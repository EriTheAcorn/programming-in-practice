public class ScoreCalculator {
    public static double calculateScore(int numberOfCardsDealt, int guessedNumberOfCards, int requiredMatches) {
        double score = (double) Math.round(((double) Math.abs(numberOfCardsDealt
                - guessedNumberOfCards) / (double) requiredMatches) * 10) /10;

        return score;
    }
}

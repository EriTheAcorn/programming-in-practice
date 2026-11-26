public class ScoreCalculator {
    public static double calculateScore(int cardGuessNo, int numberOfCardsGuess, int matchesNeeded) {
        double score = (double) Math.round(((double) Math.abs(cardGuessNo
                - numberOfCardsGuess) / (double) matchesNeeded) * 10) /10;

        return score;
    }
}

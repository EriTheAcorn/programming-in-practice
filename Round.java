public class Round {

    public static GameResult playGame(ConsoleInput consoleInput, Deck deck, String playerName) {
        int numberOfCardsDealt = 0;

        deck.shuffle();

        consoleInput.setRankToSearchFor(playerName);
        consoleInput.setNumberOfMatchesToSearchFor();
        consoleInput.setNumberOfCardsGuess();

        numberOfCardsDealt = searchDeck(deck, consoleInput.getRankToSearchFor(),
                consoleInput.getNumberOfMatchesToSearchFor());

        //gets the absolute value of the difference of guess vs actual, and divides by number of cards needed
        double score = ScoreCalculator.calculateScore(numberOfCardsDealt, consoleInput.getNumberOfCardsNeededGuess(),
                consoleInput.getNumberOfMatchesToSearchFor());

        GameResult gameResult = new GameResult(score, playerName, deck,
                consoleInput.getRankToSearchFor(), consoleInput.getNumberOfMatchesToSearchFor(),
                consoleInput.getNumberOfCardsNeededGuess());

        consoleInput.resultMessage(gameResult);

        return gameResult;
    }

    public static int searchDeck(Iterable<Card> cards, Rank targetRank, int numberMatchesToSearchFor) {
        return searchDeck(cards, targetRank, numberMatchesToSearchFor, true);
    }

    public static int countCards(Iterable<Card> cards, Rank targetRank, int numberMatchesToSearchFor) {
        return searchDeck(cards, targetRank, numberMatchesToSearchFor, false);
    }

    private static int searchDeck(Iterable<Card> cards, Rank targetRank, int numberMatchesToSearchFor,
                                  boolean displayCards) {
        if (numberMatchesToSearchFor < 1) {
            throw new IllegalArgumentException("The number of matches must be positive.");
        }
        int numberOfCardsDealt = 0;
        for (Card card : cards) {
            numberOfCardsDealt++;
            if (displayCards) {
                System.out.println("Dealt: " + card);
            }
            if (card.getRank() == targetRank) {
                if (displayCards) {
                    System.out.println("Match found");
                }
                if (--numberMatchesToSearchFor == 0) {
                    return numberOfCardsDealt;
                }
            }
        }
        throw new IllegalArgumentException("Not enough cards match the target rank.");
    }
}

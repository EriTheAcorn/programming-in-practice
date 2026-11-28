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

        GameResult gameResult = new GameResult(score, consoleInput.getPlayerName(), deck,
                consoleInput.getRankToSearchFor(), consoleInput.getNumberOfMatchesToSearchFor(),
                consoleInput.getNumberOfCardsNeededGuess());

        gameResult.resultMessage(numberOfCardsDealt);

        return gameResult;
    }

    public static int searchDeck(Deck deck, Rank targetRank, int numberMatchesToSearchFor) {
        int numberOfCardsDealt = 0;

        for (Card card : deck)
        {
            if (numberMatchesToSearchFor != 0){
                numberOfCardsDealt++;
                System.out.println("Dealt: " + card);
                if(card.getRank() == targetRank){
                    System.out.println("Match found");
                    numberMatchesToSearchFor--;
                }
            }
        }
        return numberOfCardsDealt;
    }
}

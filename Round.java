public class Round {

    public static GameResult playGame(ConsoleInput input, Deck deck, String playerName) {
        int cardGuessNo = 0;

        deck.shuffle();

        input.setRankToSearchFor(playerName);
        input.setNumberOfMatchesToSearchFor();
        input.setNumberOfCardsGuess();

        cardGuessNo = searchDeck(deck, input.getRankToSearchFor(), input.getNumberOfMatchesToSearchFor());

        //gets the absolute value of the difference of guess vs actual, and divides by number of cards needed
        double score = ScoreCalculator.calculateScore(cardGuessNo, input.getNumberOfCardsNeededGuess(),
                input.getNumberOfMatchesToSearchFor());

        GameResult result = new GameResult(score, input.getPlayerName(), deck, input.getRankToSearchFor(),
        input.getNumberOfMatchesToSearchFor(), input.getNumberOfCardsNeededGuess());

        result.resultMessage(cardGuessNo);

        return result;
    }

    public static int searchDeck(Deck deck, Rank rank, int numberMatchesToSearchFor) {
        int cardGuessNo = 0;

        for (Card c : deck)
        {
            if (numberMatchesToSearchFor != 0){
                cardGuessNo++;
                System.out.println("Dealt: " + c);
                if(c.getRank() == rank){
                    System.out.println("Match found");
                    numberMatchesToSearchFor--;
                }
            }
        }
        return cardGuessNo;
    }
}

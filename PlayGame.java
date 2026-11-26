import java.util.Scanner;

public class PlayGame {

    public static GameResult playGame(String playerNames) {

        Deck deck = new Deck();
        ConsoleInput input = new ConsoleInput();

        int cardGuessNo = 0;

        deck.shuffle();

        input.setPlayerName();
        input.setRankToSearchFor();
        input.setPlayerName();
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

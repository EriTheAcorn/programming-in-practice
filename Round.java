import java.util.concurrent.ThreadLocalRandom;
import java.util.UUID;

public class Round {
    @FunctionalInterface
    interface CardDealtListener {
        void onCardDealt(Card card, int cardNumber, int matchNumber, int totalMatches);
    }

    public static GameResult playGame(ConsoleInput consoleInput, Deck deck, String playerName, UUID gameId) {
        deck.shuffle();

        Rank targetRank;
        int numberOfMatches;
        int guess;
        if (playerName.equalsIgnoreCase("Computer")) {
            ThreadLocalRandom random = ThreadLocalRandom.current();
            Rank[] ranks = Rank.values();

            targetRank = ranks[random.nextInt(ranks.length)];
            numberOfMatches = random.nextInt(2, 5);

            // Expected position of the nth match among four copies in a 52-card deck.
            int expectedCards = (int) Math.round(numberOfMatches * 53.0 / 5);
            int minimumGuess = Math.max(numberOfMatches, expectedCards - 10);
            int maximumGuess = Math.min(48 + numberOfMatches, expectedCards + 10);

            guess = random.nextInt(minimumGuess, maximumGuess + 1);

            System.out.println(playerName + " chose rank " + targetRank + ", " + numberOfMatches
                    + " matches and a guess of " + guess + " cards.");
        } else {
            consoleInput.setRankToSearchFor(playerName);
            consoleInput.setNumberOfMatchesToSearchFor();
            consoleInput.setNumberOfCardsGuess();
            targetRank = consoleInput.getRankToSearchFor();
            numberOfMatches = consoleInput.getNumberOfMatchesToSearchFor();
            guess = consoleInput.getNumberOfCardsNeededGuess();
        }

        int numberOfCardsDealt = consoleInput.dealCards(deck, targetRank, numberOfMatches);

        // The score is the difference between the guess and the actual position,
        // divided by the number of matches.
        double score = ScoreCalculator.calculateScore(numberOfCardsDealt, guess, numberOfMatches);

        GameResult gameResult = new GameResult(score, playerName, deck.getCards(), targetRank, numberOfMatches, guess,
                gameId);

        consoleInput.resultMessage(gameResult);

        return gameResult;
    }

    public static int countCards(Iterable<Card> cards, Rank targetRank, int numberOfMatchesToSearchFor) {
        return searchDeck(cards, targetRank, numberOfMatchesToSearchFor,
                (card, cardNumber, matchNumber, totalMatches) -> {});
    }

    static int searchDeck(Iterable<Card> cards, Rank targetRank, int numberOfMatchesToSearchFor,
                          CardDealtListener listener) {
        if (numberOfMatchesToSearchFor < 2 || numberOfMatchesToSearchFor > 4) {
            throw new IllegalArgumentException("The number of matches must be 2, 3 or 4.");
        }
        int numberOfCardsDealt = 0;
        int matchesFound = 0;
        for (Card card : cards) {
            boolean matches = card.getRank() == targetRank;
            numberOfCardsDealt++;
            if (matches) {
                matchesFound++;
            }
            listener.onCardDealt(card, numberOfCardsDealt, matches ? matchesFound : 0,
                    numberOfMatchesToSearchFor);
            if (matchesFound == numberOfMatchesToSearchFor) {
                return numberOfCardsDealt;
            }
        }
        throw new IllegalArgumentException("Not enough cards match the target rank.");
    }
}

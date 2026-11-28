import java.util.*;

public class ConsoleInput {
    Scanner scanner = new Scanner(System.in);
    int numberOfPlayers;
    private String playerName;
    private int numberOfMatchesToSearchFor = 0;
    private int numberOfCardsNeededGuess = 0;
    private Rank rankToSearchFor;

    public ConsoleInput() {}

    public int getNumberOfPlayers () {
        return this.numberOfPlayers;
    }

    public String getPlayerName() {
        return playerName;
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

    public void setNumberOfPlayers(){
        System.out.println("How many players do you want to play?");
        this.numberOfPlayers = Integer.parseInt(scanner.nextLine());
    }

    public void setPlayerName(int playerNumber) {
        System.out.printf("Player %s, input your name: ", playerNumber);
        this.playerName = scanner.nextLine();
    }

    public void setNumberOfMatchesToSearchFor() {
        while (true) {
            System.out.println("How many rank matches are required? (1-4)");
            String input = scanner.nextLine();
            try {
                int matches = Integer.parseInt(input);
                if (matches >= 1 && matches <= 4) {
                    this.numberOfMatchesToSearchFor = matches;
                    return;
                }
            } catch (NumberFormatException exception) {
                // The prompt below covers non-numeric and out-of-range values.
            }
            System.out.println("Please enter a number from 1 to 4.");
        }
    }

    public String readLine() {
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }

    public void resultMessage(GameResult result) {
        System.out.println("It took " + result.getNumberOfCardsDealt() + " cards to find " +
                result.getNumberOfMatchesToSearchFor() + " matches of rank " + result.getRankToSearchFor() +
                ". You guessed it would take " + result.getNumberOfCardsNeededGuess() +
                ". Your score is " + result.getScore());
    }

    public void replay(GameResult result) {
        System.out.println("Replay for " + result.getPlayerName() + ":");
        System.out.println("Rank: " + result.getRankToSearchFor() + ", matches: "
                + result.getNumberOfMatchesToSearchFor() + ", guess: " + result.getNumberOfCardsNeededGuess());
        Round.searchDeck(result.getCards(), result.getRankToSearchFor(), result.getNumberOfMatchesToSearchFor());
        resultMessage(result);
    }

    public void setNumberOfCardsGuess() {
        System.out.printf("How many cards do you think will be dealt before %s matches of rank %s are found?\n",
                Integer.toString(getNumberOfMatchesToSearchFor()), getRankToSearchFor());
        this.numberOfCardsNeededGuess = Integer.parseInt(scanner.nextLine());
    }

    public void setRankToSearchFor(String playerName) {
        System.out.printf("%s, choose a target rank\n", playerName);
        this.rankToSearchFor = Rank.valueOf(scanner.nextLine().toUpperCase());

    }
}


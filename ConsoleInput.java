import java.io.UncheckedIOException;
import java.util.*;

public class ConsoleInput {
    private final Scanner scanner;
    int numberOfPlayers;
    private String playerName;
    private int numberOfMatchesToSearchFor = 0;
    private int numberOfCardsNeededGuess = 0;
    private Rank rankToSearchFor;

    public ConsoleInput() {
        this(new Scanner(System.in));
    }

    ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public static class InputEndedException extends RuntimeException {
        public InputEndedException() {
            super("Input ended. Exiting game.");
        }
    }

    public String readLine() {
        if (!scanner.hasNextLine()) {
            if (scanner.ioException() != null) {
                throw new UncheckedIOException(scanner.ioException());
            }
            throw new InputEndedException();
        }
        return scanner.nextLine().trim();
    }

    private int readInteger(String prompt, int minimum, int maximum) {
        while (true) {
            System.out.println(prompt);
            String input = readLine();
            try {
                int value = Integer.parseInt(input);
                if (value >= minimum && value <= maximum) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Invalid integer input is handled by the same message as an out-of-range value.
            }
            System.out.printf("Enter a whole number from %d to %d.%n", minimum, maximum);
        }
    }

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
        this.numberOfPlayers = readInteger("How many players do you want to play?", 1, 4);
    }

    public void setPlayerName(int playerNumber) {
        while (true) {
            System.out.printf("Player %s, input your name: ", playerNumber);
            String name = readLine();
            if (!name.isEmpty()) {
                this.playerName = name;
                return;
            }
            System.out.println("Enter a nonempty player name.");
        }
    }

    public void setNumberOfMatchesToSearchFor() {
        this.numberOfMatchesToSearchFor = readInteger("How many rank matches are required?\n", 2, 4);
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

    public void offerReplay(List<GameResult> results) {
        while (true) {
            System.out.println("Would you like to replay the game? (Y/N)");
            String choice = readLine();
            if (choice.equalsIgnoreCase("N")) {
                return;
            }
            if (choice.equalsIgnoreCase("Y")) {
                for (GameResult result : results) {
                    replay(result);
                }
                return;
            }
            System.out.println("Please enter Y or N.");
        }
    }

    public void showLeaderboard(List<GameResult> results) {
        System.out.println("Choose a leaderboard: 2, 3 or 4 matches, or B = back");
        String choice = readLine();

        if (choice.equalsIgnoreCase("B")) {
            return;
        }
        int numberOfMatchesToSearchFor;

        try {
            numberOfMatchesToSearchFor = Integer.parseInt(choice);
        } catch (NumberFormatException exception) {
            System.out.println("Please select 2, 3, 4 or B.");
            return;
        }
        if (numberOfMatchesToSearchFor < 2 || numberOfMatchesToSearchFor > 4) {
            System.out.println("Please select 2, 3, 4 or B.");
            return;
        }

        List<GameResult> top = Leaderboard.topFive(results, numberOfMatchesToSearchFor);
        System.out.println(numberOfMatchesToSearchFor + "-match leaderboard:");

        if (top.isEmpty()) {
            System.out.println("No saved results.");
            return;
        }

        for (int i = 0; i < top.size(); i++) {
            GameResult result = top.get(i);
            System.out.println((i + 1) + ". " + result.getPlayerName() + " - " + result.getScore()
                    + " (" + result.getNumberOfMatchesToSearchFor() + " matches)");
        }

        System.out.println("Enter an entry number to replay, or B to go back:");
        choice = readLine();
        
        if (choice.equalsIgnoreCase("B")) {
            return;
        }
        try {
            int entry = Integer.parseInt(choice);
            if (entry >= 1 && entry <= top.size()) {
                replay(top.get(entry - 1));
                return;
            }
        } catch (NumberFormatException exception) {
            // Report invalid replay selections below.
        }
        System.out.println("Please select a displayed entry or B.");
    }

    public void setNumberOfCardsGuess() {
        String prompt = String.format("How many cards do you think will be dealt before %s matches of rank %s are found?",
                getNumberOfMatchesToSearchFor(), getRankToSearchFor());
        this.numberOfCardsNeededGuess = readInteger(prompt, getNumberOfMatchesToSearchFor(), 52);
    }

    public void setRankToSearchFor(String playerName) {
        while (true) {
            System.out.printf("%s, choose a target rank%n", playerName);
            String input = readLine().toUpperCase(Locale.ROOT);
            switch (input) {
                case "A": case "1": input = "ACE"; break;
                case "2": input = "TWO"; break;
                case "3": input = "THREE"; break;
                case "4": input = "FOUR"; break;
                case "5": input = "FIVE"; break;
                case "6": input = "SIX"; break;
                case "7": input = "SEVEN"; break;
                case "8": input = "EIGHT"; break;
                case "9": input = "NINE"; break;
                case "10": input = "TEN"; break;
                case "J": input = "JACK"; break;
                case "Q": input = "QUEEN"; break;
                case "K": input = "KING"; break;
                default: break;
            }
            try {
                this.rankToSearchFor = Rank.valueOf(input);
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Enter a rank name (ACE through KING), 1-10, or A, J, Q, K.");
            }
        }
    }
}


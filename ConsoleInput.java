import java.io.UncheckedIOException;
import java.util.List;
import java.util.OptionalInt;
import java.util.Scanner;

public class ConsoleInput {
    private final Scanner scanner;
    private final Runnable cardPause;
    private final boolean supportsAnsi;
    int numberOfPlayers;
    private String playerName;
    private int numberOfMatchesToSearchFor = 0;
    private int numberOfCardsNeededGuess = 0;
    private Rank rankToSearchFor;

    public ConsoleInput() {
        this(new Scanner(System.in));
    }

    ConsoleInput(Scanner scanner) {
        this(scanner, ConsoleInput::pauseBetweenCards);
    }

    ConsoleInput(Scanner scanner, Runnable cardPause) {
        this(scanner, cardPause, terminalSupportsAnsi());
    }

    ConsoleInput(Scanner scanner, Runnable cardPause, boolean supportsAnsi) {
        this.scanner = scanner;
        this.cardPause = cardPause;
        this.supportsAnsi = supportsAnsi;
    }

    static boolean terminalSupportsAnsi() {
        return System.console() != null && !"dumb".equals(System.getenv("TERM"));
    }

    static void pauseBetweenCards() {
        try {
            Thread.sleep(500);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Card dealing was interrupted.", exception);
        }
    }

    public static class InputEndedException extends RuntimeException {
        public InputEndedException() {
            super("Input ended. Exiting game.");
        }
    }

    static class SetupCancelledException extends RuntimeException {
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

    void clearScreen() {
        if (supportsAnsi) {
            System.out.print("\033[2J\033[H");
            System.out.flush();
        }
    }

    void waitForContinue() {
        System.out.println("Press Enter to continue.");
        readLine();
    }

    private void waitForBack() {
        while (true) {
            System.out.println("Enter B to go back:");
            if (readLine().equalsIgnoreCase("B")) {
                return;
            }
            System.out.println("Please enter B.");
        }
    }

    private int readInteger(String prompt, int minimum, int maximum) {
        return readInteger(prompt, minimum, maximum, false);
    }

    private int readInteger(String prompt, int minimum, int maximum, boolean allowCancel) {
        while (true) {
            System.out.println(prompt);
            String input = readLine();
            if (allowCancel && input.equalsIgnoreCase("B")) {
                throw new SetupCancelledException();
            }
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

    public int getNumberOfPlayers() {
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

    public void setNumberOfPlayers() {
        this.numberOfPlayers = readInteger("How many players (1-4)? Enter B to return to the menu.",
                1, 4, true);
    }

    public void setPlayerName(int playerNumber) {
        while (true) {
            System.out.printf("Player %s, enter your name (or Computer; B returns to the menu): ", playerNumber);
            String name = readLine();
            if (name.equalsIgnoreCase("B")) {
                throw new SetupCancelledException();
            }
            if (!name.isEmpty()) {
                this.playerName = name;
                return;
            }
            System.out.println("Enter a nonempty player name.");
        }
    }

    public void setNumberOfMatchesToSearchFor() {
        this.numberOfMatchesToSearchFor = readInteger("How many rank matches are required (2-4)?", 2, 4);
    }

    public void resultMessage(GameResult result) {
        System.out.println("Round result for " + result.getPlayerName() + ":");
        System.out.println("  Rank: " + result.getRankToSearchFor());
        System.out.println("  Matches: " + result.getNumberOfMatchesToSearchFor());
        System.out.println("  Guess: " + result.getNumberOfCardsNeededGuess());
        System.out.println("  Cards dealt: " + result.getNumberOfCardsDealt());
        System.out.println("  Score: " + result.getScore() + " (lower is better)");
    }

    void gameSummary(List<GameResult> results) {
        System.out.println("\nGame summary (lower score is better):");
        for (GameResult result : results) {
            System.out.printf("%s | rank: %s | matches: %d | guess: %d | dealt: %d | score: %s%n",
                    result.getPlayerName(), result.getRankToSearchFor(), result.getNumberOfMatchesToSearchFor(),
                    result.getNumberOfCardsNeededGuess(), result.getNumberOfCardsDealt(), result.getScore());
        }
    }

    void showRules() {
        clearScreen();
        System.out.println("How to play");
        System.out.println("1. Choose 1-4 players. Enter Computer as a name for an automatic player.");
        System.out.println("2. Each player chooses a rank and 2-4 matches, then guesses how many cards");
        System.out.println("   will be dealt before that many cards of the chosen rank appear.");
        System.out.println("3. The score is the difference between the guess and cards dealt, divided");
        System.out.println("   by the number of matches and rounded to one decimal. Lower is better.");
        System.out.println("Saved rounds may appear on their match leaderboard and can be replayed.");
        waitForBack();
    }

    public void replay(GameResult result) {
        clearScreen();
        System.out.println("Replay for " + result.getPlayerName() + ":");
        System.out.println("Rank: " + result.getRankToSearchFor() + ", matches: "
                + result.getNumberOfMatchesToSearchFor() + ", guess: " + result.getNumberOfCardsNeededGuess());
        dealCards(result.getCards(), result.getRankToSearchFor(), result.getNumberOfMatchesToSearchFor());
        resultMessage(result);
        waitForContinue();
    }

    int dealCards(Iterable<Card> cards, Rank rank, int numberOfMatches) {
        return Round.searchDeck(cards, rank, numberOfMatches, this::displayDealtCard);
    }

    private void displayDealtCard(Card card, int cardNumber, int matchNumber, int totalMatches) {
        if (cardNumber > 1) {
            cardPause.run();
        }
        if (matchNumber > 0 && supportsAnsi) {
            System.out.print("\033[1;32m");
        }
        displayCard(card, cardNumber);
        if (matchNumber > 0) {
            System.out.printf("*** MATCH FOUND (%d/%d) ***%n", matchNumber, totalMatches);
            if (supportsAnsi) {
                System.out.print("\033[0m");
            }
        }
    }

    private void displayCard(Card card, int cardNumber) {
        String rank = card.getRank().getSymbol();
        System.out.println("Dealt card " + cardNumber + ":");
        System.out.println("+------------+");
        System.out.printf("| %-10s |%n", rank);
        System.out.printf("| %-10s |%n", card.getSuit());
        System.out.printf("| %10s |%n", rank);
        System.out.println("+------------+");
    }

    public void offerReplay(List<GameResult> results) {
        while (true) {
            System.out.println("Would you like to replay the game? (Y/N, or B = back to menu)");
            String choice = readLine();
            if (choice.equalsIgnoreCase("N") || choice.equalsIgnoreCase("B")) {
                return;
            }
            if (choice.equalsIgnoreCase("Y")) {
                for (GameResult result : results) {
                    replay(result);
                }
                return;
            }
            System.out.println("Please enter Y, N or B.");
        }
    }

    public void showLeaderboard(List<GameResult> results) {
        while (true) {
            clearScreen();
            int numberOfMatchesToSearchFor = chooseLeaderboard();
            if (numberOfMatchesToSearchFor < 0) {
                return;
            }

            List<GameResult> top = Leaderboard.topFive(results, numberOfMatchesToSearchFor);
            clearScreen();
            displayLeaderboard(top, numberOfMatchesToSearchFor);

            if (top.isEmpty()) {
                waitForBack();
                continue;
            }

            int entryIndex = chooseReplayIndex(top.size());
            if (entryIndex < 0) {
                continue;
            }
            replay(top.get(entryIndex));
            return;
        }
    }

    public void showAchievements(List<GameResult> results) {
        while (true) {
            System.out.println("Enter a player name to view achievements, or B to go back:");

            String name = readLine();

            if (name.equalsIgnoreCase("B")) {
                return;
            }
            if (name.isEmpty() || Achievements.isComputer(name)) {

                System.out.println("Enter a human player name.");
                continue;

            }
            Achievements.Progress progress = Achievements.forPlayer(name, results);
            System.out.println("Achievements for " + name + ":");

            if (progress.badges().isEmpty()) {
                System.out.println("No badges earned yet.");
            } else {
                progress.badges().stream().sorted().forEach(badge -> System.out.println("- " + badge));
            }

            System.out.println("Games played: " + progress.gamesPlayed()
                    + " (milestones: " + Achievements.milestoneTargets() + ")");
            System.out.println("Perfect prediction: " + (progress.perfectPrediction() ? "yes" : "no"));
            System.out.println("Sole wins by match count: "
                    + progress.winningMatchCounts().stream().sorted().toList() + " of " + Achievements.WIN_MATCH_COUNTS);
        }
    }

    private int chooseLeaderboard() {
        while (true) {
            System.out.println("Choose a leaderboard: 2, 3 or 4 matches, or B = back to menu");
            String choice = readLine();
            if (choice.equalsIgnoreCase("B")) {
                return -1;
            }
            OptionalInt number = parseInteger(choice);
            if (number.isPresent()) {
                int matchCount = number.getAsInt();
                if (matchCount >= 2 && matchCount <= 4) {
                    return matchCount;
                }
            }
            System.out.println("Please select 2, 3, 4 or B.");
        }
    }

    private void displayLeaderboard(List<GameResult> top, int numberOfMatches) {
        System.out.println(numberOfMatches + "-match leaderboard:");
        if (top.isEmpty()) {
            System.out.println("No saved results.");
            return;
        }

        int nameWidth = Math.max(6, top.stream()
                .mapToInt(result -> result.getPlayerName().length())
                .max()
                .orElse(0));
        String rowFormat = "%-3s  %-" + nameWidth + "s  %s%n";
        System.out.printf(rowFormat, "#", "Player", "Score (lower is better)");
        for (int i = 0; i < top.size(); i++) {
            GameResult result = top.get(i);
            System.out.printf(rowFormat, (i + 1) + ".", result.getPlayerName(), result.getScore());
        }
    }

    private int chooseReplayIndex(int resultCount) {
        while (true) {
            System.out.println("Enter an entry number to replay, or B to choose another leaderboard:");
            String choice = readLine();
            if (choice.equalsIgnoreCase("B")) {
                return -1;
            }
            OptionalInt entry = parseInteger(choice);
            if (entry.isPresent()) {
                int entryNumber = entry.getAsInt();
                if (entryNumber >= 1 && entryNumber <= resultCount) {
                    return entryNumber - 1;
                }
            }
            System.out.println("Please select a displayed entry or B.");
        }
    }

    private static OptionalInt parseInteger(String input) {
        try {
            return OptionalInt.of(Integer.parseInt(input));
        } catch (NumberFormatException exception) {
            return OptionalInt.empty();
        }
    }

    public void setNumberOfCardsGuess() {
        String prompt = String.format("How many cards before %s matches of rank %s (enter %s-52)?",
                getNumberOfMatchesToSearchFor(), getRankToSearchFor(), getNumberOfMatchesToSearchFor());
        this.numberOfCardsNeededGuess = readInteger(prompt, getNumberOfMatchesToSearchFor(), 52);
    }

    public void setRankToSearchFor(String playerName) {
        while (true) {
            System.out.printf("%s, choose a rank (A, 2-10, J, Q, K, or a rank name):%n", playerName);
            try {
                this.rankToSearchFor = Rank.fromInput(readLine());
                return;
            } catch (IllegalArgumentException e) {
                System.out.println("Enter a rank name (ACE through KING), 1-10, or A, J, Q, K.");
            }
        }
    }
}


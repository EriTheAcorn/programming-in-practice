import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    public static void main(String[] commandLineArguments) {
        Deck deck = new Deck();
        ConsoleInput consoleInput = new ConsoleInput();
        ResultStore store = new ResultStore(Path.of("game-results.csv"));
        List<GameResult> results;
        try {
            results = store.load();
        } catch (IOException exception) {
            System.err.println("Could not load saved results: " + exception.getMessage());
            return;
        }

        while (true) {
            System.out.println("\n1. Play a game\n2. View a leaderboard\n0. Exit");
            String choice = consoleInput.readLine();
            if (choice == null || choice.equals("0")) {
                return;
            } else if (choice.equals("1")) {
                new PlayGame(consoleInput, deck, store, results);
            } else if (choice.equals("2")) {
                showLeaderboard(consoleInput, results);
            } else {
                System.out.println("Please select 0, 1 or 2.");
            }
        }
    }

    private static void showLeaderboard(ConsoleInput consoleInput, List<GameResult> results) {
        System.out.println("Choose a leaderboard: 0 = overall, 1-4 = number of matches, or B = back");
        String choice = consoleInput.readLine();
        if (choice == null || choice.equalsIgnoreCase("B")) {
            return;
        }
        int matches;
        try {
            matches = Integer.parseInt(choice);
        } catch (NumberFormatException exception) {
            System.out.println("Please select 0-4 or B.");
            return;
        }
        if (matches < 0 || matches > 4) {
            System.out.println("Please select 0-4 or B.");
            return;
        }
        List<GameResult> top = Leaderboard.topFive(results, matches);
        System.out.println(matches == 0 ? "Overall leaderboard:" : matches + "-match leaderboard:");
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
        choice = consoleInput.readLine();
        if (choice == null || choice.equalsIgnoreCase("B")) {
            return;
        }
        try {
            int entry = Integer.parseInt(choice);
            if (entry >= 1 && entry <= top.size()) {
                consoleInput.replay(top.get(entry - 1));
                return;
            }
        } catch (NumberFormatException exception) {
            // Report invalid replay selections below.
        }
        System.out.println("Please select a displayed entry or B.");
    }
}
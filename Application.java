import java.io.IOException;
import java.util.List;

public class Application {
    private final ConsoleInput consoleInput;
    private final Deck deck;
    private final ResultStore store;

    public Application(ConsoleInput consoleInput, Deck deck, ResultStore store) {
        this.consoleInput = consoleInput;
        this.deck = deck;
        this.store = store;
    }

    public void run() {
        List<GameResult> results;

        // Try to load the saved results before showing the menu.
        try {
            results = store.load();
        } catch (IOException exception) {
            System.err.println("Could not load saved results: " + exception.getMessage());
            return;
        }

        try {
            consoleInput.clearScreen();

            while (true) {
                System.out.println("\nRankMatch\n1. Play a game\n2. View a leaderboard"
                        + "\n3. How to play\n4. View achievements\nB. Exit");
                String choice = consoleInput.readLine();

                if (choice.equalsIgnoreCase("B")) {
                    return;
                } else if (choice.equals("1")) {
                    new PlayGame(consoleInput, deck, store, results);
                } else if (choice.equals("2")) {
                    consoleInput.showLeaderboard(results);
                } else if (choice.equals("3")) {
                    consoleInput.showRules();
                } else if (choice.equals("4")) {
                    consoleInput.showAchievements(results);
                } else {
                    System.out.println("Please select 1, 2, 3, 4 or B.");
                    continue;
                }
                consoleInput.clearScreen();
            }
        } catch (ConsoleInput.InputEndedException exception) {
            System.out.println(exception.getMessage());
        }
    }
}

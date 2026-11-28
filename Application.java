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
        //tries to load the store
        try {
            results = store.load();
        } catch (IOException exception) {
            System.err.println("Could not load saved results: " + exception.getMessage());
            return;
        }

        // main menu
        try {
            while (true) {
                System.out.println("\n1. Play a game\n2. View a leaderboard\n0. Exit");
                String choice = consoleInput.readLine();
                if (choice.equals("0")) {
                    return;
                } else if (choice.equals("1")) {
                    new PlayGame(consoleInput, deck, store, results);
                } else if (choice.equals("2")) {
                    consoleInput.showLeaderboard(results);
                } else {
                    System.out.println("Please select 0, 1 or 2.");
                }
            }
        } catch (ConsoleInput.InputEndedException exception) {
            System.out.println(exception.getMessage());
        }
    }
}

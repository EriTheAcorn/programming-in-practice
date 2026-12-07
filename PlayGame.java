import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class PlayGame {
    public PlayGame(ConsoleInput consoleInput, Deck deck, ResultStore store, List<GameResult> savedResults) {

        List<String> playerNames = new ArrayList<>();
        List<GameResult> results = new ArrayList<>();

        consoleInput.clearScreen();
        try {
            consoleInput.setNumberOfPlayers();
            for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
                consoleInput.setPlayerName(i + 1);
                playerNames.add(consoleInput.getPlayerName());
            }
        } catch (ConsoleInput.SetupCancelledException exception) {
            System.out.println("Game setup cancelled.");
            consoleInput.waitForContinue();
            return;
        }

        for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            consoleInput.clearScreen();
            System.out.printf("Turn %d of %d: %s%n", i + 1, consoleInput.getNumberOfPlayers(), playerNames.get(i));
            GameResult result = Round.playGame(consoleInput, deck, playerNames.get(i));
            results.add(result);
            try {
                store.append(result);
                savedResults.add(result);
            } catch (IOException exception) {
                System.err.println("Could not save result for " + result.getPlayerName() + ": " + exception.getMessage());
            }
            if (i + 1 < consoleInput.getNumberOfPlayers()) {
                System.out.println("Next player: " + playerNames.get(i + 1));
                consoleInput.waitForContinue();
            }
        }

        if (results.size() > 1) {
            consoleInput.gameSummary(results);
            double lowestScore = 100;
            for (int i = 0; i < results.size(); i++) {
                if (results.get(i).getScore() < lowestScore) {
                    lowestScore = results.get(i).getScore();
                }
            }
            List<String> winners = new ArrayList<>();
            for (GameResult result : results) {
                if (result.getScore() == lowestScore) {
                    winners.add(result.getPlayerName());
                }
            }
            if (winners.size() == 1) {
                System.out.println("Winner: " + winners.get(0) + " with a score of " + lowestScore);
            } else {
                System.out.println("Winners (tie): " + String.join(", ", winners)
                        + " with a score of " + lowestScore);
            }
        }
        consoleInput.offerReplay(results);
    }
}

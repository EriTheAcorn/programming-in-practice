import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

public class PlayGame {
    public PlayGame(ConsoleInput consoleInput, Deck deck, ResultStore store, List<GameResult> savedResults) {
        List<String> playerNames = new ArrayList<>();
        List<GameResult> results = new ArrayList<>();
        Set<String> humanNames = new HashSet<>();

        consoleInput.clearScreen();

        try {
            consoleInput.setNumberOfPlayers();

            for (int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
                while (true) {
                    consoleInput.setPlayerName(i + 1);
                    String name = consoleInput.getPlayerName();
                    if (Achievements.isComputer(name) || humanNames.add(Achievements.playerKey(name))) {
                        playerNames.add(name);
                        break;
                    }
                    System.out.println("Each human player must use a different name.");
                }
            }
        } catch (ConsoleInput.SetupCancelledException exception) {
            System.out.println("Game setup cancelled.");
            consoleInput.waitForContinue();
            return;
        }

        UUID gameId = UUID.randomUUID();

        for (int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            consoleInput.clearScreen();
            System.out.printf("Turn %d of %d: %s%n", i + 1, consoleInput.getNumberOfPlayers(), playerNames.get(i));

            GameResult result = Round.playGame(consoleInput, deck, playerNames.get(i), gameId);
            results.add(result);
            if (i + 1 < consoleInput.getNumberOfPlayers()) {
                System.out.println("Next player: " + playerNames.get(i + 1));
                consoleInput.waitForContinue();
            }
        }

        List<GameResult> winners = GameResult.multiplayerWinners(results);
        if (results.size() > 1) {
            consoleInput.gameSummary(results);

            double lowestScore = winners.get(0).getScore();
            List<String> winnerNames = winners.stream().map(GameResult::getPlayerName).toList();
            
            if (winnerNames.size() == 1) {
                System.out.println("Winner: " + winnerNames.get(0) + " with a score of " + lowestScore);
            } else {
                System.out.println("Winners (tie): " + String.join(", ", winnerNames)
                        + " with a score of " + lowestScore);
            }
        }
        try {
            store.appendGame(results);
            Achievements.newlyEarned(savedResults, results, winners).forEach((name, badges) ->
                    badges.stream().sorted().forEach(badge ->
                            System.out.println("Achievement unlocked for " + name + ": " + badge)));
            savedResults.addAll(results);
        } catch (IOException exception) {
            System.err.println("Could not save game; results and achievements were not updated: "
                    + exception.getMessage());
        }
        consoleInput.offerReplay(results);
    }
}

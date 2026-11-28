import java.util.ArrayList;
import java.util.List;

public class PlayGame {
    public PlayGame(ConsoleInput consoleInput, Deck deck) {

        List<String> playerNames = new ArrayList<>();
        List<GameResult> results = new ArrayList<>();

        consoleInput.setNumberOfPlayers();

        for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            consoleInput.setPlayerName(i + 1);
            playerNames.add(consoleInput.getPlayerName());
        }

        for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            results.add(Round.playGame(consoleInput, deck, playerNames.get(i)));
        }

        if (results.size() > 1) {
            double lowestScore = results.stream().mapToDouble(GameResult::getScore).min().getAsDouble();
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
    }
}

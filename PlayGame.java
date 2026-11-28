import java.util.ArrayList;
import java.util.List;

public class PlayGame {
    public PlayGame(ConsoleInput consoleInput, Deck deck) {

        List<String> playerNames = new ArrayList<>();

        consoleInput.setNumberOfPlayers();

        for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            consoleInput.setPlayerName(i + 1);
            playerNames.add(consoleInput.getPlayerName());
        }

        for(int i = 0; i < consoleInput.getNumberOfPlayers(); i++) {
            Round.playGame(consoleInput, deck, playerNames.get(i));
        }
    }
}

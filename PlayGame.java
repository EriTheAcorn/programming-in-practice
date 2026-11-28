import java.util.ArrayList;
import java.util.List;

public class PlayGame {
    public PlayGame(ConsoleInput input, Deck deck) {

        List<String> playerNames = new ArrayList<>();

        input.setNumberOfPlayers();

        for(int i = 0; i < input.getNumberOfPlayers(); i++) {
            input.setPlayerName(i + 1);
            playerNames.add(input.getPlayerName());
        }

        for(int i = 0; i < input.getNumberOfPlayers(); i++) {
            Round.playGame(input, deck, playerNames.get(i));
        }
    }
}

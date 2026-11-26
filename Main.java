import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public Scanner read = new Scanner(System.in);
    public Deck deck = new Deck();

    public static void main(String[] args) {
        ConsoleInput input = new ConsoleInput();
        List<String> playerNames = new ArrayList<>();

        input.setNumberOfPlayers();

        for(int i = 0; i < input.getNumberOfPlayers() -1; i++) {
            input.setPlayerName();
            playerNames.add(input.getPlayerName());
        }

        for(int i = 0; i < input.getNumberOfPlayers() -1; i++) {
           PlayGame.playGame(playerNames.get(i));
        }
    }

}
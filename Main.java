import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] commandLineArguments) {
        Deck deck = new Deck();
        ConsoleInput consoleInput = new ConsoleInput();

        try {
            PlayGame playGame = new PlayGame(consoleInput, deck);
        } catch (ConsoleInput.InputEndedException e) {
            System.out.println(e.getMessage());
        }
    }
}
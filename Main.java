import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Deck deck = new Deck();
        ConsoleInput input = new ConsoleInput();

        PlayGame playGame = new PlayGame(input, deck);
    }
}
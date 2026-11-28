import java.nio.file.Path;

public class Main {

    public static void main(String[] commandLineArguments) {
        Deck deck = new Deck();
        ConsoleInput consoleInput = new ConsoleInput();
        ResultStore store = new ResultStore(Path.of("game-results.csv"));

        new Application(consoleInput, deck, store).run();
    }
}

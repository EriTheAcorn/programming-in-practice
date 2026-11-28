import java.util.*;

public class ConsoleInput {
    Scanner read = new Scanner(System.in);
    int numberOfPlayers;
    private String playerName;
    private int numberOfMatchesToSearchFor = 0;
    private int numberOfCardsNeededGuess = 0;
    private Rank rankToSearchFor;

    public ConsoleInput() {}

    public int getNumberOfPlayers () {
        return this.numberOfPlayers;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getNumberOfMatchesToSearchFor() {
        return numberOfMatchesToSearchFor;
    }

    public int getNumberOfCardsNeededGuess() {
        return numberOfCardsNeededGuess;
    }

    public Rank getRankToSearchFor() {
        return rankToSearchFor;
    }

    public void setNumberOfPlayers(){
        System.out.println("How many players do you want to play?");
        this.numberOfPlayers = Integer.parseInt(read.nextLine());
    }

    public void setPlayerName(int playerNumber) {
        System.out.printf("Player %s, input your name: ", playerNumber);
        this.playerName = read.nextLine();
    }

    public void setNumberOfMatchesToSearchFor() {
        System.out.println("How many rank matches are required?\n");
        this.numberOfMatchesToSearchFor = Integer.parseInt(read.nextLine());
    }

    public void setNumberOfCardsGuess() {
        System.out.printf("How many cards do you think will be dealt before %s matches of rank %s are found?\n",
                Integer.toString(getNumberOfMatchesToSearchFor()), getRankToSearchFor());
        this.numberOfCardsNeededGuess = Integer.parseInt(read.nextLine());
    }

    public void setRankToSearchFor(String playerName) {
        System.out.printf("%s, choose a target rank\n", playerName);
        this.rankToSearchFor = Rank.valueOf(read.nextLine().toUpperCase());

    }
}


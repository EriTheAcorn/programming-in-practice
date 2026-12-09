import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class Achievements {
    private static final List<Integer> GAME_MILESTONES = List.of(1, 5, 10, 20);
    static final List<Integer> WIN_MATCH_COUNTS = List.of(2, 3, 4);

    public record Progress(int gamesPlayed, boolean perfectPrediction, Set<Integer> winningMatchCounts,
                           Set<String> badges) {
    }

    public static String playerKey(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isComputer(String name) {
        return name.trim().equalsIgnoreCase("Computer");
    }

    public static Progress forPlayer(String name, List<GameResult> results) {
        return forPlayer(name, groupGames(results).values());
    }

    static String milestoneTargets() {
        return GAME_MILESTONES.stream().map(String::valueOf).collect(Collectors.joining(", "));
    }

    static Map<String, Set<String>> newlyEarned(List<GameResult> history, List<GameResult> game,
                                                 List<GameResult> winners) {

        Collection<List<GameResult>> previousGames = groupGames(history).values();
        Map<String, Set<String>> earnedByPlayer = new LinkedHashMap<>();

        for (GameResult result : game) {
            String name = result.getPlayerName();
            if (isComputer(name)) {
                continue;
            }

            Progress previous = forPlayer(name, previousGames);
            Set<Integer> wins = new HashSet<>(previous.winningMatchCounts());
            recordWin(wins, winners, result);
            Set<String> earned = new HashSet<>(badgesFor(previous.gamesPlayed() + 1,
                    previous.perfectPrediction() || isPerfectPrediction(result), wins));

            earned.removeAll(previous.badges());

            if (!earned.isEmpty()) {
                earnedByPlayer.put(name, earned);
            }
        }
        return earnedByPlayer;
    }

    private static Progress forPlayer(String name, Collection<List<GameResult>> games) {
        String key = playerKey(name);
        int gamesPlayed = 0;
        boolean perfect = false;
        Set<Integer> wins = new HashSet<>();

        if (!isComputer(name)) {

            for (List<GameResult> game : games) {
                GameResult playerResult = findPlayerResult(game, key);
                if (playerResult == null) {
                    continue;
                }               
                gamesPlayed++;
                
                perfect |= isPerfectPrediction(playerResult);
                recordWin(wins, GameResult.multiplayerWinners(game), playerResult);
            }
        }

        return new Progress(gamesPlayed, perfect, Set.copyOf(wins), badgesFor(gamesPlayed, perfect, wins));
    }

    private static Map<UUID, List<GameResult>> groupGames(List<GameResult> results) {
        Map<UUID, List<GameResult>> games = new HashMap<>();
        for (GameResult result : results) {
            games.computeIfAbsent(result.getGameId(), ignored -> new ArrayList<>()).add(result);
        }
        return games;
    }

    private static GameResult findPlayerResult(List<GameResult> game, String key) {
        for (GameResult result : game) {
            if (playerKey(result.getPlayerName()).equals(key)) {
                return result;
            }
        }
        return null;
    }

    private static boolean isPerfectPrediction(GameResult result) {
        return result.getNumberOfCardsNeededGuess() == result.getNumberOfCardsDealt();
    }

    private static void recordWin(Set<Integer> wins, List<GameResult> winners, GameResult result) {
        if (winners.size() == 1 && winners.get(0) == result) {
            wins.add(result.getNumberOfMatchesToSearchFor());
        }
    }

    private static Set<String> badgesFor(int gamesPlayed, boolean perfect, Set<Integer> wins) {
        Set<String> badges = new HashSet<>();
        if (perfect) {
            badges.add("Perfect prediction");
        }
        for (int milestone : GAME_MILESTONES) {
            if (gamesPlayed >= milestone) {
                badges.add(milestone + (milestone == 1 ? " game played" : " games played"));
            }
        }
        if (wins.containsAll(WIN_MATCH_COUNTS)) {
            badges.add("Winner with every match count");
        }
        return Set.copyOf(badges);
    }
}

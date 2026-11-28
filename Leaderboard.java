import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Leaderboard {
    public static List<GameResult> topFive(List<GameResult> results, int numberOfMatchesToSearchFor) {
        if (numberOfMatchesToSearchFor < 2 || numberOfMatchesToSearchFor > 4) {
            throw new IllegalArgumentException("The leaderboard match count must be 2, 3 or 4.");
        }
        return results.stream()
                .filter(result -> result.getNumberOfMatchesToSearchFor() == numberOfMatchesToSearchFor)
                .sorted(Comparator.comparingDouble(GameResult::getScore))
                .limit(5)
                .collect(Collectors.toList());
    }
}

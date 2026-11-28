import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class Leaderboard {
    public static List<GameResult> topFive(List<GameResult> results, int numberOfMatchesToSearchFor) {
        return results.stream()
                .filter(result -> numberOfMatchesToSearchFor == 0
                        || result.getNumberOfMatchesToSearchFor() == numberOfMatchesToSearchFor)
                .sorted(Comparator.comparingDouble(GameResult::getScore))
                .limit(5)
                .collect(Collectors.toList());
    }
}

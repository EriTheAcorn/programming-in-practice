import java.util.Locale;

// Used as a single place for rank values and their short display symbols.
public enum Rank {
    ACE("A"),
    TWO("2"),
    THREE("3"),
    FOUR("4"),
    FIVE("5"),
    SIX("6"),
    SEVEN("7"),
    EIGHT("8"),
    NINE("9"),
    TEN("10"),
    JACK("J"),
    QUEEN("Q"),
    KING("K");

    private final String symbol;

    Rank(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public static Rank fromInput(String input) {
        String normalized = input.toUpperCase(Locale.ROOT);
        if (normalized.equals("1")) {
            return ACE;
        }
        for (Rank rank : values()) {
            if (rank.name().equals(normalized) || rank.symbol.equals(normalized)) {
                return rank;
            }
        }
        throw new IllegalArgumentException("Unknown rank: " + input);
    }
}

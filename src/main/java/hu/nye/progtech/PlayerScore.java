package hu.nye.progtech;

/**
 * Immutable Value Object representing a player's name and total number of wins.
 */
public record PlayerScore(String name, int wins) {
    public PlayerScore {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Player name cannot be null or blank.");
        }
        if (wins < 0) {
            throw new IllegalArgumentException("Wins cannot be negative.");
        }
    }
}

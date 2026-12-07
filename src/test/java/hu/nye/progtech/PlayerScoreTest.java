package hu.nye.progtech;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerScoreTest {

    @Test
    void testValidPlayerScore() {
        PlayerScore score = new PlayerScore("Anvar", 2);
        assertEquals("Anvar", score.name());
        assertEquals(2, score.wins());
    }

    @Test
    void testInvalidPlayerScoreThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerScore(" ", 1));
        assertThrows(IllegalArgumentException.class, () -> new PlayerScore("", 0));
        assertThrows(IllegalArgumentException.class, () -> new PlayerScore(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new PlayerScore("Anvar", -1));
    }

    @Test
    void testRecordEquality() {
        PlayerScore first = new PlayerScore("Anvar", 3);
        PlayerScore second = new PlayerScore("Anvar", 3);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }
}

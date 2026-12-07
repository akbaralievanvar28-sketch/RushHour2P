package hu.nye.progtech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    @TempDir
    Path tempDir;

    private DatabaseManager db;

    @BeforeEach
    void setUp() {
        db = new DatabaseManager("jdbc:sqlite:" + tempDir.resolve("test.db"));
    }

    @Test
    void testEmptyHighScores() {
        List<PlayerScore> scores = db.getHighScores(10);
        assertTrue(scores.isEmpty());
    }

    @Test
    void testRecordWinAndSortingAndLimit() {
        db.recordWin("Bob");
        db.recordWin("Anvar");
        db.recordWin("Anvar");

        List<PlayerScore> scores = db.getHighScores(10);
        assertEquals(2, scores.size());
        assertEquals("Anvar", scores.get(0).name());
        assertEquals(2, scores.get(0).wins());
        assertEquals("Bob", scores.get(1).name());
        assertEquals(1, scores.get(1).wins());

        List<PlayerScore> topOne = db.getHighScores(1);
        assertEquals(1, topOne.size());
        assertEquals("Anvar", topOne.get(0).name());
    }

    @Test
    void testSaveAndLoadBoard() {
        Board board = new Board(5, 8);
        board.addVehicle(new Vehicle('A', 2, 1, 2, true));
        board.addVehicle(new Vehicle('B', 3, 5, 2, true));

        db.saveBoard("test", board);
        Board loaded = db.loadBoard("test");

        assertNotNull(loaded);
        assertEquals(5, loaded.getRows());
        assertEquals(8, loaded.getCols());
        assertNotNull(loaded.getVehicle('A'));
        assertEquals(2, loaded.getVehicle('A').getRow());
        assertEquals(1, loaded.getVehicle('A').getCol());
    }

    @Test
    void testLoadNonExistentBoardReturnsNull() {
        assertNull(db.loadBoard("нет такого"));
    }
}

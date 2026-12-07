package hu.nye.progtech;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    @TempDir
    Path tempDir;

    private final GameEngine engine = new GameEngine();

    @Test
    void testLoadValidBoardFromFile() throws IOException {
        Path levelFile = tempDir.resolve("level.txt");
        Files.writeString(levelFile, "3 6\nA 0 0 2 H\nB 2 4 2 H\n");

        Board board = engine.loadBoardFromFile(levelFile.toString());
        assertEquals(3, board.getRows());
        assertEquals(6, board.getCols());
        assertNotNull(board.getVehicle('A'));
        assertNotNull(board.getVehicle('B'));
        assertEquals(0, board.getVehicle('A').getRow());
        assertEquals(0, board.getVehicle('A').getCol());
    }

    @Test
    void testLoadBoardWithMalformedLineSkipsLine() throws IOException {
        Path levelFile = tempDir.resolve("malformed.txt");
        Files.writeString(levelFile, "4 8\nA 1 2\nB 2 3 2 H\n");

        Board board = engine.loadBoardFromFile(levelFile.toString());
        assertEquals(4, board.getRows());
        assertEquals(8, board.getCols());
        assertNull(board.getVehicle('A'));
        assertNotNull(board.getVehicle('B'));
    }

    @Test
    void testLoadMissingFileFallsBackToDefaultBoard() {
        Path missingFile = tempDir.resolve("does_not_exist.txt");
        Board board = engine.loadBoardFromFile(missingFile.toString());

        assertEquals(6, board.getRows());
        assertEquals(12, board.getCols());
        assertNotNull(board.getVehicle('A'));
        assertNotNull(board.getVehicle('B'));
    }

    @Test
    void testMakeMachineMoveWhenNoMovesAvailable() {
        Board board = new Board(1, 2);
        board.addVehicle(new Vehicle('X', 0, 0, 2, true));

        Board result = engine.makeMachineMove(board);
        assertSame(board, result);
    }

    @Test
    void testMakeMachineMoveWhenMovesAvailable() {
        Board board = engine.createDefaultBoard();
        Board result = engine.makeMachineMove(board);
        assertNotSame(board, result);
    }
}

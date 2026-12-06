package hu.nye.progtech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Board and GameEngine business logic.
 */
class BoardTest {
    private Board board;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        board = new Board(6, 12);
        engine = new GameEngine();
    }

    @Test
    void testAddVehicleValidAndOverlap() {
        assertTrue(board.addVehicle(new Vehicle('A', 1, 1, 2, true)));
        // Overlapping vehicle should fail
        assertFalse(board.addVehicle(new Vehicle('X', 1, 2, 2, false)));
        // Out of bounds vehicle should fail
        assertFalse(board.addVehicle(new Vehicle('Y', 5, 11, 2, true)));
    }

    @Test
    void testRemoveVehicle() {
        board.addVehicle(new Vehicle('X', 0, 0, 2, true));
        assertTrue(board.removeVehicle('X'));
        assertNull(board.getVehicle('X'));
        assertFalse(board.removeVehicle('X'));
    }

    @Test
    void testValidAndBlockedSlides() {
        board.addVehicle(new Vehicle('A', 2, 1, 2, true));
        board.addVehicle(new Vehicle('X', 1, 4, 3, false));

        // Slide right 1 cell (free) -> valid
        assertTrue(board.moveVehicle('A', 1));
        assertEquals(2, board.getVehicle('A').getCol());

        // Slide right 1 more cell -> blocked by X at col 4
        assertFalse(board.moveVehicle('A', 1));

        // Slide vertical vehicle X down by 2 cells -> valid
        assertTrue(board.moveVehicle('X', 2));
        assertEquals(3, board.getVehicle('X').getRow());

        // Now path for A is clear!
        assertTrue(board.moveVehicle('A', 3));
    }

    @Test
    void testHumanWinCondition() {
        board.addVehicle(new Vehicle('A', 1, 9, 2, true));
        assertEquals('.', board.checkWinner());
        // Slide right 2 cells to exit the 12-column board
        assertTrue(board.moveVehicle('A', 2));
        assertEquals('A', board.checkWinner());
    }

    @Test
    void testMachineWinCondition() {
        board.addVehicle(new Vehicle('B', 3, 1, 2, true));
        assertEquals('.', board.checkWinner());
        // Slide left 2 cells to exit left margin
        assertTrue(board.moveVehicle('B', -2));
        assertEquals('B', board.checkWinner());
    }

    @Test
    void testMachineMoveGeneration() {
        Board defaultBoard = engine.createDefaultBoard();
        List<Board> moves = engine.generateAllPossibleMoves(defaultBoard);
        assertFalse(moves.isEmpty());

        Board nextBoard = engine.makeMachineMove(defaultBoard);
        assertNotNull(nextBoard);
    }
}

package hu.nye.progtech;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void testAddVehicleSuccessAndCollision() {
        Board board = new Board(6, 6);
        assertTrue(board.addVehicle(new Vehicle('A', 2, 1, 2, true)));
        assertFalse(board.addVehicle(new Vehicle('X', 2, 2, 2, false)));
        assertFalse(board.addVehicle(new Vehicle('Y', 0, 5, 2, true)));
    }

    @Test
    void testDuplicateVehicleIdRejected() {
        Board board = new Board(6, 6);
        assertTrue(board.addVehicle(new Vehicle('A', 1, 1, 2, true)));
        assertFalse(board.addVehicle(new Vehicle('A', 3, 3, 2, true)));
    }

    @Test
    void testVerticalVehicleADoesNotWinInLastColumn() {
        Board board = new Board(6, 6);
        assertTrue(board.addVehicle(new Vehicle('A', 1, 5, 2, false)));
        assertEquals('.', board.checkWinner());
    }

    @Test
    void testMoveVehicleAndInvalidMoves() {
        Board board = new Board(6, 6);
        board.addVehicle(new Vehicle('A', 2, 1, 2, true));
        board.addVehicle(new Vehicle('X', 1, 3, 2, false));

        assertFalse(board.moveVehicle('A', 0));
        assertFalse(board.moveVehicle('Z', 1));
        assertFalse(board.moveVehicle('A', 1));
        assertTrue(board.moveVehicle('X', 2));
        assertTrue(board.moveVehicle('A', 2));
    }

    @Test
    void testDeepCopyIsolation() {
        Board original = new Board(6, 6);
        original.addVehicle(new Vehicle('A', 2, 1, 2, true));

        Board copy = new Board(original);
        assertTrue(copy.moveVehicle('A', 2));

        assertEquals(3, copy.getVehicle('A').getCol());
        assertEquals(1, original.getVehicle('A').getCol());
    }

    @Test
    void testWinConditionsAndRemove() {
        Board board = new Board(6, 6);
        board.addVehicle(new Vehicle('A', 2, 4, 2, true));
        board.addVehicle(new Vehicle('B', 4, 0, 2, true));

        assertEquals('.', board.checkWinner());
        assertTrue(board.moveVehicle('A', 1));
        assertEquals('A', board.checkWinner());

        assertTrue(board.removeVehicle('A'));
        assertFalse(board.removeVehicle('A'));
        assertTrue(board.moveVehicle('B', -1));
        assertEquals('B', board.checkWinner());
    }
}

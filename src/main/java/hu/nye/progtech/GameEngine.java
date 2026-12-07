package hu.nye.progtech;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Handles game rules, file loading, default board initialization, and random AI moves.
 */
public class GameEngine {
    private static final Logger logger = LoggerFactory.getLogger(GameEngine.class);
    private final Random random = new Random();

    /**
     * Creates a default 6x12 board with Hero Car A, Hero Car B, and obstacles.
     *
     * @return initialized Board
     */
    public Board createDefaultBoard() {
        logger.info("Initializing default 6x12 board.");
        Board board = new Board(6, 12);
        // Hero Car A (Human) at row 2 (index 1), exits right
        board.addVehicle(new Vehicle('A', 1, 1, 2, true));
        // Hero Car B (Bot) at row 4 (index 3), exits left
        board.addVehicle(new Vehicle('B', 3, 9, 2, true));

        // Obstacles
        board.addVehicle(new Vehicle('X', 0, 4, 3, false));
        board.addVehicle(new Vehicle('Y', 2, 7, 3, false));
        board.addVehicle(new Vehicle('Z', 0, 8, 2, false));
        board.addVehicle(new Vehicle('W', 4, 2, 2, true));
        return board;
    }

    /**
     * Loads a board configuration from a plain text file.
     * Format:
     * Line 1: rows cols (e.g., "6 12")
     * Next lines: id row col length H/V (e.g., "A 1 1 2 H")
     *
     * @param filePath path to the .txt level file
     * @return loaded Board, or default board if loading fails
     */
    public Board loadBoardFromFile(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String[] dims = br.readLine().trim().split("\\s+");
            int rows = Integer.parseInt(dims[0]);
            int cols = Integer.parseInt(dims[1]);
            Board board = new Board(rows, cols);

            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) continue;
                String[] parts = line.trim().split("\\s+");
                if (parts.length < 5) {
                    logger.warn("Skipping malformed line in level file '{}': {}", filePath, line);
                    continue;
                }
                char id = parts[0].charAt(0);
                int r = Integer.parseInt(parts[1]);
                int c = Integer.parseInt(parts[2]);
                int len = Integer.parseInt(parts[3]);
                boolean horiz = parts[4].equalsIgnoreCase("H");
                board.addVehicle(new Vehicle(id, r, c, len, horiz));
            }
            logger.info("Successfully loaded board from file: {}", filePath);
            return board;
        } catch (IOException | NumberFormatException | NullPointerException e) {
            logger.warn("Failed to load file '{}'. Falling back to default board.", filePath);
            return createDefaultBoard();
        }
    }

    /**
     * Generates all valid board states reachable in one single move.
     *
     * @param currentBoard the current game state
     * @return list of all possible next Board states
     */
    public List<Board> generateAllPossibleMoves(Board currentBoard) {
        List<Board> nextStates = new ArrayList<>();
        int maxSlide = Math.max(currentBoard.getRows(), currentBoard.getCols());

        for (Vehicle v : currentBoard.getVehicles()) {
            for (int steps = -maxSlide; steps <= maxSlide; steps++) {
                if (steps == 0) continue;
                Board copy = new Board(currentBoard);
                if (copy.moveVehicle(v.getId(), steps)) {
                    nextStates.add(copy);
                }
            }
        }
        return nextStates;
    }

    /**
     * Executes a random valid move for the machine opponent.
     *
     * @param currentBoard the current game state
     * @return new Board after the machine's move, or currentBoard if no moves exist
     */
    public Board makeMachineMove(Board currentBoard) {
        List<Board> possibleStates = generateAllPossibleMoves(currentBoard);
        if (possibleStates.isEmpty()) {
            logger.info("Machine has no valid moves.");
            return currentBoard;
        }
        Board chosen = possibleStates.get(random.nextInt(possibleStates.size()));
        logger.info("Machine evaluated {} states and picked one randomly.", possibleStates.size());
        return chosen;
    }
}

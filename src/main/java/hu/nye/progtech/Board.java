package hu.nye.progtech;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the NxM rectangular game board for Two-player Rush Hour.
 */
public class Board {
    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;

    /**
     * Initializes an empty board of size rows x cols.
     *
     * @param rows number of rows (N)
     * @param cols number of columns (M)
     */
    public Board(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.vehicles = new ArrayList<>();
    }

    /**
     * Creates a deep copy of an existing board (used by AI to simulate moves).
     *
     * @param other the board to copy
     */
    public Board(Board other) {
        this.rows = other.rows;
        this.cols = other.cols;
        this.vehicles = new ArrayList<>();
        for (Vehicle v : other.vehicles) {
            this.vehicles.add(new Vehicle(v));
        }
    }

    /**
     * Adds a vehicle to the board if the cells are free, ID is unique, and within bounds.
     *
     * @param v the vehicle to add
     * @return true if placed successfully, false otherwise
     */
    public boolean addVehicle(Vehicle v) {
        if (getVehicle(v.getId()) != null) {
            return false;
        }
        char[][] grid = getGrid();
        for (int i = 0; i < v.getLength(); i++) {
            int r = v.isHorizontal() ? v.getRow() : v.getRow() + i;
            int c = v.isHorizontal() ? v.getCol() + i : v.getCol();
            if (r < 0 || r >= rows || c < 0 || c >= cols || grid[r][c] != '.') {
                return false;
            }
        }
        vehicles.add(v);
        return true;
    }

    /**
     * Removes a vehicle by its ID.
     *
     * @param id character ID of the vehicle
     * @return true if removed, false if not found
     */
    public boolean removeVehicle(char id) {
        return vehicles.removeIf(v -> v.getId() == id);
    }

    /**
     * Finds a vehicle by its character ID.
     *
     * @param id character ID
     * @return Vehicle object or null if not found
     */
    public Vehicle getVehicle(char id) {
        for (Vehicle v : vehicles) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    /**
     * Slides a vehicle along its fixed axis by a given number of steps.
     * Positive steps move right/down, negative steps move left/up.
     *
     * @param id    vehicle identifier
     * @param steps number of cells to slide
     * @return true if the move is valid and executed, false otherwise
     */
    public boolean moveVehicle(char id, int steps) {
        if (steps == 0) return false;
        Vehicle v = getVehicle(id);
        if (v == null) return false;

        char[][] grid = getGrid();
        int stepDir = Integer.compare(steps, 0);
        int distance = Math.abs(steps);

        for (int step = 1; step <= distance; step++) {
            int checkRow = v.getRow();
            int checkCol = v.getCol();

            if (v.isHorizontal()) {
                checkCol = (stepDir > 0) ? v.getCol() + v.getLength() - 1 + step : v.getCol() - step;
            } else {
                checkRow = (stepDir > 0) ? v.getRow() + v.getLength() - 1 + step : v.getRow() - step;
            }

            if (v.getId() == 'A' && v.isHorizontal() && checkCol == cols && step == distance) {
                v.setCol(v.getCol() + steps);
                return true;
            }
            if (v.getId() == 'B' && v.isHorizontal() && checkCol == -1 && step == distance) {
                v.setCol(v.getCol() + steps);
                return true;
            }

            if (checkRow < 0 || checkRow >= rows || checkCol < 0 || checkCol >= cols) {
                return false;
            }
            if (grid[checkRow][checkCol] != '.') {
                return false;
            }
        }

        if (v.isHorizontal()) {
            v.setCol(v.getCol() + steps);
        } else {
            v.setRow(v.getRow() + steps);
        }
        return true;
    }

    /**
     * Checks if Human ('A') or Machine ('B') has reached their exit.
     *
     * @return 'A' if Human won, 'B' if Machine won, or '.' if game continues
     */
    public char checkWinner() {
        Vehicle carA = getVehicle('A');
        if (carA != null && carA.isHorizontal() && carA.getCol() + carA.getLength() > cols) {
            return 'A';
        }
        Vehicle carB = getVehicle('B');
        if (carB != null && carB.isHorizontal() && carB.getCol() < 0) {
            return 'B';
        }
        return '.';
    }

    /**
     * Builds a 2D character matrix representing the current board state.
     *
     * @return 2D char array where '.' means an empty cell
     */
    public char[][] getGrid() {
        char[][] grid = new char[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : vehicles) {
            for (int i = 0; i < v.getLength(); i++) {
                int r = v.isHorizontal() ? v.getRow() : v.getRow() + i;
                int c = v.isHorizontal() ? v.getCol() + i : v.getCol();
                if (r >= 0 && r < rows && c >= 0 && c < cols) {
                    grid[r][c] = v.getId();
                }
            }
        }
        return grid;
    }

    /**
     * Prints the board with column letters (a, b, c...) and row numbers (1, 2, 3...).
     */
    public void printBoard() {
        char[][] grid = getGrid();
        System.out.print("   ");
        for (int c = 0; c < cols; c++) {
            System.out.print((char) ('a' + c) + " ");
        }
        System.out.println();

        for (int r = 0; r < rows; r++) {
            System.out.printf("%2d ", r + 1);
            for (int c = 0; c < cols; c++) {
                System.out.print(grid[r][c] + " ");
            }
            System.out.println();
        }
    }

    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public List<Vehicle> getVehicles() { return vehicles; }
}

package hu.nye.progtech;

/**
 * Represents a single vehicle (Hero Car or obstacle) on the Rush Hour board.
 */
public class Vehicle {
    private final char id;
    private int row;
    private int col;
    private final int length;
    private final boolean horizontal;

    /**
     * Creates a new vehicle with fixed size and orientation.
     *
     * @param id         unique character identifier ('A' for Human, 'B' for Bot, others for obstacles)
     * @param row        starting row index (0-based)
     * @param col        starting column index (0-based)
     * @param length     length of the vehicle (typically 2 or 3)
     * @param horizontal true if oriented horizontally, false if vertically
     */
    public Vehicle(char id, int row, int col, int length, boolean horizontal) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.length = length;
        this.horizontal = horizontal;
    }

    /**
     * Creates a deep copy of an existing vehicle.
     *
     * @param other the vehicle to copy
     */
    public Vehicle(Vehicle other) {
        this(other.id, other.row, other.col, other.length, other.horizontal);
    }

    public char getId() { return id; }
    public int getRow() { return row; }
    public void setRow(int row) { this.row = row; }
    public int getCol() { return col; }
    public void setCol(int col) { this.col = col; }
    public int getLength() { return length; }
    public boolean isHorizontal() { return horizontal; }
}

package hu.nye.progtech;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles saving and loading edited game boards using a local SQLite database via JDBC.
 */
public class DatabaseManager {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseManager.class);
    private final String dbUrl;

    /**
     * Initializes the database manager and creates tables if they do not exist.
     *
     * @param dbUrl JDBC connection string (e.g., "jdbc:sqlite:rush_hour.db")
     */
    public DatabaseManager(String dbUrl) {
        this.dbUrl = dbUrl;
        initDatabase();
    }

    private void initDatabase() {
        String createBoards = "CREATE TABLE IF NOT EXISTS boards (" +
                "name TEXT PRIMARY KEY, rows INTEGER, cols INTEGER)";
        String createVehicles = "CREATE TABLE IF NOT EXISTS vehicles (" +
                "board_name TEXT, id TEXT, row INTEGER, col INTEGER, length INTEGER, horizontal INTEGER)";
        String createPlayers = "CREATE TABLE IF NOT EXISTS players (" +
                "name TEXT PRIMARY KEY, wins INTEGER)";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             Statement stmt = conn.createStatement()) {
            stmt.execute(createBoards);
            stmt.execute(createVehicles);
            stmt.execute(createPlayers);
        } catch (SQLException e) {
            logger.error("Database initialization failed", e);
        }
    }

    /**
     * Records one win for the player.
     *
     * @param playerName name of the winning player
     */
    public void recordWin(String playerName) {
        String sql = "INSERT INTO players(name, wins) VALUES(?, 1) " +
                "ON CONFLICT(name) DO UPDATE SET wins = wins + 1";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playerName);
            ps.executeUpdate();
            logger.info("Recorded win for player '{}'.", playerName);
        } catch (SQLException e) {
            logger.error("Failed to record win for '{}'", playerName, e);
        }
    }

    /**
     * Retrieves the top players sorted by wins descending and then by name ascending.
     *
     * @param limit maximum number of records to return
     * @return list of PlayerScore objects
     */
    public List<PlayerScore> getHighScores(int limit) {
        String sql = "SELECT name, wins FROM players " +
                "ORDER BY wins DESC, name LIMIT ?";
        List<PlayerScore> scores = new ArrayList<>();

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    scores.add(new PlayerScore(rs.getString("name"), rs.getInt("wins")));
                }
            }
            logger.info("Loaded {} high score entries.", scores.size());
        } catch (SQLException e) {
            logger.error("Failed to load high scores", e);
        }
        return scores;
    }

    /**
     * Saves a board configuration under a given slot name.
     *
     * @param boardName unique name of the saved board
     * @param board     Board object to save
     */
    public void saveBoard(String boardName, Board board) {
        String delBoard = "DELETE FROM boards WHERE name = ?";
        String delVeh = "DELETE FROM vehicles WHERE board_name = ?";
        String insBoard = "INSERT INTO boards(name, rows, cols) VALUES(?, ?, ?)";
        String insVeh = "INSERT INTO vehicles(board_name, id, row, col, length, horizontal) VALUES(?, ?, ?, ?, ?, ?)";

        try (Connection conn = DriverManager.getConnection(dbUrl)) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(delBoard);
                 PreparedStatement ps2 = conn.prepareStatement(delVeh);
                 PreparedStatement ps3 = conn.prepareStatement(insBoard);
                 PreparedStatement ps4 = conn.prepareStatement(insVeh)) {

                ps1.setString(1, boardName);
                ps1.executeUpdate();

                ps2.setString(1, boardName);
                ps2.executeUpdate();

                ps3.setString(1, boardName);
                ps3.setInt(2, board.getRows());
                ps3.setInt(3, board.getCols());
                ps3.executeUpdate();

                for (Vehicle v : board.getVehicles()) {
                    ps4.setString(1, boardName);
                    ps4.setString(2, String.valueOf(v.getId()));
                    ps4.setInt(3, v.getRow());
                    ps4.setInt(4, v.getCol());
                    ps4.setInt(5, v.getLength());
                    ps4.setInt(6, v.isHorizontal() ? 1 : 0);
                    ps4.executeUpdate();
                }
                conn.commit();
                logger.info("Board '{}' saved to database.", boardName);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            logger.error("Failed to save board '{}'", boardName, e);
        }
    }

    /**
     * Loads a saved board by name from the SQLite database.
     *
     * @param boardName name of the saved board
     * @return loaded Board, or null if not found
     */
    public Board loadBoard(String boardName) {
        String selBoard = "SELECT rows, cols FROM boards WHERE name = ?";
        String selVeh = "SELECT id, row, col, length, horizontal FROM vehicles WHERE board_name = ?";

        try (Connection conn = DriverManager.getConnection(dbUrl);
             PreparedStatement psBoard = conn.prepareStatement(selBoard);
             PreparedStatement psVeh = conn.prepareStatement(selVeh)) {

            psBoard.setString(1, boardName);
            ResultSet rsBoard = psBoard.executeQuery();
            if (!rsBoard.next()) {
                logger.warn("Board '{}' not found in database.", boardName);
                return null;
            }

            Board board = new Board(rsBoard.getInt("rows"), rsBoard.getInt("cols"));
            psVeh.setString(1, boardName);
            ResultSet rsVeh = psVeh.executeQuery();

            while (rsVeh.next()) {
                char id = rsVeh.getString("id").charAt(0);
                int r = rsVeh.getInt("row");
                int c = rsVeh.getInt("col");
                int len = rsVeh.getInt("length");
                boolean horiz = rsVeh.getInt("horizontal") == 1;
                board.addVehicle(new Vehicle(id, r, c, len, horiz));
            }
            logger.info("Board '{}' loaded from database.", boardName);
            return board;
        } catch (SQLException e) {
            logger.error("Failed to load board '{}'", boardName, e);
            return null;
        }
    }
}

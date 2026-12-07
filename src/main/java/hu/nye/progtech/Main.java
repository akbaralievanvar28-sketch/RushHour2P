package hu.nye.progtech;

import java.util.List;
import java.util.Scanner;

/**
 * Console user interface for the Two-player Rush Hour board editor and game.
 */
public class Main {
    private static final String DB_URL = "jdbc:sqlite:rush_hour.db";

    /**
     * Entry point of the application.
     *
     * @param args optional command-line argument: path to a level .txt file
     */
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GameEngine engine = new GameEngine();
        DatabaseManager db = new DatabaseManager(DB_URL);
        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine().trim();
        while (playerName.isEmpty()) {
            System.out.print("Enter your name: ");
            playerName = scanner.nextLine().trim();
        }
        System.out.println("Welcome, " + playerName + "!");
        Board board = (args.length > 0)
                ? engine.loadBoardFromFile(args[0])
                : engine.createDefaultBoard();

        while (true) {
            System.out.println("\n=== TWO-PLAYER RUSH HOUR ===");
            board.printBoard();
            System.out.println("1. Play against Bot (Human = A -> Right exit, Bot = B -> Left exit)");
            System.out.println("2. Board Editor (Add/Remove vehicle, Resize board)");
            System.out.println("3. Save current board to SQLite DB");
            System.out.println("4. Load board from SQLite DB");
            System.out.println("5. Load board from .txt file");
            System.out.println("6. Reset to default board");
            System.out.println("7. High scores");
            System.out.println("0. Exit");
            System.out.print("Select option: ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1" -> {
                    if (board.getVehicle('A') == null || board.getVehicle('B') == null) {
                        System.out.println("Board must contain both A and B.");
                    } else {
                        playGame(scanner, engine, new Board(board), playerName, db);
                    }
                }
                case "2" -> board = editBoard(scanner, board);
                case "3" -> {
                    System.out.print("Enter save name: ");
                    String name = scanner.nextLine().trim();
                    db.saveBoard(name, board);
                }
                case "4" -> {
                    System.out.print("Enter board name to load: ");
                    String name = scanner.nextLine().trim();
                    Board loaded = db.loadBoard(name);
                    if (loaded != null) board = loaded;
                }
                case "5" -> {
                    System.out.print("Enter .txt file path: ");
                    String path = scanner.nextLine().trim();
                    board = engine.loadBoardFromFile(path);
                }
                case "6" -> board = engine.createDefaultBoard();
                case "7" -> {
                    List<PlayerScore> scores = db.getHighScores(10);
                    System.out.println("\n--- HIGH SCORES ---");
                    if (scores.isEmpty()) {
                        System.out.println("No wins yet.");
                    } else {
                        for (int i = 0; i < scores.size(); i++) {
                            PlayerScore s = scores.get(i);
                            System.out.println((i + 1) + ". " + s.name() + " - " + s.wins() + " wins");
                        }
                    }
                }
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private static void playGame(Scanner scanner, GameEngine engine, Board gameBoard, String playerName, DatabaseManager db) {
        while (true) {
            System.out.println("\n--- CURRENT BOARD ---");
            gameBoard.printBoard();

            char winner = gameBoard.checkWinner();
            if (winner != '.') {
                if (winner == 'A') {
                    db.recordWin(playerName);
                }
                System.out.println(winner == 'A' ? playerName + " wins! Hero Car A exited!" : "BOT WINS! Hero Car B exited!");
                return;
            }

            System.out.print("Your move (e.g., 'A 3' to move right/down, 'X -2' to move left/up, or 'quit'): ");
            String input = scanner.nextLine().trim();
            if (input.equalsIgnoreCase("quit")) return;

            String[] parts = input.split("\\s+");
            if (parts.length != 2) {
                System.out.println("Format: <VehicleID> <Steps> (example: A 2)");
                continue;
            }

            try {
                char id = Character.toUpperCase(parts[0].charAt(0));
                int steps = Integer.parseInt(parts[1]);
                if (!gameBoard.moveVehicle(id, steps)) {
                    System.out.println("Invalid move! Path blocked or out of bounds.");
                    continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("Steps must be an integer.");
                continue;
            }

            char afterMove = gameBoard.checkWinner();
            if (afterMove == 'A') {
                gameBoard.printBoard();
                db.recordWin(playerName);
                System.out.println(playerName + " wins! Hero Car A exited!");
                return;
            } else if (afterMove == 'B') {
                gameBoard.printBoard();
                System.out.println("BOT WINS! Hero Car B exited!");
                return;
            }

            System.out.println("Bot is thinking...");
            gameBoard = engine.makeMachineMove(gameBoard);
        }
    }

    private static Board editBoard(Scanner scanner, Board board) {
        while (true) {
            System.out.println("\n--- BOARD EDITOR ---");
            board.printBoard();
            System.out.println("1. Add vehicle");
            System.out.println("2. Remove vehicle");
            System.out.println("3. Create new empty NxM board");
            System.out.println("0. Back to main menu");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    try {
                        System.out.print("Enter ID (A=Human, B=Bot, other=Obstacle): ");
                        char id = Character.toUpperCase(scanner.nextLine().trim().charAt(0));
                        System.out.print("Enter start row (1 to " + board.getRows() + "): ");
                        int r = Integer.parseInt(scanner.nextLine().trim()) - 1;
                        System.out.print("Enter start column letter (a to " + (char) ('a' + board.getCols() - 1) + "): ");
                        int c = Character.toLowerCase(scanner.nextLine().trim().charAt(0)) - 'a';
                        System.out.print("Enter length (2 or 3): ");
                        int len = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Orientation (H for horizontal, V for vertical): ");
                        boolean horiz = scanner.nextLine().trim().equalsIgnoreCase("H");

                        if (board.addVehicle(new Vehicle(id, r, c, len, horiz))) {
                            System.out.println("Vehicle added.");
                        } else {
                            System.out.println("Cannot place vehicle there (overlap or out of bounds).");
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid input.");
                    }
                }
                case "2" -> {
                    System.out.print("Enter vehicle ID to remove: ");
                    String s = scanner.nextLine().trim();
                    if (!s.isEmpty() && board.removeVehicle(Character.toUpperCase(s.charAt(0)))) {
                        System.out.println("Removed.");
                    } else {
                        System.out.println("Vehicle not found.");
                    }
                }
                case "3" -> {
                    try {
                        System.out.print("Enter rows (N): ");
                        int n = Integer.parseInt(scanner.nextLine().trim());
                        System.out.print("Enter cols (M): ");
                        int m = Integer.parseInt(scanner.nextLine().trim());
                        if (n > 0 && m > 0 && m <= 26) {
                            board = new Board(n, m);
                        } else {
                            System.out.println("Invalid dimensions.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid number.");
                    }
                }
                case "0" -> {
                    return board;
                }
            }
        }
    }
}

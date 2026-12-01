package rushhour.ui;

import java.io.IOException;
import java.util.Scanner;
import rushhour.engine.GameEngine;
import rushhour.loader.DefaultBoardFactory;
import rushhour.engine.Player;
import java.sql.SQLException;
import rushhour.database.DatabaseManager;
import rushhour.database.BoardRepository;
import rushhour.database.BoardService;
import rushhour.editor.*;
import rushhour.model.*;
import java.util.List;
import java.nio.file.Path;
import rushhour.loader.BoardLoader;

/**
 * Entry point for the Rush Hour command-line application.
 */
public class RushHourApplication {

    private final Scanner scanner;
    private final BoardPrinter boardPrinter = new BoardPrinter();
    private final BoardService boardService;
    private final BoardLoader boardLoader = new BoardLoader();

    /**
     * Creates the application using the provided scanner.
     *
     * @param scanner the scanner used to read user input
     * @throws IllegalArgumentException if the scanner is null
     */
    public RushHourApplication(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner cannot be null.");
        }

        DatabaseManager databaseManager = new DatabaseManager();

        try {
            databaseManager.initializeDatabase();
        } catch (SQLException exception) {
            throw new IllegalStateException("Could not initialize the database.", exception);
        }

        this.boardService = new BoardService(new BoardRepository(databaseManager));
        this.scanner = scanner;
    }

    /**
     * Starts the command-line application and displays the main menu.
     */
    public void start() {
        boolean running = true;

        while (running) {
            displayMenu();

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> startNewGame();
                case "2" -> loadSavedBoard();
                case "3" -> openBoardEditor();
                case "4" -> displaySavedBoards();
                case "5" -> {
                    System.out.println("Exiting Rush Hour.");
                    running = false;
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }
    }

    /**
     * Displays the main menu options.
     */
    private void displayMenu() {
        System.out.println("\n===== RUSH HOUR =====");
        System.out.println("1. Start New Game");
        System.out.println("2. Load Board");
        System.out.println("3. Board Editor");
        System.out.println("4. Saved Boards");
        System.out.println("5. Exit");
        System.out.print("Select an option: ");
    }

    /**
     * Starts a new game using a board loaded from a file or the default configuration.
     */
    private void startNewGame() {
        GameState gameState;

        System.out.print("Enter board file path (press Enter for default board): ");
        String filePath = scanner.nextLine().trim();

        if (filePath.isEmpty()) {
            gameState = new DefaultBoardFactory().createDefaultGameState();
        } else {
            try {
                gameState = boardLoader.load(Path.of(filePath));
                System.out.println("Board loaded successfully.");
            } catch (IOException | IllegalArgumentException exception) {
                System.out.println("Could not load board: " + exception.getMessage());
                System.out.println("Using the default board instead.");
                gameState = new DefaultBoardFactory().createDefaultGameState();
            }
        }

        GameEngine gameEngine = new GameEngine(gameState);

        System.out.println("\nNew game started.");
        System.out.println("Human player: " + gameState.getHumanHeroID());
        System.out.println("Machine player: " + gameState.getMachineHeroID());

        System.out.println(boardPrinter.renderGameState(gameState));
        playGame(gameEngine, gameState);
    }

    /**
     * Opens the board editor using the default board configuration.
     */
    private void openBoardEditor() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        GameState gameState = factory.createDefaultGameState();

        Board board = gameState.getBoard();
        BoardEditor boardEditor = new BoardEditor(board);

        boolean editing = true;

        while (editing) {
            System.out.println("\n===== BOARD EDITOR =====");
            System.out.println(boardPrinter.renderGameState(gameState));
            System.out.println("1. Add Vehicle");
            System.out.println("2. Remove Vehicle");
            System.out.println("3. Update Vehicle Position");
            System.out.println("4. Save Board");
            System.out.println("5. Return to Main Menu");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addVehicleToBoard(boardEditor, gameState);
                case "2" -> removeVehicleFromBoard(boardEditor, gameState);
                case "3" -> updateVehiclePosition(boardEditor, gameState);
                case "4" -> saveEditedBoard(boardEditor, gameState);
                case "5" -> editing = false;
                default -> System.out.println("Invalid option.");
            }
        }
    }

    /**
     * Reads vehicle details and adds the vehicle to the edited board.
     *
     * @param boardEditor the editor managing the board
     * @param gameState the current game configuration
     */
    private void addVehicleToBoard(BoardEditor boardEditor, GameState gameState) {
        try {
            System.out.print("Enter vehicle ID: ");
            String id = scanner.nextLine().trim();

            System.out.print("Enter vehicle length (2 or 3): ");
            int length = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter orientation (H/V): ");
            String orientationInput = scanner.nextLine().trim().toUpperCase();

            Orientation orientation;

            if (orientationInput.equals("H")) {
                orientation = Orientation.HORIZONTAL;
            } else if (orientationInput.equals("V")) {
                orientation = Orientation.VERTICAL;
            } else {
                throw new IllegalArgumentException("Orientation must be H or V.");
            }

            System.out.print("Enter starting row: ");
            int row = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter starting column: ");
            int column = Integer.parseInt(scanner.nextLine().trim());

            Vehicle vehicle = new Vehicle(id, length, orientation, new Position(row, column));
            boardEditor.addVehicle(vehicle);

            System.out.println("Vehicle added successfully.");
            System.out.println(boardPrinter.renderGameState(gameState));

        } catch (NumberFormatException exception) {
            System.out.println("Invalid number. Enter a whole number.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not add vehicle: " + exception.getMessage());
        }
    }

    /**
     * Runs the game until either player wins.
     *
     * @param gameState the current game state
     * @param gameEngine the engine controlling the game
     */
    private void playGame(GameEngine gameEngine, GameState gameState) {
        while (!gameEngine.hasHumanWon() && !gameEngine.hasMachineWon()) {
            playHumanTurn(gameEngine, gameState);

            if (gameEngine.hasHumanWon() || gameEngine.hasMachineWon()) {
                break;
            }

            gameEngine.executeMachineTurn();

            System.out.println("\nMachine has made its move.");
            System.out.println(boardPrinter.renderGameState(gameState));
        }

        if (gameEngine.hasHumanWon()) {
            System.out.println("Human player wins!");
        } else {
            System.out.println("Machine player wins!");
        }
    }

    /**
     * Reads and executes one human move.
     *
     * @param gameState the current game state
     * @param gameEngine the engine controlling the game
     */
    private void playHumanTurn(GameEngine gameEngine, GameState gameState) {
        boolean moveCompleted = false;

        while (!moveCompleted) {
            try {
                System.out.print("\nEnter vehicle ID: ");
                String vehicleId = scanner.nextLine().trim();

                System.out.print("Enter movement distance (positive or negative): ");
                int distance = Integer.parseInt(scanner.nextLine().trim());

                Move move = new Move(vehicleId, distance);

                gameEngine.executeTurnMove(Player.HUMAN, move);

                System.out.println("\nYour move:");
                System.out.println(boardPrinter.renderGameState(gameState));

                moveCompleted = true;
            } catch (NumberFormatException exception) {
                System.out.println("Invalid distance. Enter a whole number.");
            } catch (IllegalArgumentException exception) {
                System.out.println("Invalid move: " + exception.getMessage());
            }
        }
    }

    /**
     * Removes a vehicle from the edited board using its ID.
     *
     * @param boardEditor the editor managing the board
     * @param gameState the current game configuration
     */
    private void removeVehicleFromBoard(BoardEditor boardEditor, GameState gameState) {
        try {
            System.out.print("Enter vehicle ID to remove: ");
            String vehicleId = scanner.nextLine().trim();

            if (vehicleId.equals(gameState.getHumanHeroID()) || vehicleId.equals(gameState.getMachineHeroID())) {
                throw new IllegalArgumentException("Hero vehicles cannot be removed.");
            }

            boardEditor.removeVehicle(vehicleId);

            System.out.println("Vehicle removed successfully.");
            System.out.println(boardPrinter.renderGameState(gameState));

        } catch (IllegalArgumentException exception) {
            System.out.println("Could not remove vehicle: " + exception.getMessage());
        }
    }

    /**
     * Updates the position of an existing vehicle.
     *
     * @param boardEditor the editor managing the board
     * @param gameState the current game configuration
     */
    private void updateVehiclePosition(BoardEditor boardEditor, GameState gameState) {
        try {
            System.out.print("Enter vehicle ID to move: ");
            String vehicleId = scanner.nextLine().trim();

            Vehicle existingVehicle = boardEditor.getBoard().getVehicles().stream()
                    .filter(vehicle -> vehicle.getId().equals(vehicleId))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Vehicle not found."));

            System.out.print("Enter new starting row: ");
            int row = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Enter new starting column: ");
            int column = Integer.parseInt(scanner.nextLine().trim());

            if (vehicleId.equals(gameState.getHumanHeroID())
                    || vehicleId.equals(gameState.getMachineHeroID())) {

                int exitCoordinate = vehicleId.equals(gameState.getHumanHeroID())
                        ? gameState.getHumanExitCoordinate()
                        : gameState.getMachineExitCoordinate();

                int newHeroCoordinate = existingVehicle.getOrientation() == Orientation.HORIZONTAL
                        ? row
                        : column;

                if (newHeroCoordinate != exitCoordinate) {
                    throw new IllegalArgumentException("Hero vehicles must remain aligned with their exits.");
                }
            }

            Vehicle updatedVehicle = new Vehicle(
                    existingVehicle.getId(),
                    existingVehicle.getLength(),
                    existingVehicle.getOrientation(),
                    new Position(row, column)
            );

            boardEditor.updateVehicle(updatedVehicle);

            System.out.println("Vehicle position updated successfully.");
            System.out.println(boardPrinter.renderGameState(gameState));

        } catch (NumberFormatException exception) {
            System.out.println("Invalid position. Enter whole numbers.");
        } catch (IllegalArgumentException exception) {
            System.out.println("Could not update vehicle: " + exception.getMessage());
        }
    }

    /**
     * Saves the edited board under a name provided by the user.
     *
     * @param boardEditor the editor managing the board
     * @param gameState the original game configuration
     */
    private void saveEditedBoard(BoardEditor boardEditor, GameState gameState) {
        try {
            System.out.print("Enter a name for this board: ");
            String name = scanner.nextLine().trim();

            boardService.saveEditedBoard(name, boardEditor.getBoard(), gameState);

            System.out.println("Board saved successfully.");

        } catch (IllegalArgumentException exception) {
            System.out.println("Could not save board: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
        }
    }

    /**
     * Loads a saved board and starts a game using its configuration.
     */
    private void loadSavedBoard() {
        try {
            System.out.print("Enter the name of the board to load: ");
            String name = scanner.nextLine().trim();

            GameState gameState = boardService.loadBoard(name)
                    .orElseThrow(() -> new IllegalArgumentException("Board not found."));

            GameEngine gameEngine = new GameEngine(gameState);

            System.out.println("Board loaded successfully.");
            System.out.println(boardPrinter.renderGameState(gameState));

            playGame(gameEngine, gameState);

        } catch (IllegalArgumentException exception) {
            System.out.println("Could not load board: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
        }
    }

    /**
     * Displays the names of all saved boards.
     */
    private void displaySavedBoards() {
        try {
            List<String> boardNames = boardService.getAllBoardNames();

            System.out.println("\n===== SAVED BOARDS =====");

            if (boardNames.isEmpty()) {
                System.out.println("No saved boards found.");
                return;
            }


            for (int i = 0; i < boardNames.size(); i++) {
                System.out.println((i + 1) + ". " + boardNames.get(i));
            }

            System.out.println("\n1. Delete a Board");
            System.out.println("2. Return to Main Menu");
            System.out.print("Select an option: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                deleteSavedBoard();
            } else if (!choice.equals("2")) {
                System.out.println("Invalid option.");
            }

        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
        }
    }

    /**
     * Deletes a saved board using its name.
     */
    private void deleteSavedBoard() {
        try {
            System.out.print("Enter the name of the board to delete: ");
            String name = scanner.nextLine().trim();

            boolean deleted = boardService.deleteBoard(name);

            if (deleted) {
                System.out.println("Board deleted successfully.");
            } else {
                System.out.println("Board not found.");
            }

        } catch (IllegalArgumentException exception) {
            System.out.println("Could not delete board: " + exception.getMessage());
        } catch (SQLException exception) {
            System.out.println("Database error: " + exception.getMessage());
        }
    }

    /**
     * Launches the Rush Hour application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        RushHourApplication application = new RushHourApplication(new Scanner(System.in));
        application.start();
    }
}
package rushhour.ui;

import java.util.Scanner;
import rushhour.engine.GameEngine;
import rushhour.loader.DefaultBoardFactory;
import rushhour.model.GameState;
import rushhour.engine.Player;
import rushhour.model.Move;

/**
 * Entry point for the Rush Hour command-line application.
 */
public class RushHourApplication {

    private final Scanner scanner;
    private final BoardPrinter boardPrinter = new BoardPrinter();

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
                case "2" -> System.out.println("Loading a saved board...");
                case "3" -> System.out.println("Opening the board editor...");
                case "4" -> System.out.println("Displaying saved boards...");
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
     * Creates a new game using the default board configuration.
     */
    private void startNewGame() {
        DefaultBoardFactory factory = new DefaultBoardFactory();
        GameState gameState = factory.createDefaultGameState();

        GameEngine gameEngine = new GameEngine(gameState);

        System.out.println("\nNew game started.");
        System.out.println("Human player: " + gameState.getHumanHeroID());
        System.out.println("Machine player: " + gameState.getMachineHeroID());

        System.out.println(boardPrinter.renderGameState(gameState));
        playGame(gameEngine, gameState);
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

            if (gameEngine.hasHumanWon()) {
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
     * Launches the Rush Hour application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        RushHourApplication application = new RushHourApplication(new Scanner(System.in));
        application.start();
    }
}
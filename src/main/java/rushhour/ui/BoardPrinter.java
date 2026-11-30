package rushhour.ui;

import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import rushhour.model.GameState;
import rushhour.model.ExitSide;

/**
 * Displays the Rush Hour board in the command-line interface.
 */
public class BoardPrinter {

    private static final int CELL_WIDTH = 5;
    private static final int CELL_HEIGHT = 2;

    /**
     * Renders the board with vehicle IDs centred in their occupied cells.
     *
     * @param board the board to display
     * @return the formatted board representation
     * @throws IllegalArgumentException if the board is null
     */
    public String render(Board board) {
        if (board == null) {
            throw new IllegalArgumentException("Board cannot be null.");
        }

        return renderBoard(board, null);
    }

    /**
     * Renders the game board with markers for both player exits.
     *
     * @param gameState the current game state
     * @return the formatted board representation
     * @throws IllegalArgumentException if the game state is null
     */
    public String renderGameState(GameState gameState) {
        if (gameState == null) {
            throw new IllegalArgumentException("Game state cannot be null.");
        }

        return renderBoard(gameState.getBoard(), gameState);
    }

    /**
     * Fills the drawing canvas with spaces.
     *
     * @param canvas the drawing canvas
     */
    private void initializeCanvas(char[][] canvas) {
        for (int row = 0; row < canvas.length; row++) {
            for (int column = 0; column < canvas[row].length; column++) {
                canvas[row][column] = ' ';
            }
        }
    }

    /**
     * Builds the board representation and optionally draws player exits.
     *
     * @param board the board to display
     * @param gameState the game state containing exit information, or null
     * @return the formatted board representation
     */
    private String renderBoard(Board board, GameState gameState) {
        int rows = board.getRows();
        int columns = board.getColumns();

        char[][] canvas = new char[rows * CELL_HEIGHT + 1][columns * CELL_WIDTH + 1];

        initializeCanvas(canvas);
        drawGrid(canvas, rows, columns);

        for (Vehicle vehicle : board.getVehicles()) {
            drawVehicle(canvas, vehicle);
        }

        if (gameState != null) {
            drawExitMarker(canvas, gameState.getHumanExitSide(),
                    gameState.getHumanExitCoordinate(), rows, columns);

            drawExitMarker(canvas, gameState.getMachineExitSide(),
                    gameState.getMachineExitCoordinate(), rows, columns);
        }

        String output = buildOutput(canvas, rows, columns);

        if (gameState != null) {
            output += "\nArrows indicate exits.\n";
        }

        return output;
    }

    /**
     * Draws the continuous horizontal and vertical grid lines.
     *
     * @param canvas the drawing canvas
     * @param rows the number of board rows
     * @param columns the number of board columns
     */
    private void drawGrid(char[][] canvas, int rows, int columns) {
        int height = rows * CELL_HEIGHT;
        int width = columns * CELL_WIDTH;

        for (int row = 0; row <= height; row += CELL_HEIGHT) {
            for (int column = 0; column <= width; column++) {
                canvas[row][column] = '-';
            }
        }

        for (int column = 0; column <= width; column += CELL_WIDTH) {
            for (int row = 0; row <= height; row++) {
                canvas[row][column] = '|';
            }
        }

        for (int row = 0; row <= height; row += CELL_HEIGHT) {
            for (int column = 0; column <= width; column += CELL_WIDTH) {
                canvas[row][column] = '+';
            }
        }
    }

    /**
     * Draws a directional exit marker on the specified board edge.
     *
     * @param canvas the drawing canvas
     * @param exitSide the side containing the exit
     * @param coordinate the row or column containing the exit
     * @param rows the number of board rows
     * @param columns the number of board columns
     */
    private void drawExitMarker(char[][] canvas, ExitSide exitSide, int coordinate,
                                int rows, int columns) {
        switch (exitSide) {
            case LEFT -> canvas[coordinate * CELL_HEIGHT + 1][0] = '<';
            case RIGHT -> canvas[coordinate * CELL_HEIGHT + 1][columns * CELL_WIDTH] = '>';
            case TOP -> canvas[0][coordinate * CELL_WIDTH + CELL_WIDTH / 2] = '^';
            case BOTTOM -> canvas[rows * CELL_HEIGHT][coordinate * CELL_WIDTH + CELL_WIDTH / 2] = 'v';
        }
    }

    /**
     * Draws a vehicle with solid boundaries across its occupied cells.
     *
     * @param canvas the drawing canvas
     * @param vehicle the vehicle to display
     */
    private void drawVehicle(char[][] canvas, Vehicle vehicle) {
        Position position = vehicle.getPosition();

        int startRow = position.getRow() * CELL_HEIGHT;
        int startColumn = position.getColumn() * CELL_WIDTH;

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            drawHorizontalVehicle(canvas, vehicle, startRow, startColumn);
        } else {
            drawVerticalVehicle(canvas, vehicle, startRow, startColumn);
        }
    }

    /**
     * Draws a horizontal vehicle with solid single-line boundaries.
     *
     * @param canvas the drawing canvas
     * @param vehicle the vehicle to display
     * @param startRow the starting canvas row
     * @param startColumn the starting canvas column
     */
    private void drawHorizontalVehicle(char[][] canvas, Vehicle vehicle, int startRow, int startColumn) {
        int endColumn = startColumn + vehicle.getLength() * CELL_WIDTH;
        int topRow = startRow;
        int bottomRow = startRow + CELL_HEIGHT;
        int centerRow = topRow + 1;

        for (int column = startColumn + 1; column < endColumn; column++) {
            canvas[topRow][column] = '─';
            canvas[bottomRow][column] = '─';
        }

        for (int i = 1; i < vehicle.getLength(); i++) {
            canvas[centerRow][startColumn + i * CELL_WIDTH] = ' ';
        }

        canvas[topRow][startColumn] = '┌';
        canvas[topRow][endColumn] = '┐';
        canvas[bottomRow][startColumn] = '└';
        canvas[bottomRow][endColumn] = '┘';

        int centerColumn = (startColumn + endColumn) / 2;
        String id = vehicle.getId();
        int labelStart = centerColumn - id.length() / 2;

        for (int i = 0; i < id.length(); i++) {
            canvas[centerRow][labelStart + i] = id.charAt(i);
        }
    }

    /**
     * Draws a vertical vehicle with solid single-line boundaries.
     *
     * @param canvas the drawing canvas
     * @param vehicle the vehicle to display
     * @param startRow the starting canvas row
     * @param startColumn the starting canvas column
     */
    private void drawVerticalVehicle(char[][] canvas, Vehicle vehicle, int startRow, int startColumn) {
        int endRow = startRow + vehicle.getLength() * CELL_HEIGHT;
        int leftColumn = startColumn;
        int rightColumn = startColumn + CELL_WIDTH;

        for (int row = startRow + 1; row < endRow; row++) {
            canvas[row][leftColumn] = '│';
            canvas[row][rightColumn] = '│';
        }

        for (int i = 1; i < vehicle.getLength(); i++) {
            int boundaryRow = startRow + i * CELL_HEIGHT;

            for (int column = leftColumn + 1; column < rightColumn; column++) {
                canvas[boundaryRow][column] = ' ';
            }
        }

        canvas[startRow][leftColumn] = '┌';
        canvas[startRow][rightColumn] = '┐';
        canvas[endRow][leftColumn] = '└';
        canvas[endRow][rightColumn] = '┘';

        int centerRow = (startRow + endRow) / 2;
        int centerColumn = (leftColumn + rightColumn) / 2;

        canvas[centerRow][centerColumn] = vehicle.getId().charAt(0);
    }

    /**
     * Adds coordinate labels and converts the canvas into a string.
     *
     * @param canvas the completed drawing canvas
     * @param rows the number of board rows
     * @param columns the number of board columns
     * @return the formatted board
     */
    private String buildOutput(char[][] canvas, int rows, int columns) {
        StringBuilder output = new StringBuilder();

        output.append("      ");

        for (int column = 0; column < columns; column++) {
            output.append(String.format("%-" + CELL_WIDTH + "c", 'a' + column));
        }

        output.append("\n");

        for (int row = 0; row < canvas.length; row++) {
            if (row % CELL_HEIGHT == CELL_HEIGHT / 2) {
                output.append(String.format("%-4d", row / CELL_HEIGHT + 1));
            } else {
                output.append("    ");
            }

            output.append(canvas[row]).append("\n");
        }

        return output.toString();
    }
}
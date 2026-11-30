package rushhour.ui;

import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;

import static org.junit.jupiter.api.Assertions.*;

class BoardPrinterTest {

    private final BoardPrinter boardPrinter = new BoardPrinter();

    @Test
    void shouldDisplayColumnLabelsAsLetters() {
        Board board = new Board(2, 4);

        String result = boardPrinter.render(board);

        assertTrue(result.contains("a    b    c    d"));
    }

    @Test
    void shouldDisplayRowLabelsStartingAtOne() {
        Board board = new Board(3, 2);

        String result = boardPrinter.render(board);

        assertTrue(result.contains("1   "));
        assertTrue(result.contains("2   "));
        assertTrue(result.contains("3   "));
    }

    @Test
    void shouldDisplayHorizontalVehicleInCorrectCells() {
        Board board = new Board(3, 5);
        board.addVehicle(new Vehicle("H", 2, Orientation.HORIZONTAL, new Position(1, 1)));

        String result = boardPrinter.render(board);

        assertTrue(result.contains("┌"));
        assertTrue(result.contains("┐"));
        assertTrue(result.contains("└"));
        assertTrue(result.contains("┘"));
        assertTrue(result.contains("H"));
    }

    @Test
    void shouldDisplayVerticalVehicleInCorrectCells() {
        Board board = new Board(4, 3);
        board.addVehicle(new Vehicle("V", 2, Orientation.VERTICAL, new Position(1, 1)));

        String result = boardPrinter.render(board);

        assertTrue(result.contains("V"));
        assertTrue(result.contains("│"));
        assertTrue(result.contains("┌"));
        assertTrue(result.contains("└"));
    }

    @Test
    void shouldDisplayEmptyCellsAsBlankGridCells() {
        Board board = new Board(2, 3);

        String result = boardPrinter.render(board);

        assertTrue(result.contains("+"));
        assertTrue(result.contains("-"));
        assertTrue(result.contains("|"));
    }

    @Test
    void shouldRejectNullBoard() {
        assertThrows(IllegalArgumentException.class, () -> boardPrinter.render(null));
    }
}
package rushhour.editor;

import org.junit.jupiter.api.Test;
import rushhour.model.Board;
import rushhour.model.Orientation;
import rushhour.model.Position;
import rushhour.model.Vehicle;
import static org.junit.jupiter.api.Assertions.*;

class BoardEditorTest {

    @Test
    void shouldCreateEditorWithValidBoard() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertNotNull(editor);
    }

    @Test
    void shouldRejectNullBoard() {
        assertThrows(IllegalArgumentException.class, () -> new BoardEditor(null));
    }

    @Test
    void shouldReturnTheEditedBoard() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertSame(board, editor.getBoard());
    }

    @Test
    void shouldAddVehicleToBoard() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);
        Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(0, 0));

        editor.addVehicle(vehicle);

        assertEquals(1, board.getVehicleCount());
        assertTrue(board.containsVehicleId("A"));
    }

    @Test
    void shouldRejectInvalidVehicleWhenAdding() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertThrows(IllegalArgumentException.class, () -> editor.addVehicle(null));
    }

    @Test
    void shouldRemoveVehicleFromBoard() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(0, 0)));
        BoardEditor editor = new BoardEditor(board);

        editor.removeVehicle("A");

        assertEquals(0, board.getVehicleCount());
        assertFalse(board.containsVehicleId("A"));
    }

    @Test
    void shouldRejectRemovalOfNonExistingVehicle() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertThrows(IllegalArgumentException.class, () -> editor.removeVehicle("A"));
    }

    @Test
    void shouldUpdateVehiclePosition() {
        Board board = new Board(6, 12);
        board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(0, 0)));
        BoardEditor editor = new BoardEditor(board);

        editor.updateVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 2)));

        assertEquals(1, board.getVehicles().get(0).getPosition().getRow());
        assertEquals(2, board.getVehicles().get(0).getPosition().getColumn());
    }

    @Test
    void shouldRejectUpdateOfNonExistingVehicle() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertThrows(IllegalArgumentException.class, () -> editor.updateVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 2))));
    }

    @Test
    void shouldRejectNullVehicleWhenUpdating() {
        Board board = new Board(6, 12);
        BoardEditor editor = new BoardEditor(board);

        assertThrows(IllegalArgumentException.class, () -> editor.updateVehicle(null));
    }
}
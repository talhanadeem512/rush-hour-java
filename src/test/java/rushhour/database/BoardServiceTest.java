
package rushhour.database;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.*;

import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class BoardServiceTest {

    @TempDir
    Path tempDir;

    private BoardService boardService;

    @BeforeEach
    void setUp() throws SQLException {
        String databasePath = tempDir.resolve("service-test.db").toString();

        DatabaseManager databaseManager =
                new DatabaseManager("jdbc:sqlite:" + databasePath);

        databaseManager.initializeDatabase();

        BoardRepository boardRepository =
                new BoardRepository(databaseManager);

        boardService = new BoardService(boardRepository);
    }

    @Test
    void shouldSaveAndLoadBoard() throws SQLException {
        GameState gameState = createGameState();

        boardService.saveBoard("Service Test", gameState);

        var result = boardService.loadBoard("Service Test");

        assertTrue(result.isPresent());
        assertEquals(6, result.get().getBoard().getRows());
        assertEquals(12, result.get().getBoard().getColumns());
        assertEquals("H", result.get().getHumanHeroID());
        assertEquals("M", result.get().getMachineHeroID());
    }

    @Test
    void shouldDeleteSavedBoard() throws SQLException {
        boardService.saveBoard("Delete Test", createGameState());

        assertTrue(boardService.deleteBoard("Delete Test"));

        assertTrue(boardService.loadBoard("Delete Test").isEmpty());
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentBoard()
            throws SQLException {
        assertFalse(boardService.deleteBoard("Missing Board"));
    }

    @Test
    void shouldRejectNullRepository() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new BoardService(null)
        );
    }

    private GameState createGameState() {
        Board board = new Board(6, 12);

        board.addVehicle(new Vehicle(
                "H", 2, Orientation.HORIZONTAL, new Position(2, 2)
        ));

        board.addVehicle(new Vehicle(
                "M", 2, Orientation.HORIZONTAL, new Position(4, 8)
        ));

        board.addVehicle(new Vehicle(
                "A", 3, Orientation.VERTICAL, new Position(0, 0)
        ));

        return new GameState(
                board,
                "H",
                "M",
                2,
                4,
                ExitSide.RIGHT,
                ExitSide.LEFT
        );
    }

    @Test
    void shouldSaveEditedBoardAndPreserveGameConfiguration() throws SQLException {
        GameState originalState = createGameState();

        Board editedBoard = new Board(6, 12);

        editedBoard.addVehicle(new Vehicle(
                "H", 2, Orientation.HORIZONTAL, new Position(2, 3)
        ));

        editedBoard.addVehicle(new Vehicle(
                "M", 2, Orientation.HORIZONTAL, new Position(4, 8)
        ));

        editedBoard.addVehicle(new Vehicle(
                "A", 3, Orientation.VERTICAL, new Position(0, 0)
        ));

        boardService.saveEditedBoard(
                "Edited Board",
                editedBoard,
                originalState
        );

        GameState savedState = boardService
                .loadBoard("Edited Board")
                .orElseThrow();

        assertEquals(3, savedState.getBoard().getVehicles().stream()
                .filter(vehicle -> vehicle.getId().equals("H"))
                .findFirst()
                .orElseThrow()
                .getPosition()
                .getColumn());

        assertEquals("H", savedState.getHumanHeroID());
        assertEquals("M", savedState.getMachineHeroID());
        assertEquals(2, savedState.getHumanExitCoordinate());
        assertEquals(4, savedState.getMachineExitCoordinate());
        assertEquals(ExitSide.RIGHT, savedState.getHumanExitSide());
        assertEquals(ExitSide.LEFT, savedState.getMachineExitSide());
    }

    @Test
    void shouldRejectEditedBoardWhenHeroVehicleIsMissing() throws SQLException {
        GameState originalState = createGameState();
        Board editedBoard = new Board(6, 12);

        editedBoard.addVehicle(new Vehicle("M", 2, Orientation.HORIZONTAL, new Position(4, 8)));
        editedBoard.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, new Position(0, 0)));

        assertThrows(IllegalArgumentException.class, () -> boardService.saveEditedBoard("Invalid Edited Board", editedBoard, originalState));
        assertTrue(boardService.loadBoard("Invalid Edited Board").isEmpty());
    }

    @Test
    void shouldRejectNullEditedBoard() {
        assertThrows(IllegalArgumentException.class, () -> boardService.saveEditedBoard("Null Board", null, createGameState()));
    }

    @Test
    void shouldRejectNullOriginalGameState() {
        assertThrows(IllegalArgumentException.class, () -> boardService.saveEditedBoard("Null State", new Board(6, 12), null));
    }
}

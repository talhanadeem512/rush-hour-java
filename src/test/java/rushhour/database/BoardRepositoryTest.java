package rushhour.database;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.*;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class BoardRepositoryTest {

    @TempDir
    Path tempDir;

    private DatabaseManager databaseManager;
    private BoardRepository boardRepository;

    @BeforeEach
    void setUp() throws SQLException {
        String databasePath = tempDir.resolve("test.db").toString();

        databaseManager = new DatabaseManager("jdbc:sqlite:" + databasePath);

        databaseManager.initializeDatabase();

        boardRepository = new BoardRepository(databaseManager);
    }

    @Test
    void shouldSaveBoardAndItsVehicles() throws SQLException {
        GameState gameState = createGameState();

        boardRepository.saveBoard("Test Board", gameState);

        try (Connection connection = databaseManager.getConnection()) {

            try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM boards WHERE name = ?")) {

                statement.setString(1, "Test Board");

                try (ResultSet resultSet = statement.executeQuery()) {
                    assertTrue(resultSet.next());

                    assertEquals(6, resultSet.getInt("rows"));
                    assertEquals(12, resultSet.getInt("columns"));
                    assertEquals("H", resultSet.getString("human_hero_id"));
                    assertEquals("M", resultSet.getString("machine_hero_id"));
                    assertEquals(2, resultSet.getInt("human_exit_coordinate"));
                    assertEquals(4, resultSet.getInt("machine_exit_coordinate"));
                    assertEquals("RIGHT", resultSet.getString("human_exit_side"));
                    assertEquals("LEFT", resultSet.getString("machine_exit_side"));
                }
            }

            try (PreparedStatement statement = connection.prepareStatement(
                    """
                    SELECT COUNT(*)
                    FROM vehicles
                    WHERE board_id = (
                        SELECT id FROM boards WHERE name = ?
                    )
                    """)) {

                statement.setString(1, "Test Board");

                try (ResultSet resultSet = statement.executeQuery()) {
                    assertTrue(resultSet.next());
                    assertEquals(3, resultSet.getInt(1));
                }
            }
        }
    }

    @Test
    void shouldRejectDuplicateBoardName() throws SQLException {
        GameState gameState = createGameState();

        boardRepository.saveBoard("Test Board", gameState);

        assertThrows(SQLException.class, () -> boardRepository.saveBoard("Test Board", gameState));
    }

    @Test
    void shouldRejectNullGameState() {
        assertThrows(IllegalArgumentException.class, () -> boardRepository.saveBoard("Test Board", null));
    }

    @Test
    void shouldRejectBlankBoardName() {
        assertThrows(IllegalArgumentException.class, () -> boardRepository.saveBoard(" ", createGameState()));
    }

    private GameState createGameState() {
        Board board = new Board(6, 12);

        board.addVehicle(new Vehicle("H", 2, Orientation.HORIZONTAL, new Position(2, 2)));

        board.addVehicle(new Vehicle("M", 2, Orientation.HORIZONTAL, new Position(4, 8)));

        board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, new Position(0, 0)));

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
    void shouldRetrieveSavedBoardWithAllVehicles() throws SQLException {
        GameState original = createGameState();

        boardRepository.saveBoard("Retrieval Test", original);

        var result = boardRepository.findBoardByName("Retrieval Test");

        assertTrue(result.isPresent());

        GameState retrieved = result.get();

        assertEquals(6, retrieved.getBoard().getRows());
        assertEquals(12, retrieved.getBoard().getColumns());

        assertEquals("H", retrieved.getHumanHeroID());
        assertEquals("M", retrieved.getMachineHeroID());

        assertEquals(2, retrieved.getHumanExitCoordinate());
        assertEquals(4, retrieved.getMachineExitCoordinate());

        assertEquals(ExitSide.RIGHT, retrieved.getHumanExitSide());
        assertEquals(ExitSide.LEFT, retrieved.getMachineExitSide());

        assertEquals(3, retrieved.getBoard().getVehicles().size());

        Vehicle retrievedHumanHero = retrieved.getBoard()
                .getVehicles()
                .stream()
                .filter(vehicle -> vehicle.getId().equals("H"))
                .findFirst()
                .orElseThrow();

        assertEquals(2, retrievedHumanHero.getLength());
        assertEquals(Orientation.HORIZONTAL, retrievedHumanHero.getOrientation());
        assertEquals(2, retrievedHumanHero.getPosition().getRow());
        assertEquals(2, retrievedHumanHero.getPosition().getColumn());
    }

    @Test
    void shouldReturnEmptyWhenBoardDoesNotExist() throws SQLException {
        var result = boardRepository.findBoardByName("Nonexistent Board");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteBoardAndItsVehicles() throws SQLException {
        boardRepository.saveBoard("Deletion Test", createGameState());

        assertTrue(boardRepository.deleteBoard("Deletion Test"));

        assertTrue(
                boardRepository.findBoardByName("Deletion Test").isEmpty()
        );

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM vehicles")) {

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                assertEquals(0, resultSet.getInt(1));
            }
        }

        assertFalse(boardRepository.deleteBoard("Deletion Test"));
    }

    @Test
    void shouldRollbackBoardWhenVehicleInsertionFails() throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             var statement = connection.createStatement()) {

            statement.execute("""
                CREATE TRIGGER reject_vehicle_insert
                BEFORE INSERT ON vehicles
                BEGIN
                    SELECT RAISE(ABORT, 'Vehicle insertion rejected');
                END
                """);
        }

        assertThrows(
                SQLException.class,
                () -> boardRepository.saveBoard(
                        "Rollback Test",
                        createGameState()
                )
        );

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COUNT(*) FROM boards WHERE name = ?")) {

            statement.setString(1, "Rollback Test");

            try (ResultSet resultSet = statement.executeQuery()) {
                assertTrue(resultSet.next());
                assertEquals(0, resultSet.getInt(1));
            }
        }
    }

    @Test
    void shouldRejectVehicleWithNonexistentBoardId() throws SQLException {
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement("""
                 INSERT INTO vehicles (
                     board_id, vehicle_id, length,
                     orientation, row_position, column_position
                 ) VALUES (?, ?, ?, ?, ?, ?)
                 """)) {

            statement.setLong(1, 999);
            statement.setString(2, "X");
            statement.setInt(3, 2);
            statement.setString(4, "HORIZONTAL");
            statement.setInt(5, 0);
            statement.setInt(6, 0);

            assertThrows(SQLException.class, statement::executeUpdate);
        }
    }
}

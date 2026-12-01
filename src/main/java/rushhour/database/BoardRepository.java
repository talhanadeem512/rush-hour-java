package rushhour.database;

import rushhour.model.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository responsible for persisting board configurations in SQLite.
 */
public class BoardRepository {

    private final DatabaseManager databaseManager;

    /**
     * Creates a repository using the specified database manager.
     *
     * @param databaseManager the database manager used for database connections
     * @throws IllegalArgumentException if the database manager is null
     */
    public BoardRepository(DatabaseManager databaseManager) {
        if (databaseManager == null) {
            throw new IllegalArgumentException("Database manager cannot be null.");
        }

        this.databaseManager = databaseManager;
    }

    /**
     * Saves a game board configuration and all its vehicles.
     * The operation is transactional, so partial saves are rolled back.
     *
     * @param name the unique name assigned to the board
     * @param gameState the game state containing the board and exit information
     * @throws IllegalArgumentException if the name or game state is invalid
     * @throws SQLException if the board cannot be saved
     */
    public void saveBoard(String name, GameState gameState) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name cannot be empty.");
        }

        if (gameState == null) {
            throw new IllegalArgumentException("Game state cannot be null.");
        }

        String boardSql = """
                INSERT INTO boards (
                    name, rows, columns,
                    human_hero_id, machine_hero_id,
                    human_exit_coordinate, machine_exit_coordinate,
                    human_exit_side, machine_exit_side
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        String vehicleSql = """
                INSERT INTO vehicles (
                    board_id, vehicle_id, length,
                    orientation, row_position, column_position
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = databaseManager.getConnection()) {
            connection.setAutoCommit(false);

            try {
                long boardId;

                try (PreparedStatement statement =
                             connection.prepareStatement(boardSql)) {

                    Board board = gameState.getBoard();

                    statement.setString(1, name);
                    statement.setInt(2, board.getRows());
                    statement.setInt(3, board.getColumns());
                    statement.setString(4, gameState.getHumanHeroID());
                    statement.setString(5, gameState.getMachineHeroID());
                    statement.setInt(6, gameState.getHumanExitCoordinate());
                    statement.setInt(7, gameState.getMachineExitCoordinate());
                    statement.setString(8, gameState.getHumanExitSide().name());
                    statement.setString(9, gameState.getMachineExitSide().name());

                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     "SELECT last_insert_rowid()")) {
                    try (ResultSet resultSet = statement.executeQuery()) {
                        resultSet.next();
                        boardId = resultSet.getLong(1);
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(vehicleSql)) {

                    for (Vehicle vehicle : gameState.getBoard().getVehicles()) {
                        statement.setLong(1, boardId);
                        statement.setString(2, vehicle.getId());
                        statement.setInt(3, vehicle.getLength());
                        statement.setString(4, vehicle.getOrientation().name());
                        statement.setInt(5, vehicle.getPosition().getRow());
                        statement.setInt(6, vehicle.getPosition().getColumn());

                        statement.addBatch();
                    }

                    statement.executeBatch();
                }

                connection.commit();

            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }
        }
    }

    /**
     * Finds a saved board by its name and reconstructs its game state.
     *
     * @param name the name of the board to retrieve
     * @return an Optional containing the game state if found, or empty otherwise
     * @throws IllegalArgumentException if the board name is null or blank
     * @throws SQLException if a database operation fails
     */
    public Optional<GameState> findBoardByName(String name) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name cannot be empty.");
        }

        String boardSql = """
            SELECT * FROM boards WHERE name = ?
            """;

        String vehicleSql = """
            SELECT * FROM vehicles WHERE board_id = ?
            """;

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement boardStatement =
                     connection.prepareStatement(boardSql)) {

            boardStatement.setString(1, name);

            try (ResultSet boardResult = boardStatement.executeQuery()) {

                if (!boardResult.next()) {
                    return Optional.empty();
                }

                long boardId = boardResult.getLong("id");

                Board board = new Board(
                        boardResult.getInt("rows"),
                        boardResult.getInt("columns")
                );

                String humanHeroId = boardResult.getString("human_hero_id");
                String machineHeroId = boardResult.getString("machine_hero_id");

                int humanExitCoordinate =
                        boardResult.getInt("human_exit_coordinate");

                int machineExitCoordinate =
                        boardResult.getInt("machine_exit_coordinate");

                ExitSide humanExitSide =
                        ExitSide.valueOf(boardResult.getString("human_exit_side"));

                ExitSide machineExitSide =
                        ExitSide.valueOf(boardResult.getString("machine_exit_side"));

                try (PreparedStatement vehicleStatement =
                             connection.prepareStatement(vehicleSql)) {

                    vehicleStatement.setLong(1, boardId);

                    try (ResultSet vehicleResult =
                                 vehicleStatement.executeQuery()) {

                        while (vehicleResult.next()) {
                            Vehicle vehicle = new Vehicle(
                                    vehicleResult.getString("vehicle_id"),
                                    vehicleResult.getInt("length"),
                                    Orientation.valueOf(
                                            vehicleResult.getString("orientation")
                                    ),
                                    new Position(
                                            vehicleResult.getInt("row_position"),
                                            vehicleResult.getInt("column_position")
                                    )
                            );

                            board.addVehicle(vehicle);
                        }
                    }
                }

                GameState gameState = new GameState(
                        board,
                        humanHeroId,
                        machineHeroId,
                        humanExitCoordinate,
                        machineExitCoordinate,
                        humanExitSide,
                        machineExitSide
                );

                return Optional.of(gameState);
            }
        }
    }

    /**
     * Retrieves the names of all saved boards.
     *
     * @return a list containing the names of saved boards
     * @throws SQLException if a database operation fails
     */
    public List<String> findAllBoardNames() throws SQLException {
        List<String> boardNames = new ArrayList<>();
        String sql = "SELECT name FROM boards ORDER BY name";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                boardNames.add(resultSet.getString("name"));
            }
        }

        return boardNames;
    }

    /**
     * Deletes a saved board by its name.
     * Its associated vehicles are deleted automatically through the foreign key.
     *
     * @param name the name of the board to delete
     * @return true if a board was deleted, false if it did not exist
     * @throws IllegalArgumentException if the board name is null or blank
     * @throws SQLException if a database operation fails
     */
    public boolean deleteBoard(String name) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Board name cannot be empty.");
        }

        String sql = "DELETE FROM boards WHERE name = ?";

        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            return statement.executeUpdate() > 0;
        }
    }

}

package rushhour.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages SQLite database connections and initializes the database schema.
 */
public class DatabaseManager {
    private final String jdbcUrl;

    /**
     * Creates a database manager using the default database file.
     */
    public DatabaseManager() {
        this("jdbc:sqlite:rushhour.db");
    }

    /**
     * Creates a database manager using the JDBC URL.
     *
     * @param jdbcUrl the SQLite database JDBC URL
     */
    public DatabaseManager(String jdbcUrl) {
        if(jdbcUrl == null || jdbcUrl.isBlank()) {
            throw new IllegalArgumentException("Database URL cannot be empty.");
        }

        this.jdbcUrl = jdbcUrl;
    }

    /**
     * Opens a connection to the SQLite database.
     *
     * @return an active database connection
     * @throws SQLException if the connection cannot be established
     */
    public Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(jdbcUrl);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }

        return connection;
    }

    /**
     * Creates the database tables if they do not already exist.
     *
     * @throws SQLException if database initialization fails
     */
    public void initializeDatabase() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS boards (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL UNIQUE,
                        rows INTEGER NOT NULL CHECK (rows > 0),
                        columns INTEGER NOT NULL CHECK (columns > 0),
                        human_hero_id TEXT NOT NULL,
                        machine_hero_id TEXT NOT NULL,
                        human_exit_coordinate INTEGER NOT NULL,
                        machine_exit_coordinate INTEGER NOT NULL,
                        human_exit_side TEXT NOT NULL
                            CHECK (human_exit_side IN ('LEFT', 'RIGHT', 'TOP', 'BOTTOM')),
                        machine_exit_side TEXT NOT NULL
                            CHECK (machine_exit_side IN ('LEFT', 'RIGHT', 'TOP', 'BOTTOM'))
                    )
                    """);

            statement.execute("""
                    CREATE TABLE IF NOT EXISTS vehicles (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        board_id INTEGER NOT NULL,
                        vehicle_id TEXT NOT NULL,
                        length INTEGER NOT NULL CHECK (length BETWEEN 2 AND 3),
                        orientation TEXT NOT NULL
                            CHECK (orientation IN ('HORIZONTAL', 'VERTICAL')),
                        row_position INTEGER NOT NULL CHECK (row_position >= 0),
                        column_position INTEGER NOT NULL CHECK (column_position >= 0),
                        FOREIGN KEY (board_id)
                            REFERENCES boards(id)
                            ON DELETE CASCADE,
                        UNIQUE (board_id, vehicle_id)
                    )
                    """);
        }
    }
}

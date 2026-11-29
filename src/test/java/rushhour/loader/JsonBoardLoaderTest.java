package rushhour.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.GameState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class JsonBoardLoaderTest {

    @TempDir
    Path tempDir;

    private final JsonBoardLoader loader = new JsonBoardLoader();

    private Path createJsonFile(String content) throws IOException {
        Path path = tempDir.resolve("test-board.json");
        Files.writeString(path, content);
        return path;
    }

    private String validJson() {
        return """
                {
                  "rows": 6,
                  "columns": 6,
                  "heroes": {
                    "human": "H",
                    "machine": "M"
                  },
                  "exits": {
                    "human": {
                      "side": "RIGHT",
                      "coordinate": 2
                    },
                    "machine": {
                      "side": "RIGHT",
                      "coordinate": 4
                    }
                  },
                  "vehicles": [
                    {
                      "id": "H",
                      "orientation": "HORIZONTAL",
                      "length": 2,
                      "row": 2,
                      "column": 1
                    },
                    {
                      "id": "M",
                      "orientation": "HORIZONTAL",
                      "length": 2,
                      "row": 4,
                      "column": 1
                    }
                  ]
                }
                """;
    }

    @Test
    void shouldLoadBoardFromJsonFile() throws IOException {
        Path path = createJsonFile(validJson());
        GameState gameState = loader.load(path);

        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(6, gameState.getBoard().getColumns());
        assertEquals(2, gameState.getBoard().getVehicles().size());
    }

    @Test
    void shouldRejectNullPath() {
        assertThrows(IllegalArgumentException.class, () -> loader.load(null));
    }

    @Test
    void shouldThrowIOExceptionWhenFileDoesNotExist() {
        Path path = tempDir.resolve("missing.json");
        assertThrows(IOException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidJson() throws IOException {
        Path path = createJsonFile("{ invalid json }");
        assertThrows(IOException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectNonObjectJsonRoot() throws IOException {
        Path path = createJsonFile("[]");
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingRows() throws IOException {
        String json = validJson().replace("\"rows\": 6,", "");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingColumns() throws IOException {
        String json = validJson().replace("\"columns\": 6,", "");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectNonPositiveBoardDimensions() throws IOException {
        String json = validJson().replace("\"rows\": 6,", "\"rows\": 0,");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingHeroConfiguration() throws IOException {
        String json = validJson().replace(
                """
                  "heroes": {
                    "human": "H",
                    "machine": "M"
                  },
                """,
                ""
        );
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectDuplicateHeroIds() throws IOException {
        String json = validJson().replace("\"machine\": \"M\"", "\"machine\": \"H\"");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingExitConfiguration() throws IOException {
        String json = validJson().replace(
                """
                    "human": {
                      "side": "RIGHT",
                      "coordinate": 2
                    },
                """,
                ""
        );
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidExitSide() throws IOException {
        String json = validJson().replace("\"side\": \"RIGHT\"", "\"side\": \"INVALID\"");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectNegativeExitCoordinate() throws IOException {
        String json = validJson().replace("\"coordinate\": 2", "\"coordinate\": -1");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingVehicles() throws IOException {
        String json = validJson().replaceFirst("(?s),\\s*\"vehicles\"\\s*:\\s*\\[.*?\\]\\s*(?=\\s*})", "");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectEmptyVehicleArray() throws IOException {
        String json = validJson().replaceFirst("(?s)\"vehicles\"\\s*:\\s*\\[.*?\\]", "\"vehicles\": []");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidVehicleOrientation() throws IOException {
        String json = validJson().replace("\"orientation\": \"HORIZONTAL\"", "\"orientation\": \"DIAGONAL\"");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidVehicleLength() throws IOException {
        String json = validJson().replace("\"length\": 2", "\"length\": 4");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectVehicleOutsideBoard() throws IOException {
        String json = validJson().replace("\"column\": 1", "\"column\": 5");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectOverlappingVehicles() throws IOException {
        String json = validJson().replace("\"row\": 4", "\"row\": 2");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectDuplicateVehicleIds() throws IOException {
        String json = validJson().replace("\"id\": \"M\"", "\"id\": \"H\"");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectFractionalIntegerValues() throws IOException {
        String json = validJson().replace("\"rows\": 6", "\"rows\": 6.5");
        Path path = createJsonFile(json);
        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }
}

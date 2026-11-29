package rushhour.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.GameState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class BoardLoaderTest {

    @TempDir
    Path tempDir;
    private final BoardLoader loader = new BoardLoader();
    private Path createFile(String fileName, String content) throws IOException {
        Path path = tempDir.resolve(fileName);
        Files.writeString(path, content);
        return path;
    }

    private String validTextBoard(){
        return """
               rows=6
               columns=6

               humanHeroId=H
               machineHeroId=M

               humanExit=RIGHT,2
               machineExit=RIGHT,4

               vehicle=H,HORIZONTAL,2,2,1
               vehicle=M,HORIZONTAL,2,4,1
               """;
    }

    private String validXmlBoard() {
        return """
                <?xml version="1.0" encoding="UTF-8"?>
                <board rows="6" columns="6">
                    <heroes human="H" machine="M"/>
                    <exits>
                        <exit player="human" side="RIGHT" coordinate="2"/>
                        <exit player="machine" side="RIGHT" coordinate="4"/>
                    </exits>
                    <vehicles>
                        <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                        <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                    </vehicles>
                </board>
                """;
    }

    private String validJsonBoard() {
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
    void shouldLoadTextBoard() throws IOException {
        Path path = createFile("board.txt", validTextBoard());
        GameState gameState = loader.load(path);

        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(6, gameState.getBoard().getColumns());
        assertEquals(2, gameState.getBoard().getVehicles().size());
    }

    @Test
    void shouldLoadXmlBoard() throws IOException {
        Path path = createFile("board.xml", validXmlBoard());
        GameState gameState = loader.load(path);

        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(6, gameState.getBoard().getColumns());
        assertEquals(2, gameState.getBoard().getVehicles().size());
    }

    @Test
    void shouldLoadJsonBoard() throws IOException {
        Path path = createFile("board.json", validJsonBoard());
        GameState gameState = loader.load(path);

        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(6, gameState.getBoard().getColumns());
        assertEquals(2, gameState.getBoard().getVehicles().size());
    }

    @Test
    void shouldAcceptUppercaseFileExtension() throws IOException {
        Path path = createFile("board.JSON", validJsonBoard());

        GameState gameState = loader.load(path);

        assertNotNull(gameState);
    }

    @Test
    void shouldRejectNullPath() {
        assertThrows(IllegalArgumentException.class, () -> loader.load(null));
    }

    @Test
    void shouldRejectUnsupportedFileExtension() throws IOException {
        Path path = createFile("board.csv", "some content");

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldThrowIOExceptionWhenSupportedFileDoesNotExist() {
        Path path = tempDir.resolve("missing.json");

        assertThrows(IOException.class, () -> loader.load(path));
    }
}
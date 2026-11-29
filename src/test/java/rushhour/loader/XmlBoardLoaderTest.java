package rushhour.loader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rushhour.model.GameState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

public class XmlBoardLoaderTest {

    @TempDir
    Path tempDir;

    private final XmlBoardLoader loader = new XmlBoardLoader();

    @Test
    void shouldLoadBoardFromXmlFile() throws IOException {
        String xml = """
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

        Path path = tempDir.resolve("valid-board.xml");
        Files.writeString(path, xml);

        GameState gameState = loader.load(path);

        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(6, gameState.getBoard().getColumns());
        assertEquals(2, gameState.getBoard().getVehicleCount());
    }

    @Test
    void shouldRejectNullPath() {
        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(null)
        );
    }

    @Test
    void shouldThrowIOExceptionWhenFileDoesNotExist() {
        Path path = tempDir.resolve("missing-board.xml");

        assertThrows(
                IOException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectInvalidXml() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M">
            </board>
            """;

        Path path = tempDir.resolve("invalid-board.xml");
        Files.writeString(path, xml);

        assertThrows(
                IOException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectInvalidBoardDimensions() throws IOException {
        String xml = """
            <board rows="0" columns="6">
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

        Path path = tempDir.resolve("invalid-dimensions.xml");
        Files.writeString(path, xml);

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectMissingBoardDimensions() throws IOException {
        String xml = """
            <board columns="6">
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

        Path path = tempDir.resolve("missing-dimensions.xml");
        Files.writeString(path, xml);

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectMissingHeroConfiguration() throws IOException {
        String xml = """
            <board rows="6" columns="6">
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

        Path path = tempDir.resolve("missing-heroes.xml");
        Files.writeString(path, xml);

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectDuplicateHeroIds() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="H"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("duplicate-heroes.xml");
        Files.writeString(path, xml);

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(path)
        );
    }

    @Test
    void shouldRejectMissingHumanExit() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("missing-human-exit.xml");
        Files.writeString(path, xml);

        assertThrows(
                IllegalArgumentException.class,
                () -> loader.load(path)
        );
    }


    @Test
    void shouldRejectMissingMachineExit() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("missing-machine-exit.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectDuplicateHumanExit() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="human" side="LEFT" coordinate="3"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("duplicate-human-exit.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidExitSide() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="INVALID" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("invalid-exit-side.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectNegativeExitCoordinate() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="-1"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("negative-exit-coordinate.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidVehicleOrientation() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="DIAGONAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("invalid-orientation.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectInvalidVehicleLength() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="4" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("invalid-length.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectVehicleOutsideBoard() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="5"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("vehicle-outside-board.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectOverlappingVehicles() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="M" orientation="HORIZONTAL" length="2" row="2" column="2"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("overlapping-vehicles.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectDuplicateVehicleIds() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="2" column="1"/>
                    <vehicle id="H" orientation="HORIZONTAL" length="2" row="4" column="1"/>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("duplicate-vehicle-ids.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

    @Test
    void shouldRejectMissingVehicles() throws IOException {
        String xml = """
            <board rows="6" columns="6">
                <heroes human="H" machine="M"/>
                <exits>
                    <exit player="human" side="RIGHT" coordinate="2"/>
                    <exit player="machine" side="RIGHT" coordinate="4"/>
                </exits>
                <vehicles>
                </vehicles>
            </board>
            """;

        Path path = tempDir.resolve("missing-vehicles.xml");
        Files.writeString(path, xml);

        assertThrows(IllegalArgumentException.class, () -> loader.load(path));
    }

}

package rushhour.loader;

import rushhour.model.GameState;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Loads board configurations from TXT, XML, or JSON files.
 */
public class BoardLoader {

    private final TextBoardLoader textBoardLoader;
    private final XmlBoardLoader xmlBoardLoader;
    private final JsonBoardLoader jsonBoardLoader;

    /**
     * Creates a board loader with all supported format loaders.
     */
    public BoardLoader() {
        this.textBoardLoader = new TextBoardLoader();
        this.xmlBoardLoader = new XmlBoardLoader();
        this.jsonBoardLoader = new JsonBoardLoader();
    }

    /**
     * Loads a board configuration based on the file extension.
     *
     * @param path path to the board configuration file
     * @return loaded game state
     * @throws IllegalArgumentException if the path is null or the file format is unsupported
     * @throws IOException if the file cannot be read or parsed
     */
    public GameState load(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null.");
        }

        String fileName = path.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".txt")) {
            return textBoardLoader.load(path);
        }

        if (fileName.endsWith(".xml")) {
            return xmlBoardLoader.load(path);
        }

        if (fileName.endsWith(".json")) {
            return jsonBoardLoader.load(path);
        }

        throw new IllegalArgumentException(
                "Unsupported board file format: " + fileName
        );
    }
}

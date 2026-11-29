package rushhour.loader;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import rushhour.model.*;

/**
 * Loads the Rush Hour board configuration from an XML file.
 */
public class XmlBoardLoader {

    /**
     * Creates an XML board loader.
     */
    public XmlBoardLoader() {
    }

    /**
     * Loads and parses the XML document from the given file.
     *
     * @param path path to the XML file
     * @return parsed XML document
     * @throws IllegalArgumentException if the path is null
     * @throws IOException if the file cannot be read or contains invalid XML
     */
    private Document parseDocument(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null.");
        }

        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IOException("XML file does not exist: " + path);
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();

            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
            factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);

            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            DocumentBuilder builder = factory.newDocumentBuilder();

            Document document = builder.parse(path.toFile());
            document.getDocumentElement().normalize();

            return document;

        } catch (javax.xml.parsers.ParserConfigurationException | org.xml.sax.SAXException exception) {
            throw new IOException("Could not parse XML file: " + path, exception);
        }
    }

    /**
     * Gets a required attribute from an XML element.
     *
     * @param element XML element containing the attribute
     * @param attributeName name of the required attribute
     * @return trimmed attribute value
     * @throws IllegalArgumentException if the element is null or the attribute is missing or empty
     */
    private String getRequiredAttribute(Element element, String attributeName) {
        if (element == null) {
            throw new IllegalArgumentException("XML element cannot be null.");
        }

        String value = element.getAttribute(attributeName).trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing or empty XML attribute: " + attributeName);
        }

        return value;
    }

    /**
     * Gets a required integer attribute from an XML element.
     *
     * @param element XML element containing the attribute
     * @param attributeName name of the required attribute
     * @return parsed integer value
     * @throws IllegalArgumentException if the attribute is missing, empty, or not a valid integer
     */
    private int getRequiredIntAttribute(Element element, String attributeName) {
        String value = getRequiredAttribute(element, attributeName);

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("XML attribute must be an integer: " + attributeName, exception);
        }
    }

    /**
     * Creates a board using the dimensions specified in the XML root element.
     *
     * @param root XML root element
     * @return newly created board
     * @throws IllegalArgumentException if the root element is invalid or dimensions are not positive
     */
    private Board createBoard(Element root) {
        if (root == null || !root.getTagName().equals("board")) {
            throw new IllegalArgumentException("Invalid XML root element. Expected 'board'.");
        }

        int rows = getRequiredIntAttribute(root, "rows");
        int columns = getRequiredIntAttribute(root, "columns");

        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive.");
        }

        return new Board(rows, columns);
    }

    /**
     * Reads the human and machine hero IDs from the XML document.
     *
     * @param document parsed XML document
     * @return array containing the human hero ID at index 0 and machine hero ID at index 1
     * @throws IllegalArgumentException if the heroes element is missing or its attributes are invalid
     */
    private String[] readHeroIds(Document document) {
        NodeList heroesNodes = document.getElementsByTagName("heroes");

        if (heroesNodes.getLength() != 1) {
            throw new IllegalArgumentException("XML must contain exactly one heroes element.");
        }

        Element heroesElement = (Element) heroesNodes.item(0);

        String humanHeroId = getRequiredAttribute(heroesElement, "human");
        String machineHeroId = getRequiredAttribute(heroesElement, "machine");

        if (humanHeroId.equals(machineHeroId)) {
            throw new IllegalArgumentException("Human and machine hero IDs must be different.");
        }

        return new String[]{humanHeroId, machineHeroId};
    }

    /**
     * Finds the exit element assigned to the specified player.
     *
     * @param document parsed XML document
     * @param player player whose exit should be found
     * @return matching exit XML element
     * @throws IllegalArgumentException if the exit configuration is missing or duplicated
     */
    private Element findPlayerExit(Document document, String player) {
        NodeList exitNodes = document.getElementsByTagName("exit");

        Element matchingExit = null;

        for (int i = 0; i < exitNodes.getLength(); i++) {
            Element exitElement = (Element) exitNodes.item(i);

            String exitPlayer = getRequiredAttribute(exitElement, "player");

            if (exitPlayer.equalsIgnoreCase(player)) {
                if (matchingExit != null) {
                    throw new IllegalArgumentException("Duplicate exit configuration for player: " + player);
                }

                matchingExit = exitElement;
            }
        }

        if (matchingExit == null) {
            throw new IllegalArgumentException("Missing exit configuration for player: " + player);
        }

        return matchingExit;
    }

    /**
     * Reads the exit side and coordinate from an exit XML element.
     *
     * @param exitElement XML element containing the exit configuration
     * @return array containing the exit side at index 0 and coordinate at index 1
     * @throws IllegalArgumentException if the exit side or coordinate is invalid
     */
    private Object[] readExitConfiguration(Element exitElement) {
        String sideValue = getRequiredAttribute(exitElement, "side");

        ExitSide exitSide;

        try {
            exitSide = ExitSide.valueOf(sideValue.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid exit side: " + sideValue, exception);
        }

        int coordinate = getRequiredIntAttribute(exitElement, "coordinate");

        if (coordinate < 0) {
            throw new IllegalArgumentException("Exit coordinate cannot be negative.");
        }

        return new Object[]{exitSide, coordinate};
    }

    /**
     * Reads all vehicle configurations from the XML document and adds them to the board.
     *
     * @param document parsed XML document
     * @param board board to which the vehicles will be added
     * @throws IllegalArgumentException if the vehicle configuration is invalid
     */
    private void readVehicles(Document document, Board board) {
        NodeList vehicleNodes = document.getElementsByTagName("vehicle");

        if (vehicleNodes.getLength() == 0) {
            throw new IllegalArgumentException("XML must contain at least one vehicle.");
        }

        for (int i = 0; i < vehicleNodes.getLength(); i++) {
            Element vehicleElement = (Element) vehicleNodes.item(i);

            String id = getRequiredAttribute(vehicleElement, "id");
            String orientationValue = getRequiredAttribute(vehicleElement, "orientation");

            Orientation orientation;

            try {
                orientation = Orientation.valueOf(orientationValue.toUpperCase());
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Invalid vehicle orientation: " + orientationValue, exception);
            }

            int length = getRequiredIntAttribute(vehicleElement, "length");
            int row = getRequiredIntAttribute(vehicleElement, "row");
            int column = getRequiredIntAttribute(vehicleElement, "column");

            Vehicle vehicle = new Vehicle(
                    id,
                    length,
                    orientation,
                    new Position(row, column)
            );

            board.addVehicle(vehicle);
        }
    }

    /**
     * Loads a complete game state from an XML file.
     *
     * @param path path to the XML file
     * @return loaded game state
     * @throws IllegalArgumentException if the XML configuration is invalid
     * @throws IOException if the file cannot be read or parsed
     */
    public GameState load(Path path) throws IOException {
        Document document = parseDocument(path);

        Element root = document.getDocumentElement();

        Board board = createBoard(root);

        String[] heroIds = readHeroIds(document);

        Element humanExitElement = findPlayerExit(document, "human");
        Element machineExitElement = findPlayerExit(document, "machine");

        Object[] humanExit = readExitConfiguration(humanExitElement);
        Object[] machineExit = readExitConfiguration(machineExitElement);

        readVehicles(document, board);

        return new GameState(
                board,
                heroIds[0],
                heroIds[1],
                (int) humanExit[1],
                (int) machineExit[1],
                (ExitSide) humanExit[0],
                (ExitSide) machineExit[0]
        );
    }
}

package rushhour.loader;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import rushhour.model.*;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads a Rush Hour board configuration from a JSON file.
 */
public class JsonBoardLoader {

    /**
     * Creates a JSON board loader.
     */
    public JsonBoardLoader() {
    }

    /**
     * Parses a JSON file.
     *
     * @param path path to the JSON file
     * @return parsed JSON root object
     * @throws IllegalArgumentException if the path is null
     * @throws IOException if the file cannot be read or contains invalid JSON
     */
    private JsonObject parseDocument(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("Path cannot be null.");
        }

        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            throw new IOException("JSON file does not exist: " + path);
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            JsonElement element = JsonParser.parseReader(reader);

            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("JSON root must be an object.");
            }

            return element.getAsJsonObject();

        } catch (JsonParseException exception) {
            throw new IOException("Could not parse JSON file: " + path, exception);
        }
    }

    /**
     * Gets a required object from a JSON object.
     *
     * @param object JSON object containing the required object
     * @param name name of the required object
     * @return required JSON object
     * @throws IllegalArgumentException if the object is missing or invalid
     */
    private JsonObject getRequiredObject(JsonObject object, String name) {
        if (object == null || !object.has(name) || !object.get(name).isJsonObject()) {
            throw new IllegalArgumentException("Missing or invalid JSON object: " + name);
        }

        return object.getAsJsonObject(name);
    }

    /**
     * Gets a required array from a JSON object.
     *
     * @param object JSON object containing the required array
     * @param name name of the required array
     * @return required JSON array
     * @throws IllegalArgumentException if the array is missing or invalid
     */
    private JsonArray getRequiredArray(JsonObject object, String name) {
        if (object == null || !object.has(name) || !object.get(name).isJsonArray()) {
            throw new IllegalArgumentException("Missing or invalid JSON array: " + name);
        }

        return object.getAsJsonArray(name);
    }

    /**
     * Gets a required string from a JSON object.
     *
     * @param object JSON object containing the required string
     * @param name name of the required string
     * @return trimmed string value
     * @throws IllegalArgumentException if the string is missing or empty
     */
    private String getRequiredString(JsonObject object, String name) {
        if (object == null || !object.has(name)) {
            throw new IllegalArgumentException("Missing JSON value: " + name);
        }

        JsonElement element = object.get(name);

        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("JSON value must be a string: " + name);
        }

        String value = element.getAsString().trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException("JSON string cannot be empty: " + name);
        }

        return value;
    }

    /**
     * Gets a required integer from a JSON object.
     *
     * @param object JSON object containing the required integer
     * @param name name of the required integer
     * @return integer value
     * @throws IllegalArgumentException if the value is missing or invalid
     */
    private int getRequiredInt(JsonObject object, String name) {
        if (object == null || !object.has(name)) {
            throw new IllegalArgumentException("Missing JSON value: " + name);
        }

        JsonElement element = object.get(name);

        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException("JSON value must be an integer: " + name);
        }

        try {
            return element.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("JSON value must be a valid integer: " + name, exception);
        }
    }

    /**
     * Creates a board using the dimensions in the JSON configuration.
     *
     * @param root JSON root object
     * @return newly created board
     * @throws IllegalArgumentException if the dimensions are invalid
     */
    private Board createBoard(JsonObject root) {
        int rows = getRequiredInt(root, "rows");
        int columns = getRequiredInt(root, "columns");

        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive.");
        }

        return new Board(rows, columns);
    }

    /**
     * Reads the human and machine hero IDs.
     *
     * @param root JSON root object
     * @return array containing the human hero ID at index 0
     * and machine hero ID at index 1
     * @throws IllegalArgumentException if the hero configuration is invalid
     */
    private String[] readHeroIds(JsonObject root) {
        JsonObject heroes = getRequiredObject(root, "heroes");

        String humanHeroId = getRequiredString(heroes, "human");
        String machineHeroId = getRequiredString(heroes, "machine");

        if (humanHeroId.equals(machineHeroId)) {
            throw new IllegalArgumentException("Human and machine hero IDs must be different.");
        }

        return new String[]{humanHeroId, machineHeroId};
    }

    /**
     * Reads an exit configuration.
     *
     * @param exits JSON object containing the exit configuration
     * @param player player whose exit is being read
     * @return array containing the exit side at index 0
     * and coordinate at index 1
     * @throws IllegalArgumentException if the exit configuration is invalid
     */
    private Object[] readExitConfiguration(JsonObject exits, String player) {
        JsonObject exit = getRequiredObject(exits, player);

        String sideValue = getRequiredString(exit, "side");

        ExitSide exitSide;

        try {
            exitSide = ExitSide.valueOf(sideValue.toUpperCase());
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Invalid exit side: " + sideValue, exception);
        }

        int coordinate = getRequiredInt(exit, "coordinate");

        if (coordinate < 0) {
            throw new IllegalArgumentException("Exit coordinate cannot be negative.");
        }

        return new Object[]{exitSide, coordinate};
    }

    /**
     * Reads all vehicle configurations and adds them to the board.
     *
     * @param root JSON root object
     * @param board board to which vehicles will be added
     * @throws IllegalArgumentException if a vehicle configuration is invalid
     */
    private void readVehicles(JsonObject root, Board board) {
        JsonArray vehicles = getRequiredArray(root, "vehicles");

        if (vehicles.isEmpty()) {
            throw new IllegalArgumentException("JSON must contain at least one vehicle.");
        }

        for (JsonElement element : vehicles) {
            if (!element.isJsonObject()) {
                throw new IllegalArgumentException("Each vehicle must be a JSON object.");
            }

            JsonObject vehicleObject = element.getAsJsonObject();

            String id = getRequiredString(vehicleObject, "id");
            String orientationValue = getRequiredString(vehicleObject, "orientation");

            Orientation orientation;

            try {
                orientation = Orientation.valueOf(orientationValue.toUpperCase()
                );
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException("Invalid vehicle orientation: " + orientationValue, exception);
            }

            int length = getRequiredInt(vehicleObject, "length");
            int row = getRequiredInt(vehicleObject, "row");
            int column = getRequiredInt(vehicleObject, "column");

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
     * Loads a complete game state from a JSON file.
     *
     * @param path path to the JSON file
     * @return loaded game state
     * @throws IllegalArgumentException if the JSON configuration is invalid
     * @throws IOException if the file cannot be read or parsed
     */
    public GameState load(Path path) throws IOException {
        JsonObject root = parseDocument(path);

        Board board = createBoard(root);

        String[] heroIds = readHeroIds(root);

        JsonObject exits = getRequiredObject(root, "exits");

        Object[] humanExit = readExitConfiguration(exits, "human");
        Object[] machineExit = readExitConfiguration(exits, "machine");

        readVehicles(root, board);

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

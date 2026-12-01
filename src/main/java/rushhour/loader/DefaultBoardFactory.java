package rushhour.loader;

import rushhour.model.*;

/**
 * Creates the hardcoded default RushHour board configuration.
 */
public class DefaultBoardFactory {

    /**
     * Creates the default game state with the predefined vehicles and exits.
     *
     * @return default game state
     */
    public GameState createDefaultGameState(){
        Board board = new Board(6, 12);

        board.addVehicle(new Vehicle("H", 2, Orientation.HORIZONTAL, new Position(2, 1)));
        board.addVehicle(new Vehicle("M", 2, Orientation.HORIZONTAL, new Position(4, 1)));
        board.addVehicle(new Vehicle("A", 3, Orientation.VERTICAL, new Position(0, 0)));
        board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(0, 3)));

        return new GameState(board, "H", "M", 2, 4, ExitSide.RIGHT, ExitSide.LEFT);
    }
}

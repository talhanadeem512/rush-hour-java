package rushhour.editor;

import rushhour.model.Board;
import rushhour.model.Vehicle;

/**
 * Provides editing operations for the RushHour Game board.
 */
public class BoardEditor {

    private final Board board;

    /**
     * Creates a board editor for the specified board.
     *
     * @param board the board to edit.
     * @throws IllegalArgumentException if the board is null.
     */
    public BoardEditor(Board board) {
        if(board == null){
            throw new IllegalArgumentException("Board cannot be null!");
        }

        this.board = board;
    }

    /**
     * Adds a vehicle to the board.
     *
     * @param vehicle the vehicle to add
     * @throws IllegalArgumentException if the vehicle is invalid or cannot be added
     */
    public void addVehicle(Vehicle vehicle) {
        board.addVehicle(vehicle);
    }

    /**
     * Removes a  vehicle from the board using its ID.
     *
     * @param vehicleId the ID of the vehicle to remove.
     * @throws IllegalArgumentException if the ID is invalid or the vehilce does not exist.
     */
    public void removeVehicle(String vehicleId){
        board.removeVehicleById(vehicleId);
    }

    /**
     * Updates the position of an existing vehicle.
     *
     * @param vehicle the vehicle containing the updates position.
     * @throws IllegalArgumentException if the vehicle cannot be updated.
     */
    public void updateVehicle(Vehicle vehicle){
        board.updateVehicle(vehicle);
    }

    /**
     * Returns the board being edited.
     *
     * @return the edited board.
     */
    public Board getBoard(){
        return board;
    }
}

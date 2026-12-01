package rushhour.database;

import rushhour.model.GameState;
import rushhour.model.Board;
import java.sql.SQLException;
import java.util.Optional;
import java.util.List;

/**
 * Provides application-level services for saving and managing board configurations.
 */
public class BoardService {

    private final BoardRepository boardRepository;

    /**
     * Creates a board service using the specified repository.
     *
     * @param boardRepository the repository used for board persistence
     * @throws IllegalArgumentException if the repository is null
     */
    public BoardService(BoardRepository boardRepository) {
        if (boardRepository == null) {
            throw new IllegalArgumentException(
                    "Board repository cannot be null."
            );
        }

        this.boardRepository = boardRepository;
    }

    /**
     * Saves a game state under the specified board name.
     *
     * @param name the name assigned to the board
     * @param gameState the game state to save
     * @throws IllegalArgumentException if the name or game state is invalid
     * @throws SQLException if saving fails
     */
    public void saveBoard(String name, GameState gameState) throws SQLException {
        boardRepository.saveBoard(name, gameState);
    }

    /**
     * Retrieves a saved game state by board name.
     *
     * @param name the name of the board to retrieve
     * @return an Optional containing the game state if found
     * @throws IllegalArgumentException if the name is invalid
     * @throws SQLException if retrieval fails
     */
    public Optional<GameState> loadBoard(String name) throws SQLException {
        return boardRepository.findBoardByName(name);
    }

    /**
     * Retrieves the names of all saved boards.
     *
     * @return a list of saved board names
     * @throws SQLException if retrieval fails
     */
    public List<String> getAllBoardNames() throws SQLException {
        return boardRepository.findAllBoardNames();
    }

    /**
     * Deletes a saved board by name.
     *
     * @param name the name of the board to delete
     * @return true if the board was deleted, false if it did not exist
     * @throws IllegalArgumentException if the name is invalid
     * @throws SQLException if deletion fails
     */
    public boolean deleteBoard(String name) throws SQLException {
        return boardRepository.deleteBoard(name);
    }

    /**
     * Saves an edited board while preserving the original game configuration.
     *
     * @param name the name assigned to the board
     * @param editedBoard the edited board
     * @param originalState the original game configuration
     * @throws IllegalArgumentException if an argument is invalid
     * @throws SQLException if saving fails
     */
    public void saveEditedBoard(
            String name,
            Board editedBoard,
            GameState originalState
    ) throws SQLException {

        if (editedBoard == null) {
            throw new IllegalArgumentException("Edited board cannot be null.");
        }

        if (originalState == null) {
            throw new IllegalArgumentException("Original game state cannot be null.");
        }

        GameState updatedState = new GameState(
                editedBoard,
                originalState.getHumanHeroID(),
                originalState.getMachineHeroID(),
                originalState.getHumanExitCoordinate(),
                originalState.getMachineExitCoordinate(),
                originalState.getHumanExitSide(),
                originalState.getMachineExitSide()
        );

        boardRepository.saveBoard(name, updatedState);
    }
}
package rushhour.ai;

import rushhour.model.Move;
import java.util.List;

/**
 * Defines a strategy for selecting a move from available valid moves.
 */
public interface MoveSelectionStrategy {

    /**
     * Selects a move from the supplied list of valid moves.
     *
     * @param validMoves the available valid moves
     * @return the selected move
     */
    Move selectMove(List<Move> validMoves);
}

package rushhour.loader;

import org.junit.jupiter.api.Test;
import rushhour.model.GameState;
import rushhour.model.ExitSide;
import static org.junit.jupiter.api.Assertions.*;

class DefaultBoardFactoryTest {

    private final DefaultBoardFactory factory = new DefaultBoardFactory();

    @Test
    void shouldCreateDefaultGameState() {
        GameState gameState = factory.createDefaultGameState();

        assertNotNull(gameState);
    }

    @Test
    void shouldCreateBoardWithCorrectDimensions() {
        GameState gameState = factory.createDefaultGameState();

        assertEquals(6, gameState.getBoard().getRows());
        assertEquals(12, gameState.getBoard().getColumns());
    }

    @Test
    void shouldCreateBoardWithFourVehicles() {
        GameState gameState = factory.createDefaultGameState();

        assertEquals(4, gameState.getBoard().getVehicles().size());
    }

    @Test
    void shouldAssignCorrectHeroIds() {
        GameState gameState = factory.createDefaultGameState();

        assertEquals("H", gameState.getHumanHeroID());
        assertEquals("M", gameState.getMachineHeroID());
    }

    @Test
    void shouldAssignCorrectHumanExit() {
        GameState gameState = factory.createDefaultGameState();

        assertEquals(ExitSide.RIGHT, gameState.getHumanExitSide());
        assertEquals(2, gameState.getHumanExitCoordinate());
    }

    @Test
    void shouldAssignCorrectMachineExit() {
        GameState gameState = factory.createDefaultGameState();

        assertEquals(ExitSide.LEFT, gameState.getMachineExitSide());
        assertEquals(4, gameState.getMachineExitCoordinate());
    }

    @Test
    void shouldInitializeBothHeroesAsNotExited() {
        GameState gameState = factory.createDefaultGameState();

        assertFalse(gameState.hasHumanHeroExited());
        assertFalse(gameState.hasMachineHeroExited());
    }
}

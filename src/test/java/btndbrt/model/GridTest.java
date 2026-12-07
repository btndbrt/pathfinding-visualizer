package btndbrt.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the editing rules of the grid (UC1 - UC5) on a square grid. */
public class GridTest {
    private Grid grid;

    @BeforeEach
    void setUp() {
        grid = new SquareGrid(10, 6);
    }

    @Test
    void newGridHasStartAndGoalInCorners() {
        assertEquals(new Position(0, 0), grid.getStartPos());
        assertEquals(new Position(5, 9), grid.getGoalPos());
        assertEquals(CellType.NORMAL, grid.getCell(new Position(3, 4)).getType());
    }

    @Test
    void invalidSizeThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SquareGrid(4, 10));
        assertThrows(IllegalArgumentException.class, () -> new SquareGrid(61, 10));
        assertThrows(IllegalArgumentException.class, () -> new SquareGrid(10, 41));
    }

    @Test
    void endpointsCannotBeOverwritten() {
        assertFalse(grid.modifyCell(grid.getStartPos(), CellType.WALL));
        assertFalse(grid.modifyCell(grid.getGoalPos(), CellType.SWAMP));

        assertEquals(CellType.NORMAL, grid.getCell(grid.getStartPos()).getType());
        assertEquals(CellType.NORMAL, grid.getCell(grid.getGoalPos()).getType());
    }

    @Test
    void moveStartOntoWall() {
        Position wall = new Position(2, 2);
        grid.modifyCell(wall, CellType.WALL);

        assertTrue(grid.moveStart(wall));
        assertEquals(wall, grid.getStartPos());
        assertEquals(CellType.NORMAL, grid.getCell(wall).getType());

        // the start cannot be put on the goal
        assertFalse(grid.moveStart(grid.getGoalPos()));
        assertEquals(wall, grid.getStartPos());
    }

    @Test
    void directionalCellGetsAndLosesArrow() {
        Position p = new Position(2, 2);
        grid.modifyCell(p, CellType.DIRECTIONAL);
        assertEquals(new Direction(4, 0), grid.getCell(p).getDirection());

        assertTrue(grid.rotateDirection(p));
        assertEquals(new Direction(4, 1), grid.getCell(p).getDirection());

        grid.modifyCell(p, CellType.NORMAL);
        assertNull(grid.getCell(p).getDirection());
        assertFalse(grid.rotateDirection(p));
    }

    @Test
    void clearGridKeepsStartAndGoal() {
        grid.modifyCell(new Position(1, 1), CellType.WALL);
        grid.modifyCell(new Position(1, 2), CellType.SWAMP);
        grid.moveStart(new Position(3, 3));
        grid.clearGrid();

        assertEquals(CellType.NORMAL, grid.getCell(new Position(1, 1)).getType());
        assertEquals(CellType.NORMAL, grid.getCell(new Position(1, 2)).getType());
        assertEquals(new Position(3, 3), grid.getStartPos());
    }
}
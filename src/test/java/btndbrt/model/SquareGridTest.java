package btndbrt.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Tests the neighbours on a 5 x 5 square grid; expected order: right, down, left, up. */
public class SquareGridTest {
    private Grid grid;

    @BeforeEach
    void setUp() {
        grid = new SquareGrid(5, 5);
    }

    @Test
    void neighboursInMiddle() {
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(2, 3));
        expected.add(new Position(3, 2));
        expected.add(new Position(2, 1));
        expected.add(new Position(1, 2));

        assertEquals(expected, grid.neighbours(new Position(2, 2)));
    }

    @Test
    void neighboursAtEdge() {
        // top edge: nothing above
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(0, 3));
        expected.add(new Position(1, 2));
        expected.add(new Position(0, 1));

        assertEquals(expected, grid.neighbours(new Position(0, 2)));
    }

    @Test
    void neighboursInCorner() {
        // top left corner: nothing above and on the left
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(0, 1));
        expected.add(new Position(1, 0));

        assertEquals(expected, grid.neighbours(new Position(0, 0)));
    }

    @Test
    void wallIsNotNeighbour() {
        grid.modifyCell(new Position(2, 3), CellType.WALL);
        grid.modifyCell(new Position(1, 2), CellType.WALL);

        List<Position> expected = new ArrayList<>();
        expected.add(new Position(3, 2));
        expected.add(new Position(2, 1));

        assertEquals(expected, grid.neighbours(new Position(2, 2)));
    }

    @Test
    void directionalCellCanOnlyBeLeftByArrow() {
        Position p = new Position(2, 2);
        grid.modifyCell(p, CellType.DIRECTIONAL);
        grid.rotateDirection(p); // now points down

        List<Position> expected = new ArrayList<>();
        expected.add(new Position(3, 2));

        assertEquals(expected, grid.neighbours(p));
        // but it can be entered from any side
        assertTrue(grid.neighbours(new Position(1, 2)).contains(p));
        assertTrue(grid.neighbours(new Position(2, 3)).contains(p));
    }

    @Test
    void directionalCellPointingAtWallOrEdge() {
        Position edge = new Position(2, 4);
        grid.modifyCell(edge, CellType.DIRECTIONAL); // points right, out of the grid
        assertTrue(grid.neighbours(edge).isEmpty());

        Position p = new Position(2, 2);
        grid.modifyCell(p, CellType.DIRECTIONAL);
        grid.modifyCell(new Position(2, 3), CellType.WALL);
        assertTrue(grid.neighbours(p).isEmpty());
    }
}
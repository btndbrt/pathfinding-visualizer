package btndbrt.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests the neighbours on a 5 x 5 hexagonal grid.
 * Expected order: right, down-right, down-left, left, up-left, up-right.
 */
public class HexGridTest {
    private Grid grid;

    @BeforeEach
    void setUp() {
        grid = new HexGrid(5, 5);
    }

    @Test
    void neighboursInEvenRow() {
        // row 2 is not shifted: the cells above and below are in columns 1 and 2
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(2, 3));
        expected.add(new Position(3, 2));
        expected.add(new Position(3, 1));
        expected.add(new Position(2, 1));
        expected.add(new Position(1, 1));
        expected.add(new Position(1, 2));

        assertEquals(expected, grid.neighbours(new Position(2, 2)));
    }

    @Test
    void neighboursInOddRow() {
        // row 1 is shifted right: the cells above and below are in columns 2 and 3
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(1, 3));
        expected.add(new Position(2, 3));
        expected.add(new Position(2, 2));
        expected.add(new Position(1, 1));
        expected.add(new Position(0, 2));
        expected.add(new Position(0, 3));

        assertEquals(expected, grid.neighbours(new Position(1, 2)));
    }

    @Test
    void neighboursAtRightEdgeOfShiftedRow() {
        // (1,4) is the last cell of a shifted row: nothing on its right side
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(2, 4));
        expected.add(new Position(1, 3));
        expected.add(new Position(0, 4));

        assertEquals(expected, grid.neighbours(new Position(1, 4)));
    }

    @Test
    void neighboursInCorner() {
        // top left corner, even row: nothing on the left and above
        List<Position> expected = new ArrayList<>();
        expected.add(new Position(0, 1));
        expected.add(new Position(1, 0));

        assertEquals(expected, grid.neighbours(new Position(0, 0)));
    }

    @Test
    void directionalCellHasSixDirections() {
        Position p = new Position(2, 2);
        grid.modifyCell(p, CellType.DIRECTIONAL);
        assertEquals(new Direction(6, 0), grid.getCell(p).getDirection());

        grid.rotateDirection(p);
        grid.rotateDirection(p); // index 2: down-left

        List<Position> expected = new ArrayList<>();
        expected.add(new Position(3, 1));
        assertEquals(expected, grid.neighbours(p));
    }
}

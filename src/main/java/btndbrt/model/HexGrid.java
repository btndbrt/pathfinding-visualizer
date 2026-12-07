package btndbrt.model;

import java.util.ArrayList;
import java.util.List;

/** A grid of hexagons: every cell has 6 neighbours, odd rows are shifted half a cell to the right. */
public class HexGrid extends Grid {
    /** A hexagon has 6 directions. */
    private static final int DIRECTION_COUNT = 6;

    /** Creates a hexagonal grid of normal cells. */
    public HexGrid(int width, int height) {
        super(width, height);
    }

    /** Returns the 6 cells next to p, taking the shifted rows into account, where a step is allowed. */
    @Override
    public List<Position> neighbours(Position p) {
        int row = p.row();
        int col = p.col();

        // The cells above and below are half a cell to the left and to the right.
        // In an odd row (shifted right) these are columns col and col + 1,
        // in an even row they are columns col - 1 and col.
        boolean oddRow = row % 2 == 1;
        int leftCol;
        int rightCol;
        if (oddRow) {
            leftCol = col;
            rightCol = col + 1;
        } else {
            leftCol = col - 1;
            rightCol = col;
        }

        // in the order of the direction indexes:
        // 0 right, 1 down-right, 2 down-left, 3 left, 4 up-left, 5 up-right
        List<Position> candidates = new ArrayList<>();
        candidates.add(new Position(row, col + 1));
        candidates.add(new Position(row + 1, rightCol));
        candidates.add(new Position(row + 1, leftCol));
        candidates.add(new Position(row, col - 1));
        candidates.add(new Position(row - 1, leftCol));
        candidates.add(new Position(row - 1, rightCol));

        return filterNeighbours(p, candidates);
    }

    /** Returns a direction of 6, pointing right. */
    @Override
    public Direction createDirection() {
        return new Direction(DIRECTION_COUNT, 0);
    }
}

package btndbrt.model;

import java.util.ArrayList;
import java.util.List;

/** A grid of squares: every cell has 4 neighbours (right, down, left, up), no diagonal steps. */
public class SquareGrid extends Grid {
    /** A square has 4 directions. */
    private static final int DIRECTION_COUNT = 4;

    /** Creates a square grid of normal cells. */
    public SquareGrid(int width, int height) {
        super(width, height);
    }

    /** Returns the cells next to p (right, down, left, up) where a step is allowed. */
    @Override
    public List<Position> neighbours(Position p) {
        int row = p.row();
        int col = p.col();

        // in the order of the direction indexes: 0 right, 1 down, 2 left, 3 up
        List<Position> candidates = new ArrayList<>();
        candidates.add(new Position(row, col + 1));
        candidates.add(new Position(row + 1, col));
        candidates.add(new Position(row, col - 1));
        candidates.add(new Position(row - 1, col));

        return filterNeighbours(p, candidates);
    }

    /** Returns a direction of 4, pointing right. */
    @Override
    public Direction createDirection() {
        return new Direction(DIRECTION_COUNT, 0);
    }
}
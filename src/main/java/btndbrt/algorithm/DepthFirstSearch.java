package btndbrt.algorithm;

import java.util.ArrayDeque;
import java.util.Deque;

import btndbrt.model.Grid;
import btndbrt.model.Position;

/** Depth-first search: the waiting cells are in a stack, so it always continues from the cell found last. */
public class DepthFirstSearch extends SearchAlgorithm {
    /** The waiting cells; the one found last is on the top. */
    private final Deque<Position> stack = new ArrayDeque<>();

    /** Creates a depth-first search on the grid. */
    public DepthFirstSearch(Grid grid) {
        super(grid);
    }

    /** Unlike BFS, a cell is pushed again every time it is found, and its parent is overwritten. */
    @Override
    protected void discover(Position from, Position to) {
        parent.put(to, from);
        markWaiting(to);
    }

    /** Puts the cell on the top of the stack. */
    @Override
    protected void addWaiting(Position p) {
        stack.push(p);
    }

    /** Takes the cell from the top of the stack, skipping old copies of processed cells. */
    @Override
    protected Position nextWaiting() {
        while (!stack.isEmpty()) {
            Position p = stack.pop();
            if (!isProcessed(p)) {
                return p;
            }
        }
        return null;
    }
}

package btndbrt.algorithm;

import java.util.LinkedList;
import java.util.Queue;

import btndbrt.model.Grid;
import btndbrt.model.Position;

/** Breadth-first search: the waiting cells are in a FIFO queue, so it finds the path with the fewest steps. */
public class BreadthFirstSearch extends SearchAlgorithm {
    /** The waiting cells in the order they were found. */
    private final Queue<Position> queue = new LinkedList<>();

    /** Creates a breadth-first search on the grid. */
    public BreadthFirstSearch(Grid grid) {
        super(grid);
    }

    /** Adds the neighbour to the waiting cells only the first time it is found. */
    @Override
    protected void discover(Position from, Position to) {
        if (!isWaiting(to)) {
            parent.put(to, from);
            markWaiting(to);
        }
    }

    /** Puts the cell at the end of the queue. */
    @Override
    protected void addWaiting(Position p) {
        queue.add(p);
    }

    /** Takes the cell from the front of the queue: the one found first. */
    @Override
    protected Position nextWaiting() {
        return queue.poll();
    }
}

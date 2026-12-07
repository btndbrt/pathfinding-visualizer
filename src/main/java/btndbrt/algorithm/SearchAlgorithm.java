package btndbrt.algorithm;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import btndbrt.model.Grid;
import btndbrt.model.Position;

/** A search on a grid that runs step by step; the subclasses decide which waiting cell comes next. */
public abstract class SearchAlgorithm {

    /** The state of the search. */
    public enum Status {
        RUNNING, FOUND, NO_PATH
    }

    /** The grid being searched; it must not change during the search. */
    protected final Grid grid;
    /** The current state of the search. */
    private Status status = Status.RUNNING;
    /** True after the start has been added to the waiting cells. */
    private boolean started = false;

    /** The processed cells (shown purple). */
    private final Set<Position> processed = new HashSet<>();
    /** The cells waiting to be processed (shown yellow). */
    private final Set<Position> waiting = new HashSet<>();
    /** For every found cell, the cell it was reached from; used to build the path. */
    protected final Map<Position, Position> parent = new HashMap<>();
    /** The path from the start to the goal, empty until the goal is found. */
    private List<Position> path = new ArrayList<>();

    /** Creates a search on the grid; nothing happens until the first step. */
    protected SearchAlgorithm(Grid grid) {
        this.grid = grid;
    }

    // ----- Getters -----

    /** Returns RUNNING, FOUND or NO_PATH. */
    public Status getStatus() {
        return status;
    }

    /** Returns true if the cell has been processed. */
    public boolean isProcessed(Position p) {
        return processed.contains(p);
    }

    /** Returns true if the cell is waiting to be processed. */
    public boolean isWaiting(Position p) {
        return waiting.contains(p);
    }

    /** Returns the number of processed cells. */
    public int getProcessedCount() {
        return processed.size();
    }

    /** Returns the path from the start to the goal (both included), or an empty list. */
    public List<Position> getPath() {
        return path;
    }

    /** Returns the number of steps on the path. */
    public int getPathLength() {
        if (path.isEmpty()) {
            return 0;
        }
        return path.size() - 1;
    }

    /** Returns the sum of the weights of the cells on the path, without the start. */
    public int getPathCost() {
        int cost = 0;
        for (int i = 1; i < path.size(); i++) {
            cost += grid.getCell(path.get(i)).getType().getWeight();
        }
        return cost;
    }

    // ----- The search -----

    /** Does one step: processes one waiting cell; returns false if the search has finished. */
    public boolean step() {
        if (status != Status.RUNNING) {
            return false;
        }
        if (!started) {
            markWaiting(grid.getStartPos());
            started = true;
        }

        Position current = nextWaiting();
        if (current == null) {
            // no more waiting cells: the goal cannot be reached
            status = Status.NO_PATH;
            return false;
        }

        waiting.remove(current);
        processed.add(current);
        if (current.equals(grid.getGoalPos())) {
            status = Status.FOUND;
            buildPath();
            return false;
        }

        for (Position next : grid.neighbours(current)) {
            if (!processed.contains(next)) {
                discover(current, next);
            }
        }
        return true;
    }

    /** Runs the search until it finishes (used by the tests). */
    public void runToEnd() {
        while (step()) {
            // every step is done in the condition
        }
    }

    /** Marks a cell as waiting and gives it to the data structure of the subclass. */
    protected void markWaiting(Position p) {
        waiting.add(p);
        addWaiting(p);
    }

    /** Builds the path by going back from the goal to the start along the parents. */
    private void buildPath() {
        path = new ArrayList<>();
        Position p = grid.getGoalPos();
        while (p != null) {
            path.add(p);
            p = parent.get(p);
        }
        Collections.reverse(path);
    }

    // ----- Decided by the subclasses -----

    /** Decides what to do with a neighbour of the current cell that is not processed yet. */
    protected abstract void discover(Position from, Position to);

    /** Puts a cell into the data structure of the subclass. */
    protected abstract void addWaiting(Position p);

    /** Takes the next cell to process out of the data structure, or returns null if it is empty. */
    protected abstract Position nextWaiting();
}

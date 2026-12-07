package btndbrt.algorithm;

import btndbrt.model.Grid;

/** The algorithms that can be chosen in the GUI. */
public enum AlgorithmType {
    /** Breadth-first search: fewest steps. */
    BFS("Szélességi keresés"),
    /** Depth-first search: some path. */
    DFS("Mélységi keresés"),
    /** Dijkstra's algorithm: cheapest path. */
    DIJKSTRA("Dijkstra");

    /** The name shown in the drop-down list and the status bar. */
    private final String displayName;

    /** Creates a constant with its display name. */
    AlgorithmType(String displayName) {
        this.displayName = displayName;
    }

    /** Returns a new search of this type on the grid, ready to make its first step. */
    public SearchAlgorithm create(Grid grid) {
        switch (this) {
            case BFS:
                return new BreadthFirstSearch(grid);
            case DFS:
                return new DepthFirstSearch(grid);
            default:
                return new Dijkstra(grid);
        }
    }

    /** Returns the name shown in the drop-down list and the status bar. */
    @Override
    public String toString() {
        return displayName;
    }
}

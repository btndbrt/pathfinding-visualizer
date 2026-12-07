package btndbrt.algorithm;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import btndbrt.model.CellType;
import btndbrt.model.Grid;
import btndbrt.model.HexGrid;
import btndbrt.model.Position;
import btndbrt.model.SquareGrid;

/** Tests DFS and Dijkstra, and the rules that are the same for every algorithm. */
public class SearchAlgorithmTest {
    private Grid grid;

    /** 5 x 5 square grid, start (2,0), goal (2,4), swamps between them in row 2. */
    @BeforeEach
    void setUp() {
        grid = new SquareGrid(5, 5);
        grid.moveStart(new Position(2, 0));
        grid.moveGoal(new Position(2, 4));
        for (int col = 1; col <= 3; col++) {
            grid.modifyCell(new Position(2, col), CellType.SWAMP);
        }
    }

    /** Checks that the path goes from the start to the goal with allowed steps only. */
    private void assertValidPath(Grid g, List<Position> path) {
        assertEquals(g.getStartPos(), path.get(0));
        assertEquals(g.getGoalPos(), path.get(path.size() - 1));
        for (int i = 1; i < path.size(); i++) {
            assertTrue(g.neighbours(path.get(i - 1)).contains(path.get(i)));
        }
    }

    @Test
    void dijkstraFindsCheapestPath() {
        SearchAlgorithm dijkstra = new Dijkstra(grid);
        dijkstra.runToEnd();

        assertEquals(SearchAlgorithm.Status.FOUND, dijkstra.getStatus());
        assertValidPath(grid, dijkstra.getPath());
        // around the swamps: 6 normal cells
        assertEquals(6, dijkstra.getPathLength());
        assertEquals(6, dijkstra.getPathCost());
    }

    @Test
    void dfsFindsValidPath() {
        SearchAlgorithm dfs = new DepthFirstSearch(grid);
        dfs.runToEnd();

        assertEquals(SearchAlgorithm.Status.FOUND, dfs.getStatus());
        assertValidPath(grid, dfs.getPath());
    }

    @Test
    void goalNotReachableForEveryAlgorithm() {
        // a wall across the whole grid in column 2
        for (int row = 0; row < 5; row++) {
            grid.modifyCell(new Position(row, 2), CellType.WALL);
        }
        for (AlgorithmType type : AlgorithmType.values()) {
            SearchAlgorithm search = type.create(grid);
            search.runToEnd();

            assertEquals(SearchAlgorithm.Status.NO_PATH, search.getStatus());
            assertTrue(search.getPath().isEmpty());
            assertEquals(10, search.getProcessedCount());
        }
    }

    @Test
    void directionalCellIsRespected() {
        // a wall in column 2, the only gap is a directional cell
        for (int row = 0; row < 5; row++) {
            grid.modifyCell(new Position(row, 2), CellType.WALL);
        }
        Position gap = new Position(1, 2);
        grid.modifyCell(gap, CellType.DIRECTIONAL);
        grid.rotateDirection(gap);
        grid.rotateDirection(gap); // points left: cannot be passed to the right

        SearchAlgorithm blocked = new Dijkstra(grid);
        blocked.runToEnd();
        assertEquals(SearchAlgorithm.Status.NO_PATH, blocked.getStatus());

        grid.rotateDirection(gap);
        grid.rotateDirection(gap); // points right again
        SearchAlgorithm open = new Dijkstra(grid);
        open.runToEnd();
        assertEquals(SearchAlgorithm.Status.FOUND, open.getStatus());
        assertTrue(open.getPath().contains(gap));
    }

    @Test
    void dijkstraOnHexGrid() {
        // on a 5 x 5 hexagonal grid, (4,4) is 6 steps away from (0,0)
        Grid hex = new HexGrid(5, 5);
        SearchAlgorithm dijkstra = new Dijkstra(hex);
        dijkstra.runToEnd();

        assertValidPath(hex, dijkstra.getPath());
        assertEquals(6, dijkstra.getPathCost());
    }
}

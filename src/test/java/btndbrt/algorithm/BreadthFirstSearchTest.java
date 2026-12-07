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

/** Tests the common search steps with breadth-first search. */
public class BreadthFirstSearchTest {
    private Grid grid;

    /**
     * 5 x 5 square grid, start (2,0), goal (2,4), swamps between them:
     * row 2:  S ~ ~ ~ C
     */
    @BeforeEach
    void setUp() {
        grid = new SquareGrid(5, 5);
        grid.moveStart(new Position(2, 0));
        grid.moveGoal(new Position(2, 4));
        for (int col = 1; col <= 3; col++) {
            grid.modifyCell(new Position(2, col), CellType.SWAMP);
        }
    }

    @Test
    void findsPathWithFewestSteps() {
        SearchAlgorithm bfs = new BreadthFirstSearch(grid);
        bfs.runToEnd();

        assertEquals(SearchAlgorithm.Status.FOUND, bfs.getStatus());
        // straight through the swamps: 4 steps, cost 5 + 5 + 5 + 1
        assertEquals(4, bfs.getPathLength());
        assertEquals(16, bfs.getPathCost());

        List<Position> path = bfs.getPath();
        assertEquals(grid.getStartPos(), path.get(0));
        assertEquals(grid.getGoalPos(), path.get(path.size() - 1));
    }

    @Test
    void firstStepProcessesStart() {
        SearchAlgorithm bfs = new BreadthFirstSearch(grid);

        assertTrue(bfs.step());
        assertEquals(1, bfs.getProcessedCount());
        assertTrue(bfs.isProcessed(grid.getStartPos()));
        // the neighbours of the start are waiting
        assertTrue(bfs.isWaiting(new Position(1, 0)));
        assertTrue(bfs.isWaiting(new Position(2, 1)));
        assertTrue(bfs.isWaiting(new Position(3, 0)));
        assertEquals(SearchAlgorithm.Status.RUNNING, bfs.getStatus());
    }

    @Test
    void goalNotReachable() {
        // a wall across the whole grid in column 2
        for (int row = 0; row < 5; row++) {
            grid.modifyCell(new Position(row, 2), CellType.WALL);
        }
        SearchAlgorithm bfs = new BreadthFirstSearch(grid);
        bfs.runToEnd();

        assertEquals(SearchAlgorithm.Status.NO_PATH, bfs.getStatus());
        assertTrue(bfs.getPath().isEmpty());
        // every reachable cell (columns 0 and 1) has been processed
        assertEquals(10, bfs.getProcessedCount());
    }

    @Test
    void worksOnHexGrid() {
        // on a 5 x 5 hexagonal grid, (4,4) is 6 steps away from (0,0)
        Grid hex = new HexGrid(5, 5);
        SearchAlgorithm bfs = new BreadthFirstSearch(hex);
        bfs.runToEnd();

        assertEquals(6, bfs.getPathLength());
    }
}

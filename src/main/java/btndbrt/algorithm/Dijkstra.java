package btndbrt.algorithm;

import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

import btndbrt.model.Grid;
import btndbrt.model.Position;

/** Dijkstra's algorithm: always processes the cheapest waiting cell, so it finds the cheapest path. */
public class Dijkstra extends SearchAlgorithm {

    /** A cell in the priority queue with the cost it was added with. */
    private static class Entry {
        /** The waiting cell. */
        private final Position position;
        /** The cost from the start to the cell at the time it was added. */
        private final int cost;

        /** Creates an entry. */
        Entry(Position position, int cost) {
            this.position = position;
            this.cost = cost;
        }
    }

    /** The cheapest known cost from the start to each discovered cell. */
    private final Map<Position, Integer> cost = new HashMap<>();
    /** Ordered by cost, so poll() returns the cheapest entry. */
    private final PriorityQueue<Entry> queue = new PriorityQueue<>((a, b) -> Integer.compare(a.cost, b.cost));

    /** Creates a Dijkstra search on the grid; the start costs 0. */
    public Dijkstra(Grid grid) {
        super(grid);
        cost.put(grid.getStartPos(), 0);
    }

    /** Adds the neighbour the first time it is found; that is already its cheapest route. */
    @Override
    protected void discover(Position from, Position to) {
        if (!cost.containsKey(to)) {
            cost.put(to, cost.get(from) + grid.getCell(to).getType().getWeight());
            parent.put(to, from);
            markWaiting(to);
        }
    }

    /** Puts the cell into the priority queue with its current cost. */
    @Override
    protected void addWaiting(Position p) {
        queue.add(new Entry(p, cost.get(p)));
    }

    /** Takes the cheapest cell from the priority queue, or returns null if it is empty. */
    @Override
    protected Position nextWaiting() {
        Entry entry = queue.poll();
        if (entry == null) {
            return null;
        }
        return entry.position;
    }
}

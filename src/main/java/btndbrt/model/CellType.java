package btndbrt.model;

/** The terrain types of the cells, with their cost and whether they can be entered. */
public enum CellType {
    /** A normal cell, cost 1. */
    NORMAL(1, true),
    /** A wall, it cannot be entered (its weight is never used). */
    WALL(0, false), // weight is zero because it will never be used
    /** A swamp, cost 5. */
    SWAMP(5, true),
    /** A one-way cell, cost 1; it can only be left in the direction of its arrow. */
    DIRECTIONAL(1, true);

    /** The cost of stepping onto a cell of this type. */
    private final int weight;
    /** True if a cell of this type can be entered. */
    private final boolean walkable;

    /** Creates a constant with its cost and walkability. */
    CellType(int weight, boolean walkable) {
        this.weight = weight;
        this.walkable = walkable;
    }

    /** Returns the cost of stepping onto a cell of this type. */
    public int getWeight() {
        return weight;
    }

    /** Returns true if a cell of this type can be entered. */
    public boolean isWalkable() {
        return walkable;
    }
}

package btndbrt.model;

public enum CellType {
    NORMAL(1, true),
    WALL(0, false), // weight is zero because it will never be used
    SWAMP(5, true),
    DIRECTIONAL(1, true);

    private final int weight;
    private final boolean walkable;

    CellType(int weight, boolean walkable) {
        this.weight = weight;
        this.walkable = walkable;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isWalkable() {
        return walkable;
    }
}

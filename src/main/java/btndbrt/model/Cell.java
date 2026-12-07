package btndbrt.model;

import java.io.Serializable;

/** One cell of the grid: its type and, for directional cells, the direction of the arrow. */
public class Cell implements Serializable {
    /** The terrain type of the cell. */
    private CellType type;
    /** The direction of the arrow; null if the cell is not directional. */
    private Direction direction;

    /** Creates a normal cell without a direction. */
    public Cell() {
        type = CellType.NORMAL;
        direction = null;
    }

    /** Creates a cell with the given type and direction. */
    public Cell(CellType type, Direction direction) {
        this.type = type;
        this.direction = direction;
    }

    /** Returns the terrain type of the cell. */
    public CellType getType() {
        return type;
    }

    /** Returns the direction of the arrow, or null. */
    public Direction getDirection() {
        return direction;
    }

    /** Sets the terrain type of the cell. */
    public void setType(CellType type) {
        this.type = type;
    }

    /** Sets the direction of the arrow. */
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}

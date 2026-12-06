package btndbrt.model;

import java.io.Serializable;

public class Cell implements Serializable {
    private CellType type;
    private Direction direction;

    public Cell() {
        type = CellType.NORMAL;
        direction = null;
    }

    public Cell(CellType type, Direction direction) {
        this.type = type;
        this.direction = direction;
    }

    public CellType getType() {
        return type;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setType(CellType type) {
        this.type = type;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }
}

package btndbrt.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** A rectangular grid of cells with a start and a goal; the subclasses decide which cells are neighbours. */
public abstract class Grid implements Serializable {
    /** The smallest allowed number of columns. */
    public static final int MIN_WIDTH = 5;
    /** The largest allowed number of columns. */
    public static final int MAX_WIDTH = 60;
    /** The smallest allowed number of rows. */
    public static final int MIN_HEIGHT = 5;
    /** The largest allowed number of rows. */
    public static final int MAX_HEIGHT = 40;

    /** The cells, row by row: cells.get(row).get(col). */
    private final List<List<Cell>> cells;
    /** Number of columns. */
    private final int width;
    /** Number of rows. */
    private final int height;
    /** Position of the start. */
    private Position startPos;
    /** Position of the goal. */
    private Position goalPos;

    /** Creates a grid of normal cells with the start in the top left and the goal in the bottom right corner. */
    protected Grid(int width, int height) {
        if (width < MIN_WIDTH || width > MAX_WIDTH || height < MIN_HEIGHT || height > MAX_HEIGHT) {
            throw new IllegalArgumentException("Invalid grid size: " + width + " x " + height);
        }

        this.width = width;
        this.height = height;
        this.cells = new ArrayList<>();
        for (int row = 0; row < height; row++) {
            List<Cell> cellRow = new ArrayList<>();
            for (int col = 0; col < width; col++) {
                cellRow.add(new Cell());
            }
            cells.add(cellRow);
        }
        this.startPos = new Position(0, 0);
        this.goalPos = new Position(height - 1, width - 1);
    }

    // ----- Getters -----

    /** Returns the number of columns. */
    public int getWidth() {
        return width;
    }

    /** Returns the number of rows. */
    public int getHeight() {
        return height;
    }

    /** Returns the position of the start. */
    public Position getStartPos() {
        return startPos;
    }

    /** Returns the position of the goal. */
    public Position getGoalPos() {
        return goalPos;
    }

    /** Returns the cell at p. */
    public Cell getCell(Position p) {
        return cells.get(p.row()).get(p.col());
    }

    // ----- Queries -----

    /** Returns true if p is a cell of the grid. */
    public boolean isInside(Position p) {
        return p.row() >= 0 && p.row() < height && p.col() >= 0 && p.col() < width;
    }

    /** Returns true if p is the start or the goal. */
    public boolean isEndpoint(Position p) {
        return p.equals(startPos) || p.equals(goalPos);
    }

    /** Checks that a loaded grid is consistent: allowed size, every cell present, correct arrows, valid start and goal. */
    public boolean isValid() {
        if (width < MIN_WIDTH || width > MAX_WIDTH || height < MIN_HEIGHT || height > MAX_HEIGHT) {
            return false;
        }
        if (cells == null || cells.size() != height) {
            return false;
        }
        int directionCount = createDirection().getMaxDirId();
        for (List<Cell> cellRow : cells) {
            if (cellRow == null || cellRow.size() != width) {
                return false;
            }
            for (Cell cell : cellRow) {
                if (cell == null || cell.getType() == null) {
                    return false;
                }
                Direction direction = cell.getDirection();
                if (cell.getType() == CellType.DIRECTIONAL) {
                    if (direction == null || direction.getMaxDirId() != directionCount
                            || direction.getCurrentIdx() < 0 || direction.getCurrentIdx() >= directionCount) {
                        return false;
                    }
                } else if (direction != null) {
                    return false;
                }
            }
        }
        if (startPos == null || goalPos == null || !isInside(startPos) || !isInside(goalPos)
                || startPos.equals(goalPos)) {
            return false;
        }
        return getCell(startPos).getType() == CellType.NORMAL && getCell(goalPos).getType() == CellType.NORMAL;
    }

    // ----- Editing (UC2 - UC5) -----

    /** Changes the type of a cell, except the start and the goal; returns true if the grid changed. */
    public boolean modifyCell(Position p, CellType type) {
        Cell cell = getCell(p);
        if (isEndpoint(p) || cell.getType() == type) {
            return false;
        }

        cell.setType(type);
        if (type == CellType.DIRECTIONAL) {
            cell.setDirection(createDirection());
        } else {
            cell.setDirection(null);
        }
        return true;
    }

    /** Turns the arrow of a directional cell clockwise; returns true if the grid changed. */
    public boolean rotateDirection(Position p) {
        Cell cell = getCell(p);
        if (cell.getType() != CellType.DIRECTIONAL) {
            return false;
        }

        cell.setDirection(cell.getDirection().next());
        return true;
    }

    /** Moves the start to p, unless p is the goal; returns true if the grid changed. */
    public boolean moveStart(Position p) {
        if (p.equals(goalPos) || p.equals(startPos)) {
            return false;
        }

        makeNormal(p);
        startPos = p;
        return true;
    }

    /** Moves the goal to p, unless p is the start; returns true if the grid changed. */
    public boolean moveGoal(Position p) {
        if (p.equals(startPos) || p.equals(goalPos)) {
            return false;
        }

        makeNormal(p);
        goalPos = p;
        return true;
    }

    /** Makes every cell normal; the start and the goal stay. */
    public void clearGrid() {
        for (List<Cell> cellRow : cells) {
            for (Cell cell : cellRow) {
                cell.setType(CellType.NORMAL);
                cell.setDirection(null);
            }
        }
    }

    /** Makes the cell at p a normal cell without a direction. */
    private void makeNormal(Position p) {
        Cell cell = getCell(p);
        cell.setType(CellType.NORMAL);
        cell.setDirection(null);
    }

    // ----- Neighbours -----

    /** Returns the cells where a step can be made from p. */
    public abstract List<Position> neighbours(Position p);

    /** Returns the direction of a new directional cell, pointing right. */
    public abstract Direction createDirection();

    /** Keeps the candidates (listed in direction index order) where a step from p is allowed. */
    protected List<Position> filterNeighbours(Position p, List<Position> candidates) {
        List<Position> result = new ArrayList<>();
        Cell cell = getCell(p);

        if (cell.getType() == CellType.DIRECTIONAL) {
            // only the cell the arrow points to
            addIfWalkable(result, candidates.get(cell.getDirection().getCurrentIdx()));
        } else {
            for (Position candidate : candidates) {
                addIfWalkable(result, candidate);
            }
        }
        return result;
    }

    /** Adds p to the list if it is inside the grid and not a wall. */
    private void addIfWalkable(List<Position> list, Position p) {
        if (isInside(p) && getCell(p).getType().isWalkable()) {
            list.add(p);
        }
    }
}
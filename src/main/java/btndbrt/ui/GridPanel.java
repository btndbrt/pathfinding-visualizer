package btndbrt.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import btndbrt.algorithm.SearchAlgorithm;
import btndbrt.model.Cell;
import btndbrt.model.CellType;
import btndbrt.model.Grid;
import btndbrt.model.HexGrid;
import btndbrt.model.Position;

/** Draws the grid and the state of the search with the Graphics class, and reports mouse clicks on cells to a {@link CellClickListener}. */
public class GridPanel extends JPanel {
    /** Called when the user clicks on a cell. */
    public interface CellClickListener {
        /** The clicked cell. */
        void cellClicked(Position p, boolean rightButton);
    }

    /** Color of normal cells. */
    private static final Color NORMAL_COLOR = Color.WHITE;
    /** Color of walls. */
    private static final Color WALL_COLOR = new Color(64, 64, 64);
    /** Color of swamps. */
    private static final Color SWAMP_COLOR = new Color(139, 90, 43);
    /** Color of directional (one-way) cells. */
    private static final Color DIRECTIONAL_COLOR = new Color(173, 216, 230);
    /** Color of the start. */
    private static final Color START_COLOR = new Color(0, 170, 0);
    /** Color of the goal. */
    private static final Color GOAL_COLOR = new Color(220, 0, 0);
    /** Color of cells waiting to be processed. */
    private static final Color WAITING_COLOR = new Color(255, 230, 0);
    /** Color of processed cells. */
    private static final Color PROCESSED_COLOR = new Color(170, 120, 220);
    /** Color of the cells of the found path. */
    private static final Color PATH_COLOR = new Color(255, 150, 0);
    /** Color of the cell borders. */
    private static final Color BORDER_COLOR = Color.GRAY;

    /** Empty space around the grid in pixels. */
    private static final int MARGIN = 10;
    /** The width of a hexagon is sqrt(3) times its radius. */
    private static final double SQRT3 = Math.sqrt(3);

    /** The grid to draw. */
    private Grid grid;
    /** The search to show, or null if there is no search. */
    private SearchAlgorithm search;
    /** The cells of the found path, in a set for fast lookup while drawing. */
    private Set<Position> pathCells = new HashSet<>();
    /** Notified about clicks on cells, or null. */
    private CellClickListener listener;

    // Layout, calculated by updateLayout().
    /** Side of a square, or the radius (center to corner) of a hexagon. */
    private double cellSize;
    /** Left edge of the grid inside the panel. */
    private double originX;
    /** Top edge of the grid inside the panel. */
    private double originY;

    /** Creates the panel and starts listening to mouse clicks. */
    public GridPanel(Grid grid) {
        this.grid = grid;
        setPreferredSize(new Dimension(900, 600));
        setBackground(new Color(235, 235, 235));
        addMouseListener(new MouseAdapter() {
            /** Finds the cell under the mouse and reports it to the listener. */
            @Override
            public void mousePressed(MouseEvent e) {
                Position p = positionAt(e.getX(), e.getY());
                if (p != null && listener != null) {
                    listener.cellClicked(p, SwingUtilities.isRightMouseButton(e));
                }
            }
        });
    }

    /** The object to notify about clicks on cells. */
    public void setCellClickListener(CellClickListener listener) {
        this.listener = listener;
    }

    /** Shows another grid, without any search. */
    public void setGrid(Grid grid) {
        this.grid = grid;
        setSearch(null);
    }

    /** Sets the search whose state is shown. */
    public void setSearch(SearchAlgorithm search) {
        this.search = search;
        pathCells = new HashSet<>();
        if (search != null) {
            pathCells.addAll(search.getPath());
        }
        repaint();
    }

    /** Returns true if the grid is hexagonal, false if it is square. */
    private boolean isHex() {
        return grid.getClass() == HexGrid.class;
    }

    /** Calculates the cell size so that the grid fits into the panel, and centers the grid. */
    private void updateLayout() {
        double availableWidth = getWidth() - 2 * MARGIN;
        double availableHeight = getHeight() - 2 * MARGIN;
        double totalWidth;
        double totalHeight;
        if (isHex()) {
            // a hexagon is sqrt(3) * r wide, the rows are 1.5 * r apart,
            // and the shifted rows stick out by half a hexagon
            cellSize = Math.min(availableWidth / (SQRT3 * (grid.getWidth() + 0.5)),
                    availableHeight / (1.5 * (grid.getHeight() - 1) + 2));
            totalWidth = SQRT3 * cellSize * (grid.getWidth() + 0.5);
            totalHeight = cellSize * (1.5 * (grid.getHeight() - 1) + 2);
        } else {
            cellSize = Math.min(availableWidth / grid.getWidth(), availableHeight / grid.getHeight());
            totalWidth = cellSize * grid.getWidth();
            totalHeight = cellSize * grid.getHeight();
        }
        originX = (getWidth() - totalWidth) / 2;
        originY = (getHeight() - totalHeight) / 2;
    }

    /** Returns the x coordinate of the center of the cell in the panel. */
    private double centerX(Position p) {
        if (isHex()) {
            double shift = (p.row() % 2 == 1) ? 0.5 : 0;
            return originX + SQRT3 * cellSize * (p.col() + 0.5 + shift);
        }
        return originX + (p.col() + 0.5) * cellSize;
    }

    /** Returns the y coordinate of the center of the cell in the panel. */
    private double centerY(Position p) {
        if (isHex()) {
            return originY + cellSize + 1.5 * cellSize * p.row();
        }
        return originY + (p.row() + 0.5) * cellSize;
    }

    /** Returns the outline of the cell: a square, or a hexagon with a corner at the top. */
    private Polygon cellShape(Position p) {
        double cx = centerX(p);
        double cy = centerY(p);
        Polygon polygon = new Polygon();
        if (isHex()) {
            for (int i = 0; i < 6; i++) {
                double angle = Math.toRadians(-90 + 60 * i);
                polygon.addPoint((int) Math.round(cx + cellSize * Math.cos(angle)),
                        (int) Math.round(cy + cellSize * Math.sin(angle)));
            }
        } else {
            double half = cellSize / 2;
            int left = (int) Math.round(cx - half);
            int top = (int) Math.round(cy - half);
            int right = (int) Math.round(cx + half);
            int bottom = (int) Math.round(cy + half);
            polygon.addPoint(left, top);
            polygon.addPoint(right, top);
            polygon.addPoint(right, bottom);
            polygon.addPoint(left, bottom);
        }
        return polygon;
    }

    /** Returns the cell under the point (x, y) of the panel, or null if there is none. */
    private Position positionAt(int x, int y) {
        updateLayout();
        if (!isHex()) {
            Position p = new Position((int) Math.floor((y - originY) / cellSize),
                    (int) Math.floor((x - originX) / cellSize));
            return grid.isInside(p) ? p : null;
        }
        // The hexagon containing the point is the one with the nearest center,
        // so only the cells around the estimated row and column have to be checked.
        int estimatedRow = (int) Math.round((y - originY - cellSize) / (1.5 * cellSize));
        Position nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (int row = estimatedRow - 1; row <= estimatedRow + 1; row++) {
            double shift = (row % 2 == 1) ? 0.5 : 0;
            int estimatedCol = (int) Math.round((x - originX) / (SQRT3 * cellSize) - 0.5 - shift);
            for (int col = estimatedCol - 1; col <= estimatedCol + 1; col++) {
                Position p = new Position(row, col);
                if (grid.isInside(p)) {
                    double distance = Math.hypot(x - centerX(p), y - centerY(p));
                    if (distance < nearestDistance) {
                        nearest = p;
                        nearestDistance = distance;
                    }
                }
            }
        }
        return nearestDistance <= cellSize ? nearest : null;
    }

    /** Decides the color of a cell: start and goal first, then walls, then the state of the search (path, processed, waiting), finally the cell type. */
    private Color fillColor(Position p) {
        if (p.equals(grid.getStartPos())) {
            return START_COLOR;
        }
        if (p.equals(grid.getGoalPos())) {
            return GOAL_COLOR;
        }
        CellType type = grid.getCell(p).getType();
        if (type == CellType.WALL) {
            return WALL_COLOR;
        }
        if (search != null) {
            Color searchColor = null;
            if (pathCells.contains(p)) {
                searchColor = PATH_COLOR;
            } else if (search.isProcessed(p)) {
                searchColor = PROCESSED_COLOR;
            } else if (search.isWaiting(p)) {
                searchColor = WAITING_COLOR;
            }
            if (searchColor != null) {
                // swamps stay darker, so they can still be recognized during the search
                return type == CellType.SWAMP ? searchColor.darker() : searchColor;
            }
        }
        switch (type) {
            case SWAMP:
                return SWAMP_COLOR;
            case DIRECTIONAL:
                return DIRECTIONAL_COLOR;
            default:
                return NORMAL_COLOR;
        }
    }

    /** Draws every cell with its color and border, the arrows of directional cells, and the letters S and C. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        updateLayout();

        for (int row = 0; row < grid.getHeight(); row++) {
            for (int col = 0; col < grid.getWidth(); col++) {
                Position p = new Position(row, col);
                Polygon shape = cellShape(p);
                g2.setColor(fillColor(p));
                g2.fillPolygon(shape);
                g2.setColor(BORDER_COLOR);
                g2.drawPolygon(shape);

                Cell cell = grid.getCell(p);
                if (cell.getType() == CellType.DIRECTIONAL) {
                    drawArrow(g2, p, cell);
                }
            }
        }
        drawLetter(g2, grid.getStartPos(), "S");
        drawLetter(g2, grid.getGoalPos(), "C");
    }

    /** Draws the arrow of a directional cell. */
    private void drawArrow(Graphics2D g2, Position p, Cell cell) {
        double angle = Math.toRadians(360.0 / cell.getDirection().getMaxDirId()
                * cell.getDirection().getCurrentIdx());
        double length = (isHex() ? SQRT3 * cellSize : cellSize) * 0.32;
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        double cx = centerX(p);
        double cy = centerY(p);
        double tipX = cx + dx * length;
        double tipY = cy + dy * length;

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke((float) Math.max(1, cellSize / 12)));
        g2.drawLine((int) Math.round(cx - dx * length), (int) Math.round(cy - dy * length),
                (int) Math.round(tipX), (int) Math.round(tipY));
        g2.setStroke(new BasicStroke(1));

        // the head is a triangle: the tip and two points behind it, on both sides
        double headLength = length * 0.6;
        double headWidth = length * 0.45;
        Polygon head = new Polygon();
        head.addPoint((int) Math.round(tipX), (int) Math.round(tipY));
        head.addPoint((int) Math.round(tipX - dx * headLength - dy * headWidth),
                (int) Math.round(tipY - dy * headLength + dx * headWidth));
        head.addPoint((int) Math.round(tipX - dx * headLength + dy * headWidth),
                (int) Math.round(tipY - dy * headLength - dx * headWidth));
        g2.fillPolygon(head);
    }

    /** Draws a white letter in the center of a cell (S for the start, C for the goal). */
    private void drawLetter(Graphics2D g2, Position p, String letter) {
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) Math.max(8, cellSize * (isHex() ? 0.9 : 0.6))));
        FontMetrics metrics = g2.getFontMetrics();
        int x = (int) Math.round(centerX(p) - metrics.stringWidth(letter) / 2.0);
        int y = (int) Math.round(centerY(p) + (metrics.getAscent() - metrics.getDescent()) / 2.0);
        g2.drawString(letter, x, y);
    }
}

package btndbrt.ui;

import btndbrt.model.CellType;

/** The drawing tools of the toolbar. */
public enum Tool {
    /** Draws normal cells. */
    NORMAL("Normál", CellType.NORMAL),
    /** Draws walls. */
    WALL("Fal", CellType.WALL),
    /** Draws swamps. */
    SWAMP("Mocsár", CellType.SWAMP),
    /** Draws one-way cells pointing right. */
    DIRECTIONAL("Egyirányú", CellType.DIRECTIONAL),
    /** Moves the start. */
    START("Start", null),
    /** Moves the goal. */
    GOAL("Cél", null);

    /** The text of the toolbar button. */
    private final String label;
    /** The cell type this tool draws, or null for the start and goal tools. */
    private final CellType cellType;

    /** The text of the toolbar button. */
    Tool(String label, CellType cellType) {
        this.label = label;
        this.cellType = cellType;
    }

    /** Returns the cell type this tool draws, or null for the start and goal tools. */
    public CellType getCellType() {
        return cellType;
    }

    /** Returns the text of the toolbar button. */
    @Override
    public String toString() {
        return label;
    }
}

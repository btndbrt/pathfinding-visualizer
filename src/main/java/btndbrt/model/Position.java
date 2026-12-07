package btndbrt.model;

import java.io.Serializable;

/**
 * A (row, column) coordinate on the grid, counted from 0 at the top left; a record, so equals and hashCode are generated.
 */
public record Position(int row, int col) implements Serializable {}

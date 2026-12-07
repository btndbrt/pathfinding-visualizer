package btndbrt.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * The direction of an arrow: an index (0 = right, then clockwise) out of 4 or 6 directions; immutable.
 */
public class Direction implements Serializable {
    /** The number of directions on the grid (4 or 6). */
    private final int maxDirId;
    /** The index of this direction. */
    private final int currentIdx;

    /**
     * Creates a direction; throws IllegalArgumentException if the index is out of range.
     */
    public Direction(int maxDirId, int currentIdx) {
        if (currentIdx < 0 || currentIdx >= maxDirId) {
            throw new IllegalArgumentException("Invalid direction index: " + currentIdx);
        }

        this.maxDirId = maxDirId;
        this.currentIdx = currentIdx;
    }

    /** Returns the number of directions on the grid. */
    public int getMaxDirId() {
        return maxDirId;
    }

    /** Returns the index of this direction. */
    public int getCurrentIdx() {
        return currentIdx;
    }

    /**
     * Returns the next direction clockwise as a new object; after the last one comes 0.
     */
    public Direction next() {
        return new Direction(maxDirId, (currentIdx + 1) % maxDirId);
    }

    /**
     * Two directions are equal if their number of directions and their index are equal.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }
        Direction other = (Direction) obj;
        return this.maxDirId == other.maxDirId && this.currentIdx == other.currentIdx;
    }

    /** Returns a hash code consistent with equals. */
    @Override
    public int hashCode() {
        return Objects.hash(maxDirId, currentIdx);
    }
}

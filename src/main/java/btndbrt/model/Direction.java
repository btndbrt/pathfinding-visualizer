package btndbrt.model;

import java.io.Serializable;
import java.util.Objects;

public class Direction implements Serializable {
    private final int maxDirId;
    private final int currentIdx;

    public Direction(int maxDirId, int currentIdx) {
        if (currentIdx < 0 || currentIdx >= maxDirId) {
            throw new IllegalArgumentException("Invalid direction index: " + currentIdx);
        }

        this.maxDirId = maxDirId;
        this.currentIdx = currentIdx;
    }

    public int getMaxDirId() {
        return maxDirId;
    }

    public int getCurrentIdx() {
        return currentIdx;
    }

    public Direction next() {
        return new Direction(maxDirId, (currentIdx + 1) % maxDirId);
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(maxDirId, currentIdx);
    }
}

package btndbrt.model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

public class DirectionTest {
    
    @Test
    void nextWrapsAround() {
        Direction dir4 = new Direction(4, 3);
        Direction dir4n = dir4.next();

        Direction dir6 = new Direction(6, 5);
        Direction dir6n = dir6.next();

        assertEquals(new Direction(4, 0), dir4n);
        assertEquals(new Direction(6, 0), dir6n);
    }

    @Test
    void nextDoesNotChangeOriginal() {
        Direction dir4 = new Direction(4, 3);
        dir4.next();

        Direction dir6 = new Direction(6, 5);
        dir6.next();

        assertEquals(new Direction(4, 3), dir4);
        assertEquals(new Direction(6, 5), dir6);
    }

    @Test
    void invalidIndexThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Direction(4, 4));
        assertThrows(IllegalArgumentException.class, () -> new Direction(6, 7));
        assertThrows(IllegalArgumentException.class, () -> new Direction(4, -1));
    }
}

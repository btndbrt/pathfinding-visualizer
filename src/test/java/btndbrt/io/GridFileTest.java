package btndbrt.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import btndbrt.model.CellType;
import btndbrt.model.Direction;
import btndbrt.model.Grid;
import btndbrt.model.HexGrid;
import btndbrt.model.Position;

/** Tests saving and loading grids (UC10 - UC12). */
public class GridFileTest {
    private File file;

    @BeforeEach
    void setUp() throws IOException {
        file = File.createTempFile("test", ".grid");
    }

    @AfterEach
    void tearDown() {
        file.delete();
    }

    @Test
    void testSaveAndLoad() throws IOException {
        Grid grid = new HexGrid(8, 6);
        grid.modifyCell(new Position(1, 1), CellType.WALL);
        grid.modifyCell(new Position(2, 2), CellType.SWAMP);
        grid.modifyCell(new Position(3, 3), CellType.DIRECTIONAL);
        grid.rotateDirection(new Position(3, 3));
        grid.moveStart(new Position(4, 1));
        GridFile.save(grid, file);

        Grid loaded = GridFile.load(file);
        assertEquals(HexGrid.class, loaded.getClass());
        assertEquals(8, loaded.getWidth());
        assertEquals(6, loaded.getHeight());
        assertEquals(CellType.WALL, loaded.getCell(new Position(1, 1)).getType());
        assertEquals(CellType.SWAMP, loaded.getCell(new Position(2, 2)).getType());
        assertEquals(new Direction(6, 1), loaded.getCell(new Position(3, 3)).getDirection());
        assertEquals(new Position(4, 1), loaded.getStartPos());
        assertEquals(new Position(5, 7), loaded.getGoalPos());
    }

    @Test
    void testLoadTextFile() throws IOException {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write("this is not a grid");
        }
        assertThrows(IOException.class, () -> GridFile.load(file));
    }

    @Test
    void testLoadOtherObject() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject("a serialized String, not a Grid");
        }
        assertThrows(IOException.class, () -> GridFile.load(file));
    }

    @Test
    void testWithExtension() {
        assertEquals("map.grid", GridFile.withExtension(new File("map")).getName());
        assertEquals("map.grid", GridFile.withExtension(new File("map.grid")).getName());
    }
}

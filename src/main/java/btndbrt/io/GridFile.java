package btndbrt.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

import btndbrt.model.Grid;

/** Saves and loads grids in .grid files with Java serialization. */
public final class GridFile {
    /** The extension of grid files, without the dot. */
    public static final String EXTENSION = "grid";

    /** No instances: the class only has static methods. */
    private GridFile() {
        // only static methods
    }

    /** Writes the grid into the file. */
    public static void save(Grid grid, File file) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(grid);
        }
    }

    /** Reads a grid from the file and checks it. */
    public static Grid load(File file) throws IOException {
        Grid grid;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            grid = (Grid) in.readObject();
        } catch (ClassNotFoundException e) {
            // the file contains an object of a class the program does not know
            throw new IOException("Not a grid file");
        } catch (ClassCastException e) {
            // the file contains some other object, not a Grid
            throw new IOException("Not a grid file");
        }
        if (grid == null || !grid.isValid()) {
            throw new IOException("Invalid grid");
        }
        return grid;
    }

    /** Returns the file with the .grid extension added, if it does not have it yet. */
    public static File withExtension(File file) {
        if (file.getName().toLowerCase().endsWith("." + EXTENSION)) {
            return file;
        }
        return new File(file.getParentFile(), file.getName() + "." + EXTENSION);
    }
}

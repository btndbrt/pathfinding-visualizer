package btndbrt.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JSlider;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.Timer;
import javax.swing.filechooser.FileNameExtensionFilter;

import btndbrt.algorithm.AlgorithmType;
import btndbrt.algorithm.SearchAlgorithm;
import btndbrt.io.GridFile;
import btndbrt.model.Grid;
import btndbrt.model.Position;
import btndbrt.model.SquareGrid;

/** The main window: menu bar, toolbar, the grid and the status bar. */
public class MainFrame extends JFrame {
    /** The beginning of the window title. */
    private static final String TITLE = "Útkereső vizualizáló";
    /** Width of the grid shown at startup. */
    private static final int DEFAULT_WIDTH = 30;
    /** Height of the grid shown at startup. */
    private static final int DEFAULT_HEIGHT = 20;
    /** Slowest speed in steps per second. */
    private static final int MIN_SPEED = 1;
    /** Fastest speed in steps per second. */
    private static final int MAX_SPEED = 50;
    /** Speed at startup in steps per second. */
    private static final int DEFAULT_SPEED = 10;

    /** The grid being edited and searched. */
    private Grid grid;
    /** The file of the grid, or null if it has not been saved yet. */
    private File currentFile = null;
    /** True if the grid has changed since it was last saved. */
    private boolean modified = false;
    /** The current state; decides which buttons and menu items are enabled. */
    private AppState state;
    /** The selected drawing tool. */
    private Tool tool = Tool.WALL;
    /** The current search, or null in the editing state. */
    private SearchAlgorithm search = null;
    /** The type of the current search; can differ from the selected one after a search. */
    private AlgorithmType searchType = null;

    /** Draws the grid and reports clicks. */
    private final GridPanel gridPanel;
    /** The status bar at the bottom of the window. */
    private final JLabel statusLabel = new JLabel();
    /** Selects the algorithm of the next search. */
    private final JComboBox<AlgorithmType> algorithmBox = new JComboBox<>(AlgorithmType.values());
    /** Starts or continues the animated search. */
    private final JButton startButton = new JButton("Indítás");
    /** Pauses the animation. */
    private final JButton pauseButton = new JButton("Szünet");
    /** Does one step of the search. */
    private final JButton stepButton = new JButton("Lépés");
    /** Stops the search and removes its colors. */
    private final JButton stopButton = new JButton("Leállítás");
    /** Sets the speed of the animation in steps per second. */
    private final JSlider speedSlider = new JSlider(MIN_SPEED, MAX_SPEED, DEFAULT_SPEED);
    /** Shows the selected speed next to the slider. */
    private final JLabel speedLabel = new JLabel();
    /** Fájl -> Új pálya; disabled during a search. */
    private final JMenuItem newItem = new JMenuItem("Új pálya");
    /** Fájl -> Megnyitás; disabled during a search. */
    private final JMenuItem openItem = new JMenuItem("Megnyitás");
    /** Szerkesztés -> Keresés eredményének törlése; enabled only after a search. */
    private final JMenuItem clearResultItem = new JMenuItem("Keresés eredményének törlése");
    /** Szerkesztés -> Pálya törlése; disabled during a search. */
    private final JMenuItem clearGridItem = new JMenuItem("Pálya törlése");
    /** Calls doStep() regularly while the search is running. */
    private final Timer timer;

    /** Builds the window with a 30 x 20 square grid, in the editing state. */
    public MainFrame() {
        super(TITLE);
        grid = new SquareGrid(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        gridPanel = new GridPanel(grid);
        gridPanel.setCellClickListener(this::cellClicked);
        timer = new Timer(1000 / DEFAULT_SPEED, e -> doStep());

        setJMenuBar(createMenuBar());
        add(createToolBar(), BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);

        // closing the window works like Fájl -> Kilépés, so unsaved changes are asked about
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            /** Closing the window works like Fájl -> Kilépés. */
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });

        setAppState(AppState.EDITING);
        pack();
        setLocationRelativeTo(null);
    }

    /** Returns the menu bar with the Fájl and Szerkesztés menus. */
    private JMenuBar createMenuBar() {
        JMenu fileMenu = new JMenu("Fájl");
        JMenuItem saveItem = new JMenuItem("Mentés");
        JMenuItem saveAsItem = new JMenuItem("Mentés másként");
        JMenuItem exitItem = new JMenuItem("Kilépés");
        newItem.addActionListener(e -> newGrid());
        openItem.addActionListener(e -> openFile());
        saveItem.addActionListener(e -> save());
        saveAsItem.addActionListener(e -> saveAs());
        exitItem.addActionListener(e -> exit());
        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        JMenu editMenu = new JMenu("Szerkesztés");
        clearResultItem.addActionListener(e -> clearSearch());
        clearGridItem.addActionListener(e -> clearGrid());
        editMenu.add(clearResultItem);
        editMenu.add(clearGridItem);

        JMenuBar bar = new JMenuBar();
        bar.add(fileMenu);
        bar.add(editMenu);
        return bar;
    }

    /** Returns the toolbar with the drawing tools, the algorithm list,. */
    private JToolBar createToolBar() {
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        // drawing tools: only one can be selected at a time
        ButtonGroup toolGroup = new ButtonGroup();
        for (Tool t : Tool.values()) {
            JToggleButton button = new JToggleButton(t.toString(), t == tool);
            button.addActionListener(e -> tool = t);
            toolGroup.add(button);
            toolBar.add(button);
        }
        toolBar.addSeparator();

        toolBar.add(new JLabel("Algoritmus: "));
        algorithmBox.setMaximumSize(algorithmBox.getPreferredSize());
        toolBar.add(algorithmBox);
        toolBar.addSeparator();

        startButton.addActionListener(e -> startSearch());
        pauseButton.addActionListener(e -> pauseSearch());
        stepButton.addActionListener(e -> stepSearch());
        stopButton.addActionListener(e -> clearSearch());
        toolBar.add(startButton);
        toolBar.add(pauseButton);
        toolBar.add(stepButton);
        toolBar.add(stopButton);
        toolBar.addSeparator();

        toolBar.add(new JLabel("Sebesség: "));
        speedSlider.setMaximumSize(new Dimension(150, speedSlider.getPreferredSize().height));
        speedSlider.addChangeListener(e -> updateSpeed());
        toolBar.add(speedSlider);
        toolBar.add(speedLabel);
        updateSpeed();
        return toolBar;
    }

    // ----- States -----

    /** Changes the state and enables only the buttons and menu items that can be used in it (UC6, UC7). */
    private void setAppState(AppState newState) {
        state = newState;
        boolean searching = state == AppState.RUNNING || state == AppState.PAUSED;
        boolean finished = state == AppState.DONE || state == AppState.NO_PATH;

        startButton.setEnabled(state != AppState.RUNNING);
        pauseButton.setEnabled(state == AppState.RUNNING);
        stepButton.setEnabled(state == AppState.EDITING || state == AppState.PAUSED);
        stopButton.setEnabled(searching);
        algorithmBox.setEnabled(!searching);
        newItem.setEnabled(!searching);
        openItem.setEnabled(!searching);
        clearGridItem.setEnabled(!searching);
        clearResultItem.setEnabled(finished);
        updateStatus();
    }

    /** Shows the state and the data of the search in the status bar, for example: Kész - Dijkstra | úthossz: 34 lépés | költség: 46 | feldolgozott mezők: 212. */
    private void updateStatus() {
        StringBuilder text = new StringBuilder(state.toString());
        if (search != null) {
            text.append(" - ").append(searchType);
            if (state == AppState.DONE) {
                text.append(" | úthossz: ").append(search.getPathLength()).append(" lépés");
                text.append(" | költség: ").append(search.getPathCost());
            }
            text.append(" | feldolgozott mezők: ").append(search.getProcessedCount());
        }
        statusLabel.setText(text.toString());
    }

    /** Applies the value of the slider to the timer and shows it next to the slider. */
    private void updateSpeed() {
        int speed = speedSlider.getValue();
        timer.setDelay(1000 / speed);
        speedLabel.setText(" " + speed + " lépés/s");
    }

    // ----- Search (UC7 - UC9) -----

    /** Creates a new search with the selected algorithm and shows it on the grid. */
    private void createSearch() {
        searchType = (AlgorithmType) algorithmBox.getSelectedItem();
        search = searchType.create(grid);
        gridPanel.setSearch(search);
    }

    /** Indítás: continues a paused search, otherwise starts a new one from the beginning. */
    private void startSearch() {
        if (state != AppState.PAUSED) {
            createSearch();
        }
        setAppState(AppState.RUNNING);
        timer.start();
    }

    /** Szünet: stops the timer, the current state of the search stays visible. */
    private void pauseSearch() {
        timer.stop();
        setAppState(AppState.PAUSED);
    }

    /** Lépés: does exactly one step, then the search is paused (unless it has finished). */
    private void stepSearch() {
        if (state == AppState.EDITING) {
            createSearch();
        }
        setAppState(AppState.PAUSED);
        doStep();
    }

    /** Leállítás and Keresés eredményének törlése: removes the search and its colors. */
    private void clearSearch() {
        timer.stop();
        search = null;
        searchType = null;
        gridPanel.setSearch(null);
        setAppState(AppState.EDITING);
    }

    /** Does one step of the search and handles its end. */
    private void doStep() {
        if (search == null) {
            return;
        }
        boolean canContinue = search.step();
        gridPanel.setSearch(search);
        if (canContinue) {
            updateStatus();
            return;
        }
        timer.stop();
        if (search.getStatus() == SearchAlgorithm.Status.FOUND) {
            setAppState(AppState.DONE);
        } else {
            setAppState(AppState.NO_PATH);
            JOptionPane.showMessageDialog(this, "A célmező a startmezőből nem érhető el.",
                    "Nincs út", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // ----- Editing (UC2 - UC5) -----

    /** Applies the selected tool (left button) or rotates a directional cell (right button). */
    private void cellClicked(Position p, boolean rightButton) {
        // the grid must not change while a search is running or paused
        if (state == AppState.RUNNING || state == AppState.PAUSED) {
            return;
        }

        boolean changed;
        if (rightButton) {
            changed = grid.rotateDirection(p);
        } else if (tool == Tool.START) {
            changed = grid.moveStart(p);
        } else if (tool == Tool.GOAL) {
            changed = grid.moveGoal(p);
        } else {
            changed = grid.modifyCell(p, tool.getCellType());
        }

        if (changed) {
            modified = true;
            clearSearch();
        }
    }

    /** Pálya törlése (UC5): after confirmation every cell becomes normal. */
    private void clearGrid() {
        int answer = JOptionPane.showConfirmDialog(this, "Biztosan törli a pályát? Minden mező normál lesz.",
                "Pálya törlése", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            grid.clearGrid();
            modified = true;
            clearSearch();
        }
    }

    /** Új pálya (UC1): asks about unsaved changes, then shows the new grid dialog. */
    private void newGrid() {
        if (!confirmUnsaved()) {
            return;
        }
        Grid newGrid = new NewGridDialog(this).showDialog();
        if (newGrid != null) {
            setGrid(newGrid, null);
        }
    }

    /** Replaces the current grid after Új pálya or Megnyitás; file is null for a new grid. */
    private void setGrid(Grid newGrid, File file) {
        grid = newGrid;
        currentFile = file;
        gridPanel.setGrid(newGrid);
        modified = false;
        clearSearch();
    }

    // ----- Files (UC10 - UC13) -----

    /** Returns a file chooser that shows only .grid files, opened in the folder of the current file. */
    private JFileChooser createFileChooser() {
        JFileChooser chooser = new JFileChooser(currentFile);
        chooser.setFileFilter(new FileNameExtensionFilter("Pályafájlok (*." + GridFile.EXTENSION + ")",
                GridFile.EXTENSION));
        chooser.setAcceptAllFileFilterUsed(false);
        return chooser;
    }

    /** Megnyitás (UC12): loads a grid from a file. */
    private void openFile() {
        if (!confirmUnsaved()) {
            return;
        }
        JFileChooser chooser = createFileChooser();
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            setGrid(GridFile.load(file), file);
        } catch (IOException e) {
            // the old grid stays unchanged
            JOptionPane.showMessageDialog(this, "A fájl nem olvasható, vagy nem érvényes pályafájl:\n" + file,
                    "Hiba", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Mentés: overwrites the current file, or works like Mentés másként if there is no file yet. */
    private boolean save() {
        if (currentFile == null) {
            return saveAs();
        }
        return writeFile(currentFile);
    }

    /** Returns true if the grid was saved. */
    private boolean saveAs() {
        JFileChooser chooser = createFileChooser();
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File file = GridFile.withExtension(chooser.getSelectedFile());
        if (file.exists()) {
            int answer = JOptionPane.showConfirmDialog(this, "A fájl már létezik. Felülírja?\n" + file,
                    "Mentés másként", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        return writeFile(file);
    }

    /** Saves the grid into the file and shows an error message if it fails. */
    private boolean writeFile(File file) {
        try {
            GridFile.save(grid, file);
            currentFile = file;
            modified = false;
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "A mentés nem sikerült:\n" + file,
                    "Hiba", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /** Asks about unsaved changes before Új pálya, Megnyitás and Kilépés. */
    private boolean confirmUnsaved() {
        if (!modified) {
            return true;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "A pálya változásai nincsenek elmentve. Szeretné elmenteni?",
                "Mentetlen változások", JOptionPane.YES_NO_CANCEL_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            return save();
        }
        return answer == JOptionPane.NO_OPTION;
    }

    /** Kilépés (UC13): asks about unsaved changes, then closes the program. */
    private void exit() {
        if (confirmUnsaved()) {
            timer.stop();
            dispose();
            System.exit(0);
        }
    }
}

# Pathfinding Visualizer

A Java desktop application that visualizes how pathfinding algorithms work on an editable grid.

![Dijkstra paused in a maze](docs/images/paused-maze.png)

## Features

- Supported algorithms: BFS, DFS and Dijkstra
- Grid types: square and hexagonal
- Cell types: wall, swamp (costs 5) and one-way
- Editable grid: draw cells with the mouse, move the start and goal, rotate one-way cells
- Step-by-step animation: start, stop, pause, step or control the speed of the search
- Results: highlight the path found; show path length, cost and number of processed cells
- Save and load: grids are stored as `.grid` files

## Algorithms

| Algorithm                  | What does it find?                                                 |
|----------------------------|--------------------------------------------------------------------|
| Breadth-first search (BFS) | The path with the fewest steps. It ignores the costs of the cells, so with swamps it is not necessarily the cheapest. |
| Depth-first search (DFS)   | Some path that is usually neither the shortest nor the cheapest. It ignores the costs of the cells. |
| Dijkstra                   | The cheapest path.                                                 |

If there are several equally good paths, any of them can be shown. On the same grid BFS cuts through the swamp
(fewer steps, higher cost), while Dijkstra goes around it (more steps, lower cost):

| BFS: 29 steps, cost 69 | Dijkstra: 41 steps, cost 41 |
|------------------------|-----------------------------|
| ![BFS cuts through the swamp](docs/images/bfs-swamp.png) | ![Dijkstra goes around the swamp](docs/images/dijkstra-swamp.png) |

The algorithms work the same way on the hexagonal grid:

![Dijkstra on a hexagonal grid](docs/images/hex-dijkstra.png)

## Requirements

- JDK 21 (check with `java -version`)
- Maven 3.9+ (check with `mvn -version`)

## Build and run

```bash
mvn package
java -jar target/pathfinding-visualizer-1.0.jar
```

## Usage

The user interface is in Hungarian. The labels are written in *italics*, with their English meaning in brackets.

### The main window

- Menu:
  - *Fájl* (File): *Új pálya* (New grid), *Megnyitás* (Open), *Mentés* (Save), *Mentés másként* (Save as), *Kilépés* (Exit)
  - *Szerkesztés* (Edit): *Keresés eredményének törlése* (Clear search result), *Pálya törlése* (Clear grid)
- Toolbar: the drawing tools, the algorithm selector, the *Indítás* (Start), *Szünet* (Pause), *Lépés* (Step)
  and *Leállítás* (Stop) buttons and the speed slider
- Status bar: the state of the program and the data of the search

Buttons and menu items that cannot be used in the current state are disabled. The grid always fills the window
and the cells are resized together with it.

### The grid

The grid is a rectangle of cells, 5-60 cells wide and 5-40 cells high, with exactly one start and one goal.

- **Square grid:** every cell has 4 neighbours (right, down, left, up), there are no diagonal steps.
- **Hexagonal grid:** every cell has 6 neighbours, odd rows are shifted half a cell to the right.

The cost of a step is the cost of the cell it steps onto.

| Cell         | Color                     | Cost of stepping onto it |
|--------------|---------------------------|--------------------------|
| Normal       | white                     | 1                        |
| Wall         | dark gray                 | cannot be entered        |
| Swamp        | brown                     | 5                        |
| One-way      | light blue with an arrow  | 1, can only be left in the direction of the arrow |
| Start / Goal | green "S" / red "C"       | - / 1                    |

A one-way cell can be entered from any neighbour, but it can only be left in the direction of its arrow.
If the arrow points to the edge of the grid or to a wall, the search cannot continue from that cell.

![One-way cells](docs/images/one-way-cells.png)

### Creating and editing a grid

1. **New grid:** *Fájl -> Új pálya*, choose a square (*Négyzetrács*) or hexagonal (*Hatszögrács*) grid and its size.
   Every cell of the new grid is normal, the start is in the top left and the goal in the bottom right corner.
   At startup a 30 x 20 square grid is shown.
2. **Draw cells:** choose *Normál* (Normal), *Fal* (Wall), *Mocsár* (Swamp) or *Egyirányú* (One-way) in the
   toolbar and click on a cell with the left mouse button. The start and the goal cannot be overwritten.
3. **Move the start or goal:** choose *Start* or *Cél* (Goal) and click on a cell. The old place becomes a normal
   cell, and so does the new place if it was a wall, swamp or one-way cell. The start cannot be put on the goal
   and the other way round.
4. **Turn an arrow:** a new one-way cell points to the right. A right click on it turns the arrow clockwise
   to the next direction (4 directions on a square grid, 6 on a hexagonal grid).
5. **Clear the grid:** *Szerkesztés -> Pálya törlése* makes every cell normal after a confirmation. The start,
   the goal, the grid type and the size stay the same.

The grid cannot be edited while a search is running or paused. Editing the grid after a finished search clears
the result.

### Searching

Choose an algorithm (*Szélességi keresés* = BFS, *Mélységi keresés* = DFS, *Dijkstra*) and use the buttons.
The search always starts from the start cell. In one step the algorithm takes a waiting cell, processes it and
adds its neighbours to the waiting cells.

| Button               | When it can be used          | What it does |
|----------------------|------------------------------|--------------|
| *Indítás* (Start)    | Editing, Paused, Done, No path | starts or continues the animated search; after Done or No path it starts again from the beginning |
| *Szünet* (Pause)     | Running                      | stops the animation, the current state stays visible |
| *Lépés* (Step)       | Editing, Paused              | does exactly one step, then the search is Paused (or Done / No path if it ended) |
| *Leállítás* (Stop)   | Running, Paused              | cancels the search, clears the colouring and goes back to Editing |

- The speed slider sets 1-50 steps per second (10 by default) and can be changed at any time.
- The algorithm can only be changed in the Editing, Done and No path states.
- New grid, Open and Clear grid are disabled during a search.

Colours during the search: yellow cells are waiting, purple cells are processed, the path found is orange.
Swamps are shown in a darker shade.

The status bar shows the state: *Szerkesztés* (Editing), *Keresés fut* (Running), *Szüneteltetve* (Paused),
*Kész* (Done, the goal was found) or *Nincs út* (No path, the goal cannot be reached). During the search it also
shows the algorithm and the number of processed cells.

### Results

When the goal is reached, the path is shown in orange and the status bar shows its length (in steps), its cost
and the number of processed cells, for example:

```
Kész - Dijkstra | úthossz: 41 lépés | költség: 41 | feldolgozott mezők: 436
```

If the goal cannot be reached, the search stops after processing every reachable cell, and a message says that
the goal cannot be reached from the start. The processed cells stay coloured.

*Szerkesztés -> Keresés eredményének törlése* removes the colouring and the path and goes back to Editing.
The result is also cleared when the grid is edited or a new search is started.

### Saving and loading

Only the grid is saved (grid type, size, cells, start and goal), not the state of the search or the selected
algorithm. There is no automatic saving.

- *Mentés* (Save) works like Save as if the grid has no file yet, otherwise it overwrites the current file.
- *Mentés másként* (Save as) shows a file chooser with `.grid` files. The extension is added automatically,
  and overwriting an existing file has to be confirmed.
- *Megnyitás* (Open) replaces the current grid with the one in the file. If the file cannot be read or is not
  a valid grid file, an error message is shown and the current grid is kept.

If saving fails, an error message is shown and the grid stays unsaved. If the grid has unsaved changes,
the program asks whether to save them before New grid, Open and Exit (Yes: save and continue, No: continue
without saving, Cancel: do nothing).

### Example grids

The `examples` folder contains grids that show the differences between the algorithms
(open them with *Fájl -> Megnyitás*):

| File                 | What it shows |
|----------------------|---------------|
| `1_mocsar.grid`      | A big swamp between start and goal: BFS goes through it, Dijkstra goes around it. |
| `2_labirintus.grid`  | A maze with some loops and a swamp patch. |
| `3_egyiranyu.grid`   | One-way cells: the direct gaps point backwards, only one gate leads through. |
| `4_nincs_ut.grid`    | The goal is walled in, the only opening is a one-way cell pointing outwards: no path. |
| `5_hatszog.grid`     | Hexagonal grid with a swamp river, bridges, rocks and a one-way gate. |
| `6_nyilt_terep.grid` | Start and goal are close, but DFS takes a very long detour. |

Results of the three algorithms on these grids (path length in steps / cost / processed cells):

| File                 | BFS            | DFS              | Dijkstra       |
|----------------------|----------------|------------------|----------------|
| `1_mocsar.grid`      | 29 / 69 / 380  | 441 / 881 / 443  | 41 / 41 / 436  |
| `2_labirintus.grid`  | 114 / 174 / 346 | 198 / 198 / 471 | 130 / 130 / 361 |
| `3_egyiranyu.grid`   | 34 / 34 / 315  | 286 / 286 / 318  | 34 / 34 / 318  |
| `4_nincs_ut.grid`    | no path / 192  | no path / 192    | no path / 192  |
| `5_hatszog.grid`     | 42 / 50 / 844  | 730 / 898 / 780  | 45 / 45 / 875  |
| `6_nyilt_terep.grid` | 12 / 12 / 235  | 546 / 546 / 559  | 12 / 12 / 251  |

## Design

The program uses a Swing graphical user interface. The grid types, cell types and algorithms are independent
from each other: the algorithms only ask the grid for the neighbours of a cell, so they work without changes on
both grid types and with every cell type. The visualization is drawn with the `Graphics` class. Grids are saved
using Java serialization.

Apart from `Main`, the classes are in four packages:

| Package     | Class                          | Responsibility |
|-------------|--------------------------------|----------------|
| -           | `Main`                         | Entry point, opens the main window. |
| `model`     | `Grid`                         | Abstract grid: stores the cells, the start and the goal, enforces the editing rules and applies the rules of walls and one-way cells when the neighbours are determined (`filterNeighbours`). |
| `model`     | `SquareGrid`                   | Square grid: the 4 neighbours of a cell. |
| `model`     | `HexGrid`                      | Hexagonal grid (odd rows shifted to the right): the 6 neighbours of a cell. |
| `model`     | `Cell`                         | A cell: its type and, for a one-way cell, the direction of its arrow. |
| `model`     | `CellType`                     | The cell types with their cost and whether they can be entered. |
| `model`     | `Direction`                    | The direction of an arrow: an index (0 = right, then clockwise) out of 4 or 6 directions. Immutable. |
| `model`     | `Position`                     | A (row, column) coordinate. A record, so it has `equals` and `hashCode`. |
| `algorithm` | `SearchAlgorithm`              | Abstract search that runs step by step: one step processes one waiting cell. Stores the processed and waiting cells, the parents and the path. |
| `algorithm` | `BreadthFirstSearch`           | BFS: the waiting cells are in a queue (FIFO). |
| `algorithm` | `DepthFirstSearch`             | DFS: the waiting cells are in a stack. |
| `algorithm` | `Dijkstra`                     | Dijkstra: the waiting cells are in a priority queue ordered by cost. |
| `algorithm` | `Dijkstra.Entry`               | A cell in the priority queue with the cost it was added with. |
| `algorithm` | `SearchAlgorithm.Status`       | The state of the search: running, goal found or no path. |
| `algorithm` | `AlgorithmType`                | The selectable algorithms; creates a search of the selected type. |
| `io`        | `GridFile`                     | Saving and loading grids with Java serialization, checking the loaded grid. |
| `ui`        | `MainFrame`                    | The main window and the controller: menu, toolbar, status bar, states, editing, controlling the search and file handling. |
| `ui`        | `GridPanel`                    | Draws the grid and the search with `Graphics` and turns mouse clicks into cell positions. |
| `ui`        | `GridPanel.CellClickListener`  | Interface through which the panel reports clicks on cells. |
| `ui`        | `NewGridDialog`                | Dialog for choosing the type and size of a new grid. |
| `ui`        | `AppState`                     | The states of the program as they appear in the status bar. |
| `ui`        | `Tool`                         | The drawing tools of the toolbar. |

The attributes and methods are described with Javadoc comments in the source code.

### Class diagrams

The diagrams show the classes of each package with their most important attributes and methods. Getters, setters
and helper methods are left out, classes from other packages are shown only by name in gray, and underlined
methods are static.

<details>
<summary><code>model</code></summary>

![Class diagram of the model package](docs/images/diagram-model.png)
</details>

<details>
<summary><code>algorithm</code></summary>

![Class diagram of the algorithm package](docs/images/diagram-algorithm.png)
</details>

<details>
<summary><code>ui</code></summary>

![Class diagram of the ui package](docs/images/diagram-ui.png)
</details>

The `io` package contains only `GridFile`, with the static methods `save(grid, file)` and `load(file)`.

[Original model design](docs/model-class-diagram.svg): the class diagram of the model made before the implementation.

## Tests

The 33 JUnit 5 tests in 7 test classes check the program on small grids with known results.

```bash
mvn test
```

| Test class               | What it checks |
|--------------------------|----------------|
| `DirectionTest`          | turning the arrow of a one-way cell, wrapping around, invalid index |
| `GridTest`               | new grid, size limits, start/goal rules, one-way cells, clearing the grid |
| `SquareGridTest`         | neighbours on a square grid (inner cell, edge, corner, walls, one-way cells) |
| `HexGridTest`            | neighbours on a hexagonal grid (even and odd rows, edge, corners, one-way cells) |
| `BreadthFirstSearchTest` | path and cost of BFS, the first step, unreachable goal, hexagonal grid |
| `SearchAlgorithmTest`    | paths of DFS and Dijkstra, unreachable goal for every algorithm, one-way cells, Dijkstra on a hexagonal grid |
| `GridFileTest`           | saving and loading, invalid files, adding the extension |

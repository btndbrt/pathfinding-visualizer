# Pathfinding Visualizer

A Java desktop application that visualizes how pathfinding algorithms work on an editable grid.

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
| Breadth-first search (BFS) | The path with the fewest steps. It ignores the costs of the cells. |
| Depth-first search (DFS)   | Some path that is usually neither the shortest nor the cheapest. It ignores the costs of the cells. |
| Dijkstra                   | The cheapest path.                                                 |

## Requirements

- JDK 21 (check with `java -version`)
- Maven 3.9+ (check with `mvn -version`)

## Build and run

```bash
mvn package
java -jar target/pathfinding-visualizer-1.0.jar
```

## Documentation

- The classes, attributes and methods are described with Javadoc comments in the source code.
- [Original model design](docs/model-class-diagram.svg) - the class diagram of the model made before the implementation

## Usage

1. **Create a grid:** *Fájl -> Új pálya*, choose square or hexagonal grid and the size (5-60 x 5-40).
   At startup a 30 x 20 square grid is shown.
2. **Draw:** choose a tool in the toolbar and click on a cell with the left mouse button.
   - *Normál*, *Fal*, *Mocsár*, *Egyirányú*: change the type of the cell (the start and the goal cannot be overwritten)
   - *Start*, *Cél*: move the start or the goal
   - right click on a one-way cell turns its arrow clockwise
3. **Search:** choose an algorithm and press *Indítás*. *Szünet* pauses, *Lépés* does one step,
   *Leállítás* stops the search. The slider sets the speed (1-50 steps per second).
   - yellow: waiting cells, purple: processed cells, orange: the path found
   - the status bar shows the path length, its cost and the number of processed cells
4. **Save and load:** *Fájl -> Mentés / Mentés másként / Megnyitás* (`.grid` files).

| Cell        | Color                     | Cost of stepping onto it |
|-------------|---------------------------|--------------------------|
| Normal      | white                     | 1                        |
| Wall        | dark gray                 | cannot be entered        |
| Swamp       | brown                     | 5                        |
| One-way     | light blue with an arrow  | 1, can only be left in the direction of the arrow |
| Start / Goal| green "S" / red "C"       | - / 1                    |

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

## Design

The program uses a Swing graphical user interface. The grid types, cell types and algorithms are completely independent from each other. This way each algorithm works without changes on both grid types and every cell type. The visualization is drawn with the `Graphics` class. Grids are saved using Java serialization.

Packages:

- `model`: the grid (`Grid`, `SquareGrid`, `HexGrid`), cells and positions
- `algorithm`: the search algorithms; `SearchAlgorithm.step()` does one step, so the GUI can animate it
- `io`: saving and loading (`GridFile`)
- `ui`: the Swing GUI (`MainFrame`, `GridPanel`, `NewGridDialog`)

## Tests

```bash
mvn test
```

| Test class          | What it checks |
|---------------------|----------------|
| `GridTest`          | new grid, size limits, start/goal rules, one-way cells, clearing the grid |
| `SquareGridTest`    | neighbours on a square grid (inner cell, edge, corner, walls, one-way cells) |
| `HexGridTest`       | neighbours on a hexagonal grid (even and odd rows, edge, corners, one-way cells) |
| `DirectionTest`     | turning the arrow of a one-way cell, invalid index |
| `BreadthFirstSearchTest` | path and cost of BFS, the first step, unreachable goal, hexagonal grid |
| `SearchAlgorithmTest` | paths of DFS and Dijkstra, unreachable goal for every algorithm, one-way cells |
| `GridFileTest`      | saving and loading, invalid files |

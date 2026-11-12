# Pathfinding Visualizer

A Java desktop application that visualizes how pathfinding algorithms work on an editable grid.

Status: in development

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
java -jar target/*.jar
```

## Usage

TODO

## Design

The program uses a Swing graphical user interface. The grid types, cell types and algorithms are completely independent from each other. This way each algorithm works without changes on both grid types and every cell type. The visualization is drawn with the `Graphics` class. Grids are saved using Java serialization.

## Tests

TODO

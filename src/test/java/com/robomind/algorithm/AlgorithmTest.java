package com.robomind.algorithm;

import com.robomind.exception.InvalidGridException;
import com.robomind.exception.PathNotFoundException;
import com.robomind.model.Grid;
import com.robomind.model.Position;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AlgorithmTest {

    // ---- small mazes used by the tests ----

    // 5 x 5, two walls on the diagonal. The shortest path has 8 moves.
    private Grid smallMaze() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(4, 4));
        grid.addObstacle(new Position(1, 1));
        grid.addObstacle(new Position(2, 2));
        return grid;
    }

    // 10 x 10 with two walls. Good for comparing how many cells are explored.
    private Grid bigMaze() throws Exception {
        Grid grid = new Grid(10, 10);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(9, 9));
        for (int r = 2; r <= 7; r++) {
            grid.addObstacle(new Position(r, 4));
        }
        for (int c = 5; c <= 8; c++) {
            grid.addObstacle(new Position(5, c));
        }
        return grid;
    }

    // The straight way (row 0) is "mud": every cell costs 10.
    private Grid muddyMaze() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(0, 4));
        grid.setCost(new Position(0, 1), 10);
        grid.setCost(new Position(0, 2), 10);
        grid.setCost(new Position(0, 3), 10);
        return grid;
    }

    // The goal is closed in by walls: there is no path.
    private Grid blockedMaze() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(4, 4));
        grid.addObstacle(new Position(3, 4));
        grid.addObstacle(new Position(4, 3));
        return grid;
    }

    private List<PathfindingAlgorithm> allAlgorithms() {
        return List.of(new BFSAlgorithm(), new DFSAlgorithm(),
                new DijkstraAlgorithm(), new AStarAlgorithm());
    }

    private int totalCost(Grid grid, PathResult result) {
        int total = 0;
        for (int i = 1; i < result.getPath().size(); i++) {
            total += grid.getCell(result.getPath().get(i)).getCost();
        }
        return total;
    }

    // ---- the tests ----

    @Test
    void everyAlgorithmReachesTheGoal() throws Exception {
        Grid grid = smallMaze();
        // POLYMORPHISM: one loop, four different algorithms
        for (PathfindingAlgorithm algorithm : allAlgorithms()) {
            PathResult result = algorithm.findPath(grid);
            List<Position> path = result.getPath();

            assertEquals(grid.getStart(), path.get(0), algorithm.getName() + " start");
            assertEquals(grid.getGoal(), path.get(path.size() - 1), algorithm.getName() + " goal");
        }
    }

    @Test
    void everyPathMovesOneCellAtATimeAndAvoidsWalls() throws Exception {
        Grid grid = bigMaze();
        for (PathfindingAlgorithm algorithm : allAlgorithms()) {
            List<Position> path = algorithm.findPath(grid).getPath();

            for (int i = 0; i < path.size(); i++) {
                assertTrue(grid.isWalkable(path.get(i)), algorithm.getName() + " went into a wall");
                if (i > 0) {
                    int distance = Math.abs(path.get(i).getRow() - path.get(i - 1).getRow())
                            + Math.abs(path.get(i).getCol() - path.get(i - 1).getCol());
                    assertEquals(1, distance, algorithm.getName() + " jumped");
                }
            }
        }
    }

    @Test
    void bfsFindsTheShortestPath() throws Exception {
        PathResult result = new BFSAlgorithm().findPath(smallMaze());

        assertEquals(8, result.getPathLength());
    }

    @Test
    void dijkstraAndAStarFindTheCheapestPath() throws Exception {
        Grid grid = muddyMaze();

        PathResult dijkstra = new DijkstraAlgorithm().findPath(grid);
        PathResult aStar = new AStarAlgorithm().findPath(grid);
        PathResult bfs = new BFSAlgorithm().findPath(grid);

        assertEquals(6, totalCost(grid, dijkstra)); // goes around the mud
        assertEquals(6, totalCost(grid, aStar));
        assertTrue(totalCost(grid, bfs) > 6, "BFS counts steps, not cost, so it walks through the mud");
    }

    @Test
    void aStarExploresFewerCellsThanBfs() throws Exception {
        Grid grid = bigMaze();

        PathResult bfs = new BFSAlgorithm().findPath(grid);
        PathResult aStar = new AStarAlgorithm().findPath(grid);

        assertEquals(bfs.getPathLength(), aStar.getPathLength()); // same quality
        assertTrue(aStar.getNodesExplored() < bfs.getNodesExplored(),
                "A* should look at fewer cells than BFS");
    }

    @Test
    void noPathThrowsPathNotFoundException() throws Exception {
        Grid grid = blockedMaze();
        for (PathfindingAlgorithm algorithm : allAlgorithms()) {
            assertThrows(PathNotFoundException.class, () -> algorithm.findPath(grid));
        }
    }

    @Test
    void missingGoalThrowsInvalidGridException() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0)); // no goal

        assertThrows(InvalidGridException.class, () -> new BFSAlgorithm().findPath(grid));
    }

    @Test
    void analyzerGivesOneEntryForEachAlgorithm() throws Exception {
        List<ComparisonEntry> entries = new PerformanceAnalyzer().compare(bigMaze());

        assertEquals(4, entries.size());
        for (ComparisonEntry entry : entries) {
            assertTrue(entry.isPathFound(), entry.getAlgorithmName() + " should find a path");
        }
    }

    @Test
    void analyzerMarksAnAlgorithmThatFoundNoPath() throws Exception {
        List<ComparisonEntry> entries = new PerformanceAnalyzer().compare(blockedMaze());

        for (ComparisonEntry entry : entries) {
            assertEquals(false, entry.isPathFound());
        }
    }
}
package com.robomind.algorithm;

import com.robomind.exception.InvalidGridException;
import com.robomind.exception.PathNotFoundException;
import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * PerformanceAnalyzer = runs ALL algorithms on the same maze and measures
 * them, so we can compare them fairly.
 *
 * OOP: POLYMORPHISM - the list holds the INTERFACE type, and one loop runs
 * every algorithm in the same way.
 * OOP: COMPOSITION - the analyzer "has" a list of algorithms.
 */
public class PerformanceAnalyzer {

    // The first runs are slower (Java is "warming up"), so we do not count them.
    private static final int WARM_UP_RUNS = 5;
    // We measure the time many times and take the average, so the number is fair.
    private static final int TIMED_RUNS = 20;

    private final List<PathfindingAlgorithm> algorithms = new ArrayList<>();

    public PerformanceAnalyzer() {
        algorithms.add(new BFSAlgorithm());
        algorithms.add(new DFSAlgorithm());
        algorithms.add(new DijkstraAlgorithm());
        algorithms.add(new AStarAlgorithm());
    }

    // Run every algorithm on the grid. One entry (one table row) for each.
    public List<ComparisonEntry> compare(Grid grid) throws InvalidGridException {
        grid.validateForSearch(); // start and goal must be set
        List<ComparisonEntry> entries = new ArrayList<>();
        for (PathfindingAlgorithm algorithm : algorithms) {
            entries.add(measure(algorithm, grid));
        }
        return entries;
    }

    private ComparisonEntry measure(PathfindingAlgorithm algorithm, Grid grid)
            throws InvalidGridException {
        try {
            PathResult result = algorithm.findPath(grid); // the path, and the nodes explored

            for (int i = 0; i < WARM_UP_RUNS; i++) {
                algorithm.findPath(grid); // warm-up: result is thrown away
            }
            long totalNanos = 0;
            for (int i = 0; i < TIMED_RUNS; i++) {
                totalNanos += algorithm.findPath(grid).getExecutionTimeNanos();
            }
            double averageMillis = totalNanos / (double) TIMED_RUNS / 1_000_000.0;

            return new ComparisonEntry(algorithm.getName(), true, result.getPathLength(),
                    totalCost(grid, result), result.getNodesExplored(), averageMillis);

        } catch (PathNotFoundException e) {
            // This algorithm found no path. That is a normal result, not a crash.
            return new ComparisonEntry(algorithm.getName(), false, 0, 0, 0, 0);
        }
    }

    // Add up the cost of every cell on the path (the start cell costs nothing).
    private int totalCost(Grid grid, PathResult result) {
        int total = 0;
        List<Position> path = result.getPath();
        for (int i = 1; i < path.size(); i++) {
            total += grid.getCell(path.get(i)).getCost();
        }
        return total;
    }
}
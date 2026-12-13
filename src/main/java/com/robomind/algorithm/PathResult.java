package com.robomind.algorithm;

import com.robomind.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * PathResult = everything an algorithm gives back after it finishes:
 * the final path, the cells it explored (in order), and the time taken.
 *
 * OOP: ENCAPSULATION - all fields are private final, and the lists are
 * read-only. Nobody can change a result after it is created.
 */
public class PathResult {

    private final String algorithmName;
    private final List<Position> path;          // from start to goal
    private final List<Position> exploredOrder; // cells in the order they were visited
    private final long executionTimeNanos;

    public PathResult(String algorithmName, List<Position> path,
                      List<Position> exploredOrder, long executionTimeNanos) {
        this.algorithmName = algorithmName;
        // copy the lists first, then make the copies read-only
        this.path = Collections.unmodifiableList(new ArrayList<>(path));
        this.exploredOrder = Collections.unmodifiableList(new ArrayList<>(exploredOrder));
        this.executionTimeNanos = executionTimeNanos;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public List<Position> getPath() {
        return path;
    }

    public List<Position> getExploredOrder() {
        return exploredOrder;
    }

    // Number of MOVES. The path list includes the start cell, so we subtract 1.
    public int getPathLength() {
        return path.size() - 1;
    }

    public int getNodesExplored() {
        return exploredOrder.size();
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }

    @Override
    public String toString() {
        return algorithmName + ": path length = " + getPathLength()
                + ", nodes explored = " + getNodesExplored()
                + ", time = " + String.format("%.3f", getExecutionTimeMillis()) + " ms";
    }
}
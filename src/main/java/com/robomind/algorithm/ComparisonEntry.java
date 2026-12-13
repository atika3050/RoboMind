package com.robomind.algorithm;

/**
 * ComparisonEntry = one row of the comparison table: the result of ONE
 * algorithm on the current maze.
 *
 * OOP: ENCAPSULATION - all fields are private final (a read-only "result card").
 */
public class ComparisonEntry {

    private final String algorithmName;
    private final boolean pathFound;
    private final int pathLength;    // number of moves
    private final int totalCost;     // sum of the cell costs on the path
    private final int nodesExplored; // how many cells the algorithm looked at
    private final double timeMillis; // average time in milliseconds

    public ComparisonEntry(String algorithmName, boolean pathFound, int pathLength,
                           int totalCost, int nodesExplored, double timeMillis) {
        this.algorithmName = algorithmName;
        this.pathFound = pathFound;
        this.pathLength = pathLength;
        this.totalCost = totalCost;
        this.nodesExplored = nodesExplored;
        this.timeMillis = timeMillis;
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public boolean isPathFound() {
        return pathFound;
    }

    public int getPathLength() {
        return pathLength;
    }

    public int getTotalCost() {
        return totalCost;
    }

    public int getNodesExplored() {
        return nodesExplored;
    }

    public double getTimeMillis() {
        return timeMillis;
    }
}
package com.robomind.algorithm;

import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * DFS (Depth-First Search): goes as deep as possible along one route,
 * and when it is stuck it goes back and tries another route.
 * DFS does NOT guarantee the shortest path.
 *
 * OOP: same idea as BFSAlgorithm - INHERITANCE + METHOD OVERRIDING.
 * Only search() is different. Timer, path building and exceptions
 * are inherited from AbstractPathfindingAlgorithm.
 */
public class DFSAlgorithm extends AbstractPathfindingAlgorithm {

    public DFSAlgorithm() {
        super("DFS");
    }

    @Override
    protected boolean search(Grid grid,
                             Map<Position, Position> cameFrom,
                             List<Position> exploredOrder) {
        Set<Position> visited = new HashSet<>();
        return explore(grid.getStart(), grid, visited, cameFrom, exploredOrder);
    }

    // RECURSION: this method calls itself for every new neighbor.
    // private: it is only a helper, outside classes do not need it (encapsulation).
    private boolean explore(Position current, Grid grid, Set<Position> visited,
                            Map<Position, Position> cameFrom,
                            List<Position> exploredOrder) {
        visited.add(current);
        exploredOrder.add(current);

        if (current.equals(grid.getGoal())) {
            return true; // goal found
        }

        for (Position next : grid.getNeighbors(current)) {
            if (!visited.contains(next)) {
                cameFrom.put(next, current);
                if (explore(next, grid, visited, cameFrom, exploredOrder)) {
                    return true; // found it deeper down, stop searching
                }
            }
        }
        return false; // dead end, go back
    }
}
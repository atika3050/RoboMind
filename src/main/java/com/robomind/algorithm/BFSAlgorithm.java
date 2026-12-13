package com.robomind.algorithm;

import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * BFS (Breadth-First Search): visits the nearest cells first.
 * In a grid where every move costs the same, BFS always finds the
 * SHORTEST path.
 *
 * OOP: INHERITANCE - extends AbstractPathfindingAlgorithm, so the timer,
 * the path building and the exception are already done by the parent.
 * OOP: METHOD OVERRIDING - we only write the part that is different: search().
 */
public class BFSAlgorithm extends AbstractPathfindingAlgorithm {

    public BFSAlgorithm() {
        super("BFS"); // tell the parent our name
    }

    @Override
    protected boolean search(Grid grid,
                             Map<Position, Position> cameFrom,
                             List<Position> exploredOrder) {

        Position start = grid.getStart();
        Position goal = grid.getGoal();

        // Queue = a waiting line: first in, first out.
        // We use the interface type (Queue) on the left, the real class on the right.
        Queue<Position> queue = new ArrayDeque<>();
        Set<Position> visited = new HashSet<>(); // uses Position.equals() and hashCode()

        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();   // take the first cell from the line
            exploredOrder.add(current);

            if (current.equals(goal)) {
                return true;                   // goal found!
            }

            for (Position next : grid.getNeighbors(current)) {
                if (!visited.contains(next)) {
                    visited.add(next);
                    cameFrom.put(next, current); // remember where we came from
                    queue.add(next);             // stand at the back of the line
                }
            }
        }
        return false; // the line is empty and the goal was never reached
    }
}
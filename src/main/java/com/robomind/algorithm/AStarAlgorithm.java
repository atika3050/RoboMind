package com.robomind.algorithm;

import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A* (A-star): like Dijkstra, but it also uses a HEURISTIC (a smart guess)
 * of how far the goal still is. So it moves toward the goal and usually
 * explores far fewer cells than BFS or Dijkstra.
 *
 * priority = (cost so far) + (guess of the cost still left)
 *
 * OOP: INHERITANCE + METHOD OVERRIDING again. Only search() is written here.
 */
public class AStarAlgorithm extends AbstractPathfindingAlgorithm {

    public AStarAlgorithm() {
        super("A*");
    }

    @Override
    protected boolean search(Grid grid,
                             Map<Position, Position> cameFrom,
                             List<Position> exploredOrder) {

        Position start = grid.getStart();
        Position goal = grid.getGoal();

        Map<Position, Integer> costSoFar = new HashMap<>();
        PriorityQueue<SearchNode> queue = new PriorityQueue<>();
        Set<Position> visited = new HashSet<>();

        costSoFar.put(start, 0);
        queue.add(new SearchNode(start, heuristic(start, goal)));

        while (!queue.isEmpty()) {
            Position current = queue.poll().getPosition();

            if (visited.contains(current)) {
                continue; // an old duplicate in the queue, skip it
            }
            visited.add(current);
            exploredOrder.add(current);

            if (current.equals(goal)) {
                return true;
            }

            int currentCost = costSoFar.get(current);
            for (Position next : grid.getNeighbors(current)) {
                int newCost = currentCost + grid.getCell(next).getCost();
                Integer oldCost = costSoFar.get(next);

                if (oldCost == null || newCost < oldCost) {
                    costSoFar.put(next, newCost);
                    cameFrom.put(next, current);
                    // The ONLY difference from Dijkstra: add the guess to the priority
                    queue.add(new SearchNode(next, newCost + heuristic(next, goal)));
                }
            }
        }
        return false;
    }

    // HEURISTIC: Manhattan distance = rows apart + columns apart.
    // It never guesses more than the real cost, so A* still finds the best path.
    // private: only A* needs this helper (encapsulation).
    private int heuristic(Position from, Position to) {
        return Math.abs(from.getRow() - to.getRow())
                + Math.abs(from.getCol() - to.getCol());
    }
}
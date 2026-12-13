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
 * Dijkstra: always visits the CHEAPEST known cell next. It finds the path
 * with the lowest TOTAL COST, even if that path has more steps.
 *
 * OOP: INHERITANCE + METHOD OVERRIDING again. Only search() is written here.
 */
public class DijkstraAlgorithm extends AbstractPathfindingAlgorithm {

    public DijkstraAlgorithm() {
        super("Dijkstra");
    }

    @Override
    protected boolean search(Grid grid,
                             Map<Position, Position> cameFrom,
                             List<Position> exploredOrder) {

        Position start = grid.getStart();
        Position goal = grid.getGoal();

        // costSoFar: the cheapest total cost found so far to reach each cell
        Map<Position, Integer> costSoFar = new HashMap<>();
        // Priority queue: the cell with the SMALLEST cost comes out first
        PriorityQueue<SearchNode> queue = new PriorityQueue<>();
        Set<Position> visited = new HashSet<>();

        costSoFar.put(start, 0);
        queue.add(new SearchNode(start, 0));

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
                // cost to reach "next" = cost to reach "current" + cost of the next cell
                int newCost = currentCost + grid.getCell(next).getCost();
                Integer oldCost = costSoFar.get(next);

                // Found a cheaper way (or the first way) to reach "next"
                if (oldCost == null || newCost < oldCost) {
                    costSoFar.put(next, newCost);
                    cameFrom.put(next, current);
                    queue.add(new SearchNode(next, newCost));
                }
            }
        }
        return false;
    }
}
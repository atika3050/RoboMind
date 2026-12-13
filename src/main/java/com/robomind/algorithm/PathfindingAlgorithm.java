package com.robomind.algorithm;

import com.robomind.exception.InvalidGridException;
import com.robomind.exception.PathNotFoundException;
import com.robomind.model.Grid;

/**
 * The CONTRACT every pathfinding algorithm must follow.
 *
 * OOP: ABSTRACTION - an interface says WHAT must be done, not HOW.
 * The rest of the program (controller, GUI) will only know this interface,
 * so we can swap BFS, DFS, Dijkstra or A* without changing any other code.
 * That is POLYMORPHISM.
 */
public interface PathfindingAlgorithm {

    // Name of the algorithm, for example "BFS". The GUI will show it.
    String getName();

    // Find a path from grid.getStart() to grid.getGoal().
    PathResult findPath(Grid grid) throws InvalidGridException, PathNotFoundException;
}
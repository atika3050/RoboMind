package com.robomind.algorithm;

import com.robomind.exception.InvalidGridException;
import com.robomind.exception.PathNotFoundException;
import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Parent class of all algorithms. It does the work that is SAME for every
 * algorithm: check the grid, run the timer, build the final path, and throw
 * PathNotFoundException. Each child only writes its own search() method.
 *
 * OOP: INHERITANCE (code reuse) + ABSTRACTION (abstract method).
 * "implements PathfindingAlgorithm" means this class follows the contract.
 */
public abstract class AbstractPathfindingAlgorithm implements PathfindingAlgorithm {

    private final String name;

    // protected: only child classes can call this constructor (with super(...)).
    protected AbstractPathfindingAlgorithm(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return name;
    }

    /**
     * The main steps are fixed here. It is "final", so no child class can
     * change the order of the steps. Only search() is different for each child.
     */
    @Override
    public final PathResult findPath(Grid grid)
            throws InvalidGridException, PathNotFoundException {

        grid.validateForSearch(); // throws InvalidGridException if start/goal is missing

        Position start = grid.getStart();
        Position goal = grid.getGoal();

        // cameFrom: for each visited cell, remember "which cell did I come from?"
        Map<Position, Position> cameFrom = new HashMap<>();
        List<Position> exploredOrder = new ArrayList<>();

        long begin = System.nanoTime();
        boolean found = search(grid, cameFrom, exploredOrder); // child's own logic
        long elapsed = System.nanoTime() - begin;

        if (!found) {
            throw new PathNotFoundException(start, goal);
        }

        List<Position> path = buildPath(cameFrom, start, goal);
        return new PathResult(name, path, exploredOrder, elapsed);
    }

    /**
     * ABSTRACT method: no body here. Every child MUST write its own version.
     * Rules for the child:
     *  - add each visited cell to exploredOrder
     *  - for each new cell, save cameFrom.put(newCell, previousCell)
     *  - return true if the goal was reached, otherwise false
     */
    protected abstract boolean search(Grid grid,
                                      Map<Position, Position> cameFrom,
                                      List<Position> exploredOrder);

    // Walk backwards from the goal to the start, then we have the full path.
    private List<Position> buildPath(Map<Position, Position> cameFrom,
                                     Position start, Position goal) {
        LinkedList<Position> path = new LinkedList<>();
        Position current = goal;
        path.addFirst(current);
        while (!current.equals(start)) {
            current = cameFrom.get(current);
            path.addFirst(current);
        }
        return path;
    }
}
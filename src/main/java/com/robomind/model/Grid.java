package com.robomind.model;

import com.robomind.exception.InvalidGridException;

import java.util.ArrayList;
import java.util.List;

/**
 * Grid = the whole maze: a table of cells, plus a start and a goal.
 *
 * OOP: COMPOSITION - a Grid "has many" Cell objects inside it.
 * OOP: POLYMORPHISM - the table type is Cell[][], but it can hold both
 * normal Cells and Obstacles. When we call isWalkable(), Java automatically
 * runs the correct version for each cell.
 * OOP: ENCAPSULATION - the cells are private. Other classes must use our
 * methods, so we can check every change and throw an exception if it is wrong.
 */
public class Grid {

    public static final int MIN_SIZE = 2;
    public static final int MAX_SIZE = 50;

    // The 4 moves: up, right, down, left (row change, column change)
    private static final int[][] DIRECTIONS = { {-1, 0}, {0, 1}, {1, 0}, {0, -1} };

    private final int rows;
    private final int cols;
    private final Cell[][] cells;
    private Position start;
    private Position goal;

    public Grid(int rows, int cols) throws InvalidGridException {
        if (rows < MIN_SIZE || rows > MAX_SIZE || cols < MIN_SIZE || cols > MAX_SIZE) {
            throw new InvalidGridException("Grid size must be between " + MIN_SIZE
                    + " and " + MAX_SIZE + " (you gave " + rows + " x " + cols + ")");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell(new Position(r, c));
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getStart() {
        return start;
    }

    public Position getGoal() {
        return goal;
    }

    // Is this position really inside the grid?
    public boolean isInside(Position position) {
        return position.getRow() >= 0 && position.getRow() < rows
                && position.getCol() >= 0 && position.getCol() < cols;
    }

    // Tip: call isInside() first, because this does not check the range.
    public Cell getCell(Position position) {
        return cells[position.getRow()][position.getCol()];
    }

    // Inside the grid AND not a wall?
    public boolean isWalkable(Position position) {
        return isInside(position) && getCell(position).isWalkable();
    }

    public void addObstacle(Position position) throws InvalidGridException {
        checkInside(position);
        if (position.equals(start) || position.equals(goal)) {
            throw new InvalidGridException("Cannot put an obstacle on the start or goal: " + position);
        }
        // A child object (Obstacle) is stored in a parent-type table (Cell[][]).
        cells[position.getRow()][position.getCol()] = new Obstacle(position);
    }

    public void removeObstacle(Position position) throws InvalidGridException {
        checkInside(position);
        cells[position.getRow()][position.getCol()] = new Cell(position);
    }

    // NEW: give a cell a bigger step cost (for example 5 = "mud", slow to cross).
    // A normal cell costs 1. A wall cannot have a cost.
    public void setCost(Position position, int cost) throws InvalidGridException {
        checkInside(position);
        if (cost < 1) {
            throw new InvalidGridException("Cost must be 1 or more (you gave " + cost + ")");
        }
        if (!getCell(position).isWalkable()) {
            throw new InvalidGridException("Cannot set a cost on an obstacle: " + position);
        }
        cells[position.getRow()][position.getCol()] = new Cell(position, cost);
    }

    public void setStart(Position position) throws InvalidGridException {
        checkInside(position);
        if (!getCell(position).isWalkable()) {
            throw new InvalidGridException("Start cannot be on an obstacle: " + position);
        }
        if (position.equals(goal)) {
            throw new InvalidGridException("Start and goal cannot be the same cell");
        }
        this.start = position;
    }

    public void setGoal(Position position) throws InvalidGridException {
        checkInside(position);
        if (!getCell(position).isWalkable()) {
            throw new InvalidGridException("Goal cannot be on an obstacle: " + position);
        }
        if (position.equals(start)) {
            throw new InvalidGridException("Start and goal cannot be the same cell");
        }
        this.goal = position;
    }

    // Call this before running a search: start and goal must both be set.
    public void validateForSearch() throws InvalidGridException {
        if (start == null) {
            throw new InvalidGridException("Start position is not set");
        }
        if (goal == null) {
            throw new InvalidGridException("Goal position is not set");
        }
    }

    // The cells the robot can move to from here (up, right, down, left).
    // Every pathfinding algorithm will use this method.
    public List<Position> getNeighbors(Position position) {
        List<Position> neighbors = new ArrayList<>();
        for (int[] d : DIRECTIONS) {
            Position next = new Position(position.getRow() + d[0], position.getCol() + d[1]);
            if (isWalkable(next)) {
                neighbors.add(next);
            }
        }
        return neighbors;
    }

    // Private helper: throws our custom exception if the position is outside.
    private void checkInside(Position position) throws InvalidGridException {
        if (!isInside(position)) {
            throw new InvalidGridException("Position " + position
                    + " is outside the " + rows + " x " + cols + " grid");
        }
    }
}
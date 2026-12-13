package com.robomind.model;

/**
 * Cell = one square of the grid. By default it is an empty, walkable square.
 *
 * OOP: This is the PARENT class (superclass). The next class, Obstacle,
 * will extend it and change the behaviour of isWalkable().
 */
public class Cell {

    private final Position position;
    private final int cost; // cost of stepping on this cell (used by Dijkstra and A*)

    // Normal cell: cost is 1.
    // OOP: CONSTRUCTOR OVERLOADING - two constructors, different parameters.
    public Cell(Position position) {
        this(position, 1); // calls the other constructor below
    }

    public Cell(Position position, int cost) {
        this.position = position;
        this.cost = cost;
    }

    public Position getPosition() {
        return position;
    }

    public int getCost() {
        return cost;
    }

    // Can the robot step on this cell? A normal cell: yes.
    public boolean isWalkable() {
        return true;
    }

    // Short name, used later when we save the maze to a file.
    public String getTypeName() {
        return "EMPTY";
    }

    @Override
    public String toString() {
        return getTypeName() + " at " + position;
    }
}
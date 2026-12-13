package com.robomind.model;

/**
 * Obstacle = a blocked cell (a wall). The robot can never step on it.
 *
 * OOP: INHERITANCE - "extends Cell" means Obstacle gets everything Cell has
 * (position, cost, getters) without us writing it again.
 * OOP: METHOD OVERRIDING - we replace isWalkable() and getTypeName()
 * with our own version.
 */
public class Obstacle extends Cell {

    public Obstacle(Position position) {
        super(position); // calls the Cell constructor
    }

    @Override
    public boolean isWalkable() {
        return false; // the only real difference from a normal Cell
    }

    @Override
    public String getTypeName() {
        return "OBSTACLE";
    }
}
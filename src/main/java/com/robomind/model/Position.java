package com.robomind.model;

import java.util.Objects;

/**
 * Position = one spot on the grid, like "row 2, column 5".
 *
 * OOP: ENCAPSULATION - the fields are private, so other classes can only
 * read them through getters. The fields are also final, so a Position can
 * never change after it is created (this makes it safe and simple to use).
 */
public class Position {

    private final int row;
    private final int col;

    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /**
     * Two Position objects are "equal" when row and column are the same.
     * Pathfinding needs this to ask: "have I already visited this spot?"
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Position)) {
            return false;
        }
        Position other = (Position) obj;
        return row == other.row && col == other.col;
    }

    // Rule: when we override equals(), we must override hashCode() too.
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }

    @Override
    public String toString() {
        return "(" + row + ", " + col + ")";
    }
}
package com.robomind.model;

import com.robomind.exception.InvalidGridException;

/**
 * Robot = the moving object. It remembers where it is
 * and how many steps it has taken.
 *
 * OOP: ENCAPSULATION - "position" is private and there is NO setPosition().
 * The only way to move the robot is moveTo(), and moveTo() checks the rules
 * first. So the robot can never end up in a wrong place.
 */
public class Robot {

    private Position position;
    private int stepsTaken;

    public Robot(Position startPosition) {
        this.position = startPosition;
        this.stepsTaken = 0;
    }

    public Position getPosition() {
        return position;
    }

    public int getStepsTaken() {
        return stepsTaken;
    }

    // Move exactly ONE cell (up, down, left or right) onto a free cell.
    public void moveTo(Position next, Grid grid) throws InvalidGridException {
        if (!grid.isInside(next)) {
            throw new InvalidGridException("Robot cannot move outside the grid: " + next);
        }
        if (!grid.isWalkable(next)) {
            throw new InvalidGridException("Robot cannot move into an obstacle: " + next);
        }
        int distance = Math.abs(next.getRow() - position.getRow())
                + Math.abs(next.getCol() - position.getCol());
        if (distance != 1) {
            throw new InvalidGridException("Robot can move only one cell at a time: "
                    + position + " -> " + next);
        }
        position = next;
        stepsTaken++;
    }

    // Put the robot back at the start (used by the Reset button later).
    public void resetTo(Position startPosition) {
        this.position = startPosition;
        this.stepsTaken = 0;
    }

    @Override
    public String toString() {
        return "Robot at " + position + " after " + stepsTaken + " steps";
    }
}
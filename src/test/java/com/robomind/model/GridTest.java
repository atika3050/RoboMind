package com.robomind.model;

import com.robomind.exception.InvalidGridException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridTest {

    @Test
    void sizeTooSmallThrowsException() {
        assertThrows(InvalidGridException.class, () -> new Grid(1, 5));
    }

    @Test
    void sizeTooBigThrowsException() {
        assertThrows(InvalidGridException.class, () -> new Grid(51, 5));
    }

    @Test
    void obstacleIsNotWalkable() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.addObstacle(new Position(1, 1));

        assertFalse(grid.isWalkable(new Position(1, 1)));
        assertTrue(grid.isWalkable(new Position(1, 2)));
    }

    @Test
    void obstacleCannotBeOnTheStart() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));

        assertThrows(InvalidGridException.class, () -> grid.addObstacle(new Position(0, 0)));
    }

    @Test
    void startCannotBeOnAnObstacle() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.addObstacle(new Position(2, 2));

        assertThrows(InvalidGridException.class, () -> grid.setStart(new Position(2, 2)));
    }

    @Test
    void positionOutsideTheGridThrowsException() throws Exception {
        Grid grid = new Grid(5, 5);

        assertThrows(InvalidGridException.class, () -> grid.addObstacle(new Position(9, 9)));
    }

    @Test
    void cornerCellHasOnlyTwoNeighbors() throws Exception {
        Grid grid = new Grid(5, 5);

        assertEquals(2, grid.getNeighbors(new Position(0, 0)).size());
    }

    @Test
    void neighborsSkipObstacles() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.addObstacle(new Position(0, 1));

        assertEquals(1, grid.getNeighbors(new Position(0, 0)).size());
    }

    @Test
    void searchNeedsStartAndGoal() throws Exception {
        Grid grid = new Grid(5, 5);

        assertThrows(InvalidGridException.class, () -> grid.validateForSearch());
    }
}
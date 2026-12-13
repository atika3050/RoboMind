package com.robomind.model;

import com.robomind.exception.InvalidGridException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RobotTest {

    @Test
    void robotMovesOneCell() throws Exception {
        Grid grid = new Grid(5, 5);
        Robot robot = new Robot(new Position(0, 0));

        robot.moveTo(new Position(0, 1), grid);

        assertEquals(new Position(0, 1), robot.getPosition());
        assertEquals(1, robot.getStepsTaken());
    }

    @Test
    void robotCannotEnterAnObstacle() throws Exception {
        Grid grid = new Grid(5, 5);
        grid.addObstacle(new Position(0, 1));
        Robot robot = new Robot(new Position(0, 0));

        assertThrows(InvalidGridException.class, () -> robot.moveTo(new Position(0, 1), grid));
        assertEquals(new Position(0, 0), robot.getPosition()); // it did not move
    }

    @Test
    void robotCannotJumpTwoCells() throws Exception {
        Grid grid = new Grid(5, 5);
        Robot robot = new Robot(new Position(0, 0));

        assertThrows(InvalidGridException.class, () -> robot.moveTo(new Position(0, 2), grid));
    }

    @Test
    void robotCannotLeaveTheGrid() throws Exception {
        Grid grid = new Grid(5, 5);
        Robot robot = new Robot(new Position(0, 0));

        assertThrows(InvalidGridException.class, () -> robot.moveTo(new Position(-1, 0), grid));
    }

    @Test
    void resetPutsTheRobotBackAtTheStart() throws Exception {
        Grid grid = new Grid(5, 5);
        Robot robot = new Robot(new Position(0, 0));
        robot.moveTo(new Position(0, 1), grid);

        robot.resetTo(new Position(0, 0));

        assertEquals(new Position(0, 0), robot.getPosition());
        assertEquals(0, robot.getStepsTaken());
    }
}
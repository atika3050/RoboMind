package com.robomind.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class PositionTest {

    @Test
    void samePositionsAreEqual() {
        assertEquals(new Position(2, 3), new Position(2, 3));
    }

    @Test
    void differentPositionsAreNotEqual() {
        assertNotEquals(new Position(2, 3), new Position(3, 2));
    }

    @Test
    void equalPositionsHaveTheSameHashCode() {
        assertEquals(new Position(2, 3).hashCode(), new Position(2, 3).hashCode());
    }
}
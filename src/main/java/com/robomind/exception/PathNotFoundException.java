package com.robomind.exception;

import com.robomind.model.Position;

/**
 * Thrown when the goal cannot be reached from the start
 * (for example, walls block every route).
 *
 * OOP: our 2nd CUSTOM EXCEPTION. It also has two constructors
 * (constructor overloading): one builds the message for us,
 * the other lets us write our own message.
 */
public class PathNotFoundException extends Exception {

    public PathNotFoundException(Position start, Position goal) {
        super("No path found from " + start + " to " + goal);
    }

    public PathNotFoundException(String message) {
        super(message);
    }
}
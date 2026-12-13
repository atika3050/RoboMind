package com.robomind.exception;

/**
 * Thrown when the grid is not valid. Examples:
 *  - the size is too small or too big
 *  - a position is outside the grid
 *  - the start or the goal is missing
 *
 * OOP: CUSTOM EXCEPTION - we extend Exception to make our own error type
 * with a clear name and a clear message.
 * It is a CHECKED exception: a method that can throw it must write
 * "throws InvalidGridException", and the caller must handle it with try/catch.
 */
public class InvalidGridException extends Exception {

    public InvalidGridException(String message) {
        super(message); // pass the message to the parent class (Exception)
    }
}
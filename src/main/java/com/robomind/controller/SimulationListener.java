package com.robomind.controller;

import com.robomind.algorithm.PathResult;
import com.robomind.model.Position;

/**
 * The "phone number" the controller uses to talk to the screen (view).
 * The view will implement this interface, and the controller will call
 * these methods when something happens.
 *
 * OOP: INTERFACE + LOOSE COUPLING - the controller does not know the
 * JavaFX classes at all. It only knows this interface. This is a simple
 * version of the OBSERVER design pattern (a "callback").
 */
public interface SimulationListener {

    // The simulation moved to a new state (for example IDLE -> SEARCHING)
    void onStateChanged(SimulationState newState);

    // The maze changed (obstacle added, start or goal moved, new grid, reset)
    void onGridChanged();

    // The algorithm finished and found a path
    void onSearchFinished(PathResult result);

    // The robot moved one step
    void onRobotMoved(Position position, int stepsTaken);

    // Something went wrong (no path, invalid input, ...)
    void onError(String message);
}
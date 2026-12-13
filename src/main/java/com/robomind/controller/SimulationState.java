package com.robomind.controller;

/**
 * The states of the simulation, like traffic-light colors.
 * At any moment the simulation is in exactly ONE of these states.
 *
 * OOP: ENUM - a special class with a fixed list of values.
 * It is safer than using numbers or strings (a typo becomes a compile error).
 * An enum can also have fields, a constructor and methods, like a normal class.
 */
public enum SimulationState {

    IDLE("Ready"),
    SEARCHING("Searching for a path..."),
    RUNNING("Robot is moving"),
    PAUSED("Paused"),
    FINISHED("Goal reached");

    private final String label; // the text the GUI will show

    SimulationState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
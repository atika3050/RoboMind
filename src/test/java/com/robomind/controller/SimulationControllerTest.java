package com.robomind.controller;

import com.robomind.algorithm.AStarAlgorithm;
import com.robomind.algorithm.PathResult;
import com.robomind.exception.InvalidGridException;
import com.robomind.model.Position;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SimulationControllerTest {

    // A fake "screen" for the test. It only remembers what the controller told it.
    // (It implements the SAME interface that the real JavaFX window implements.)
    private static class RecordingListener implements SimulationListener {
        volatile String moveThreadName;   // which thread called onRobotMoved?
        volatile int moves = 0;

        @Override public void onStateChanged(SimulationState newState) { }
        @Override public void onGridChanged() { }
        @Override public void onSearchFinished(PathResult result) { }
        @Override public void onError(String message) { }

        @Override
        public void onRobotMoved(Position position, int stepsTaken) {
            moveThreadName = Thread.currentThread().getName();
            moves = stepsTaken;
        }
    }

    // Wait (at most 5 seconds) until the controller reaches the wanted state.
    private void waitForState(SimulationController controller, SimulationState wanted)
            throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5000;
        while (controller.getState() != wanted && System.currentTimeMillis() < deadline) {
            Thread.sleep(10);
        }
    }

    @Test
    void robotReachesTheGoalOnABackgroundThread() throws Exception {
        SimulationController controller = new SimulationController(5, 5);
        RecordingListener listener = new RecordingListener();
        controller.setListener(listener);
        controller.setAlgorithm(new AStarAlgorithm());
        controller.setStepDelayMillis(1); // fast, so the test is quick

        controller.start();
        waitForState(controller, SimulationState.FINISHED);

        assertEquals(SimulationState.FINISHED, controller.getState());
        assertEquals(new Position(4, 4), controller.getRobot().getPosition());
        assertEquals(8, listener.moves);
        // The robot moved on our worker thread, NOT on the main (GUI) thread.
        assertEquals("robomind-worker", listener.moveThreadName);
        assertNotEquals("main", listener.moveThreadName);
    }

    @Test
    void resetStopsTheRobotAndPutsItBack() throws Exception {
        SimulationController controller = new SimulationController(5, 5);
        controller.setListener(new RecordingListener());
        controller.setStepDelayMillis(200); // slow, so it is still moving when we reset

        controller.start();
        Thread.sleep(300);
        controller.reset();

        assertEquals(SimulationState.IDLE, controller.getState());
        assertEquals(new Position(0, 0), controller.getRobot().getPosition());
    }

    @Test
    void mazeCannotBeEditedWhileTheRobotIsRunning() throws Exception {
        SimulationController controller = new SimulationController(5, 5);
        controller.setListener(new RecordingListener());
        controller.setStepDelayMillis(200);

        controller.start();

        assertThrows(InvalidGridException.class,
                () -> controller.toggleObstacle(new Position(1, 1)));
        controller.reset(); // clean up: stop the background thread
    }
}
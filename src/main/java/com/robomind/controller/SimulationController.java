package com.robomind.controller;

import com.robomind.algorithm.BFSAlgorithm;
import com.robomind.algorithm.PathResult;
import com.robomind.algorithm.PathfindingAlgorithm;
import com.robomind.exception.InvalidGridException;
import com.robomind.exception.PathNotFoundException;
import com.robomind.exception.StorageException;      // NEW
import com.robomind.model.Grid;
import com.robomind.model.Position;
import com.robomind.model.Robot;
import com.robomind.storage.FileManager;              // NEW
import com.robomind.storage.MazeData;                 // NEW

import java.nio.file.Path;                            // NEW
import java.util.List;

/**
 * The MANAGER of the program (the "C" in MVC).
 * The screen (view) sends user actions here: click Start, add a wall, Reset...
 * The controller changes the model (Grid, Robot), runs the algorithm on a
 * BACKGROUND THREAD, and tells the view what happened through the
 * SimulationListener interface.
 *
 * This class does NOT know JavaFX at all (loose coupling).
 *
 * OOP: COMPOSITION - the controller "has a" Grid, a Robot and an algorithm.
 * OOP: POLYMORPHISM - "algorithm" has the INTERFACE type, so it can hold BFS,
 * DFS, Dijkstra or A*, and this class never needs to know which one.
 */
public class SimulationController {

    private Grid grid;
    private Robot robot;
    private PathfindingAlgorithm algorithm = new BFSAlgorithm(); // default choice
    private SimulationListener listener;

    // "volatile" = shared between two threads (the GUI thread and our worker
    // thread). Every thread always sees the newest value.
    private volatile SimulationState state = SimulationState.IDLE;
    private volatile boolean paused = false;
    private volatile int stepDelayMillis = 300;
    private volatile PathResult lastResult;

    private Thread worker; // the background thread (null when nothing is running)

    // NEW - COMPOSITION: the controller "has a" FileManager for saving and loading.
    private final FileManager fileManager = new FileManager();

    public SimulationController(int rows, int cols) throws InvalidGridException {
        createGrid(rows, cols);
    }

    // The view calls this once, so the controller knows who to tell.
    public void setListener(SimulationListener listener) {
        this.listener = listener;
    }

    // ------------------------------------------------------------------
    // Maze editing (allowed only when the simulation is IDLE)
    // ------------------------------------------------------------------

    public void newGrid(int rows, int cols) throws InvalidGridException {
        reset();                 // stop anything that is running
        createGrid(rows, cols);  // may throw InvalidGridException (old grid stays)
        listener.onGridChanged();
    }

    // Click on a normal cell = add a wall. Click on a wall = remove it.
    public void toggleObstacle(Position position) throws InvalidGridException {
        checkEditable();
        if (grid.isInside(position) && !grid.getCell(position).isWalkable()) {
            grid.removeObstacle(position);
        } else {
            grid.addObstacle(position); // throws if outside, or on start/goal
        }
        listener.onGridChanged();
    }

    public void setStart(Position position) throws InvalidGridException {
        checkEditable();
        grid.setStart(position);
        robot.resetTo(position);
        listener.onGridChanged();
    }

    public void setGoal(Position position) throws InvalidGridException {
        checkEditable();
        grid.setGoal(position);
        listener.onGridChanged();
    }

    // ------------------------------------------------------------------
    // Simulation controls
    // ------------------------------------------------------------------

    public void setAlgorithm(PathfindingAlgorithm algorithm) {
        this.algorithm = algorithm;
    }

    public void setStepDelayMillis(int stepDelayMillis) {
        this.stepDelayMillis = stepDelayMillis;
    }

    public void start() {
        if (state != SimulationState.IDLE && state != SimulationState.FINISHED) {
            listener.onError("The simulation is already running");
            return;
        }
        try {
            grid.validateForSearch(); // start and goal must both be set
        } catch (InvalidGridException e) {
            listener.onError(e.getMessage());
            return;
        }

        robot.resetTo(grid.getStart());
        listener.onRobotMoved(robot.getPosition(), 0);
        paused = false;
        changeState(SimulationState.SEARCHING);

        // The heavy work runs on a SEPARATE thread, so the window never freezes.
        worker = new Thread(new SearchAndMoveTask(), "robomind-worker");
        worker.setDaemon(true); // this thread will not stop the program from closing
        worker.start();
    }

    // "synchronized": only one thread at a time can run this method.
    // This stops the GUI thread and the worker from changing the state together.
    public synchronized void pause() {
        if (state == SimulationState.RUNNING) {
            paused = true;
            changeState(SimulationState.PAUSED);
        }
    }

    public synchronized void resume() {
        if (state == SimulationState.PAUSED) {
            paused = false;
            changeState(SimulationState.RUNNING);
        }
    }

    // Stop everything, put the robot back at the start.
    public void reset() {
        stopWorker();
        robot.resetTo(grid.getStart());
        lastResult = null;
        changeState(SimulationState.IDLE);
        listener.onGridChanged();
    }

    // ------------------------------------------------------------------
    // NEW - Saving and loading a maze
    // ------------------------------------------------------------------

    // Save the current maze. The algorithm's name comes from the interface method getName().
    public void saveMaze(Path file) throws StorageException {
        fileManager.saveMaze(grid, algorithm.getName(), file);
    }

    // Load a maze from a file. It returns the loaded data, so the view can
    // read the algorithm name that was saved in the file.
    public MazeData loadMaze(Path file) throws StorageException, InvalidGridException {
        MazeData data = fileManager.readMaze(file);
        Grid loaded = fileManager.buildGrid(data); // if the file is wrong, we stop here
                                                   // and nothing has changed yet
        reset(); // stop anything that is running
        grid = loaded;
        robot = new Robot(loaded.getStart());
        lastResult = null;
        listener.onGridChanged();
        return data;
    }

    // ------------------------------------------------------------------
    // Getters (the view uses them to draw the screen)
    // ------------------------------------------------------------------

    public Grid getGrid() {
        return grid;
    }

    public Robot getRobot() {
        return robot;
    }

    public SimulationState getState() {
        return state;
    }

    public PathResult getLastResult() {
        return lastResult;
    }

    public PathfindingAlgorithm getAlgorithm() {
        return algorithm;
    }

    // ------------------------------------------------------------------
    // Private helpers
    // ------------------------------------------------------------------

    private void createGrid(int rows, int cols) throws InvalidGridException {
        Grid newGrid = new Grid(rows, cols); // throws if the size is wrong
        newGrid.setStart(new Position(0, 0));
        newGrid.setGoal(new Position(rows - 1, cols - 1));
        grid = newGrid;
        robot = new Robot(newGrid.getStart());
        lastResult = null;
    }

    private void checkEditable() throws InvalidGridException {
        if (state != SimulationState.IDLE) {
            throw new InvalidGridException("Press Reset before editing the maze");
        }
    }

    private synchronized void changeState(SimulationState newState) {
        state = newState;
        listener.onStateChanged(newState);
    }

    // Ask the worker thread to stop and wait until it really stops.
    private void stopWorker() {
        if (worker != null) {
            worker.interrupt(); // wakes the worker if it is sleeping
            try {
                worker.join(1000); // wait at most 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            worker = null;
        }
        paused = false;
    }

    /**
     * The job of the background thread: (1) find the path, (2) move the robot
     * step by step.
     *
     * OOP: INNER CLASS that implements the Runnable INTERFACE. A Thread
     * needs a Runnable, and run() is the code the thread executes.
     */
    private class SearchAndMoveTask implements Runnable {

        @Override
        public void run() {
            try {
                PathResult result = algorithm.findPath(grid); // BFS/DFS/Dijkstra/A*
                lastResult = result;
                listener.onSearchFinished(result);
                changeState(SimulationState.RUNNING);

                List<Position> path = result.getPath();
                for (int i = 1; i < path.size(); i++) { // i = 0 is the start cell
                    Thread.sleep(stepDelayMillis);      // slow down so we can SEE it
                    waitWhilePaused();
                    robot.moveTo(path.get(i), grid);
                    listener.onRobotMoved(robot.getPosition(), robot.getStepsTaken());
                }
                changeState(SimulationState.FINISHED);

            } catch (InterruptedException e) {
                // reset() asked us to stop. Just leave quietly.
            } catch (PathNotFoundException | InvalidGridException e) {
                listener.onError(e.getMessage());
                changeState(SimulationState.IDLE);
            }
        }

        private void waitWhilePaused() throws InterruptedException {
            while (paused) {
                Thread.sleep(50);
            }
        }
    }
}
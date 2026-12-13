package com.robomind.storage;

import java.util.ArrayList;
import java.util.List;

/**
 * MazeData = a plain "box of values" that describes a maze.
 * This is exactly what we write into the JSON file.
 *
 * Why not save the Grid object directly? A Grid has complex objects inside
 * (Cell, Obstacle...). A simple data class is easier to save, easy to read
 * in a text editor, and it keeps the file format separate from our model.
 *
 * OOP: ENCAPSULATION - private fields, read through getters.
 */
public class MazeData {

    private int rows;
    private int cols;
    private int[] start;                          // {row, column}
    private int[] goal;                           // {row, column}
    private List<int[]> obstacles = new ArrayList<>(); // each one is {row, column}
    private String algorithm;                     // "BFS", "DFS", "Dijkstra" or "A*"

    // The Gson library needs a constructor with no parameters.
    public MazeData() {
    }

    public MazeData(int rows, int cols, int[] start, int[] goal,
                    List<int[]> obstacles, String algorithm) {
        this.rows = rows;
        this.cols = cols;
        this.start = start;
        this.goal = goal;
        this.obstacles = obstacles;
        this.algorithm = algorithm;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int[] getStart() {
        return start;
    }

    public int[] getGoal() {
        return goal;
    }

    public List<int[]> getObstacles() {
        return obstacles;
    }

    public String getAlgorithm() {
        return algorithm;
    }

    // Is everything we need inside the data? A broken or hand-edited file may miss something.
    public boolean isComplete() {
        if (start == null || start.length != 2 || goal == null || goal.length != 2) {
            return false;
        }
        if (obstacles == null) {
            return false;
        }
        for (int[] obstacle : obstacles) {
            if (obstacle == null || obstacle.length != 2) {
                return false;
            }
        }
        return true;
    }
}
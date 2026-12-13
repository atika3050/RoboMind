package com.robomind.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.robomind.exception.InvalidGridException;
import com.robomind.exception.StorageException;
import com.robomind.model.Grid;
import com.robomind.model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * FileManager = saves a maze to a JSON file and loads it back.
 * Only this class knows about files and Gson. The rest of the program does not.
 *
 * OOP: SINGLE RESPONSIBILITY - one class, one job (file handling).
 * OOP: EXCEPTION HANDLING - low-level errors (IOException, bad JSON) are
 * caught here and re-thrown as our own StorageException with a clear message.
 */
public class FileManager {

    // Gson turns an object into JSON text and back. Pretty printing = easy to read.
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // Grid -> MazeData -> JSON text -> file
    public void saveMaze(Grid grid, String algorithmName, Path file) throws StorageException {
        if (grid.getStart() == null || grid.getGoal() == null) {
            throw new StorageException("Set the start and the goal before saving");
        }
        String json = gson.toJson(toData(grid, algorithmName));
        try {
            Files.writeString(file, json); // creates the file, or replaces the old one
        } catch (IOException e) {
            throw new StorageException("Cannot write the file: " + file.getFileName(), e);
        }
    }

    // file -> JSON text -> MazeData
    public MazeData readMaze(Path file) throws StorageException {
        try {
            String json = Files.readString(file);
            MazeData data = gson.fromJson(json, MazeData.class);
            if (data == null || !data.isComplete()) {
                throw new StorageException("This is not a valid RoboMind maze file");
            }
            return data;
        } catch (IOException e) {
            throw new StorageException("Cannot read the file: " + file.getFileName(), e);
        } catch (JsonParseException e) {
            throw new StorageException("The file is not valid JSON: " + file.getFileName(), e);
        }
    }

    // Copy the values of a Grid into a MazeData box.
    public MazeData toData(Grid grid, String algorithmName) {
        List<int[]> obstacles = new ArrayList<>();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                // POLYMORPHISM: isWalkable() is false only for an Obstacle
                if (!grid.getCell(new Position(r, c)).isWalkable()) {
                    obstacles.add(new int[] {r, c});
                }
            }
        }
        Position start = grid.getStart();
        Position goal = grid.getGoal();
        return new MazeData(grid.getRows(), grid.getCols(),
                new int[] {start.getRow(), start.getCol()},
                new int[] {goal.getRow(), goal.getCol()},
                obstacles, algorithmName);
    }

    // Build a real Grid from a MazeData box.
    // Grid checks every value, so a wrong file gives an InvalidGridException.
    public Grid buildGrid(MazeData data) throws InvalidGridException {
        Grid grid = new Grid(data.getRows(), data.getCols());
        for (int[] obstacle : data.getObstacles()) {
            grid.addObstacle(new Position(obstacle[0], obstacle[1]));
        }
        grid.setStart(new Position(data.getStart()[0], data.getStart()[1]));
        grid.setGoal(new Position(data.getGoal()[0], data.getGoal()[1]));
        return grid;
    }
}
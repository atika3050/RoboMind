package com.robomind.storage;

import com.robomind.exception.InvalidGridException;
import com.robomind.exception.StorageException;
import com.robomind.model.Grid;
import com.robomind.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileManagerTest {

    // JUnit gives us a fresh temporary folder and deletes it after the test.
    @TempDir
    Path tempDir;

    private final FileManager manager = new FileManager();

    @Test
    void savedMazeComesBackTheSame() throws Exception {
        Grid grid = new Grid(6, 7);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(5, 6));
        grid.addObstacle(new Position(1, 1));
        grid.addObstacle(new Position(3, 4));
        Path file = tempDir.resolve("maze.json");

        manager.saveMaze(grid, "A*", file);
        MazeData data = manager.readMaze(file);
        Grid loaded = manager.buildGrid(data);

        assertEquals(6, loaded.getRows());
        assertEquals(7, loaded.getCols());
        assertEquals(new Position(0, 0), loaded.getStart());
        assertEquals(new Position(5, 6), loaded.getGoal());
        assertFalse(loaded.isWalkable(new Position(1, 1)));
        assertFalse(loaded.isWalkable(new Position(3, 4)));
        assertTrue(loaded.isWalkable(new Position(0, 1)));
        assertEquals("A*", data.getAlgorithm());
    }

    @Test
    void missingFileThrowsStorageException() {
        Path file = tempDir.resolve("nothing-here.json");

        assertThrows(StorageException.class, () -> manager.readMaze(file));
    }

    @Test
    void brokenFileThrowsStorageException() throws Exception {
        Path file = tempDir.resolve("broken.json");
        Files.writeString(file, "this is not json at all");

        assertThrows(StorageException.class, () -> manager.readMaze(file));
    }

    @Test
    void incompleteFileThrowsStorageException() throws Exception {
        Path file = tempDir.resolve("empty.json");
        Files.writeString(file, "{}"); // valid JSON, but no maze inside

        assertThrows(StorageException.class, () -> manager.readMaze(file));
    }

    @Test
    void goalOutsideTheGridThrowsInvalidGridException() throws Exception {
        Path file = tempDir.resolve("wrong.json");
        Files.writeString(file,
                "{\"rows\":5,\"cols\":5,\"start\":[0,0],\"goal\":[9,9],\"obstacles\":[]}");

        MazeData data = manager.readMaze(file); // the file itself is fine...

        assertThrows(InvalidGridException.class, () -> manager.buildGrid(data)); // ...the values are not
    }
}
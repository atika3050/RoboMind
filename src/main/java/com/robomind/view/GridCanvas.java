package com.robomind.view;

import com.robomind.algorithm.PathResult;
import com.robomind.model.Cell;
import com.robomind.model.Grid;
import com.robomind.model.Position;

import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;

/**
 * GridCanvas = the drawing board that shows the maze (part of the VIEW).
 * It only DRAWS what it is given. It does not know any algorithm.
 *
 * OOP: INHERITANCE - "extends Canvas" gives us a ready-made drawing area.
 * OOP: ENCAPSULATION - the cell size and the click handler are private.
 */
public class GridCanvas extends Canvas {

    private static final double MAX_CELL_SIZE = 40;   // pixels
    private static final double MAX_BOARD_SIZE = 560; // the board never gets bigger than this

    private double cellSize = MAX_CELL_SIZE;

    // A "callback": who should we tell when the user clicks a cell?
    // Consumer<Position> = any method that takes a Position and returns nothing.
    private Consumer<Position> cellClickHandler;

    public GridCanvas() {
        // When the mouse is clicked: find which cell it was, then tell the handler.
        setOnMouseClicked(event -> {
            if (cellClickHandler != null) {
                int row = (int) (event.getY() / cellSize);
                int col = (int) (event.getX() / cellSize);
                cellClickHandler.accept(new Position(row, col));
            }
        });
    }

    public void setCellClickHandler(Consumer<Position> cellClickHandler) {
        this.cellClickHandler = cellClickHandler;
    }

    /**
     * Draw the whole maze again.
     * result can be null (no search done yet). Then only the maze is drawn.
     */
    public void draw(Grid grid, Position robotPosition, PathResult result) {
        int rows = grid.getRows();
        int cols = grid.getCols();

        // Big grids get smaller cells, so the board always fits on the screen.
        cellSize = Math.min(MAX_CELL_SIZE, Math.min(MAX_BOARD_SIZE / cols, MAX_BOARD_SIZE / rows));
        setWidth(cols * cellSize);
        setHeight(rows * cellSize);

        Set<Position> explored = new HashSet<>();
        Set<Position> path = new HashSet<>();
        if (result != null) {
            explored.addAll(result.getExploredOrder());
            path.addAll(result.getPath());
        }

        GraphicsContext g = getGraphicsContext2D(); // the "pen"
        g.clearRect(0, 0, getWidth(), getHeight());

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Position position = new Position(r, c);
                g.setFill(colorOf(grid.getCell(position), position, explored, path));
                g.fillRect(c * cellSize, r * cellSize, cellSize, cellSize);
                g.setStroke(Color.LIGHTGRAY);
                g.strokeRect(c * cellSize, r * cellSize, cellSize, cellSize);
            }
        }

        drawMarker(g, grid.getStart(), Color.LIGHTSKYBLUE, "S");
        drawMarker(g, grid.getGoal(), Color.LIGHTGREEN, "G");
        drawRobot(g, robotPosition);
    }

    // Which color should this cell have?
    // POLYMORPHISM: cell.isWalkable() runs the Cell or the Obstacle version.
    private Color colorOf(Cell cell, Position position, Set<Position> explored, Set<Position> path) {
        if (!cell.isWalkable()) {
            return Color.DARKSLATEGRAY;       // wall
        }
        if (path.contains(position)) {
            return Color.MEDIUMAQUAMARINE;    // the final path (teal)
        }
        if (explored.contains(position)) {
            return Color.LIGHTBLUE;           // cells the algorithm looked at
        }
        if (cell.getCost() > 1) {
            return Color.BURLYWOOD;           // "mud" (costs more)
        }
        return Color.WHITE;
    }

    // Start and goal: a colored square with a letter
    private void drawMarker(GraphicsContext g, Position position, Color color, String letter) {
        if (position == null) {
            return;
        }
        double x = position.getCol() * cellSize;
        double y = position.getRow() * cellSize;
        g.setFill(color);
        g.fillRect(x, y, cellSize, cellSize);
        g.setFill(Color.BLACK);
        g.setFont(Font.font(cellSize * 0.5));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(letter, x + cellSize / 2, y + cellSize / 2);
    }

    // The robot: a blue circle
    private void drawRobot(GraphicsContext g, Position position) {
        if (position == null) {
            return;
        }
        double size = cellSize * 0.6;
        double x = position.getCol() * cellSize + (cellSize - size) / 2;
        double y = position.getRow() * cellSize + (cellSize - size) / 2;
        g.setFill(Color.ROYALBLUE);
        g.fillOval(x, y, size, size);
    }
}

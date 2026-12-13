package com.robomind.view;

import com.robomind.algorithm.AStarAlgorithm;
import com.robomind.algorithm.BFSAlgorithm;
import com.robomind.algorithm.ComparisonEntry;        // NEW
import com.robomind.algorithm.DFSAlgorithm;
import com.robomind.algorithm.DijkstraAlgorithm;
import com.robomind.algorithm.PathResult;
import com.robomind.algorithm.PathfindingAlgorithm;
import com.robomind.algorithm.PerformanceAnalyzer;    // NEW
import com.robomind.controller.SimulationController;
import com.robomind.controller.SimulationListener;
import com.robomind.controller.SimulationState;
import com.robomind.exception.InvalidGridException;
import com.robomind.exception.StorageException;
import com.robomind.model.Position;
import com.robomind.storage.MazeData;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.concurrent.Task;                        // NEW
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;                 // NEW
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.List;                                // NEW

/**
 * The main window (the VIEW in MVC).
 *
 * OOP: "extends Application" (INHERITANCE) AND "implements SimulationListener"
 * (INTERFACE). The controller calls our on...() methods when something happens.
 *
 * IMPORTANT: the controller calls them from the BACKGROUND thread, but only the
 * JavaFX thread may touch the window. So every method here wraps its work in
 * Platform.runLater(...), which means "JavaFX thread, please do this for me".
 */
public class MainApp extends Application implements SimulationListener {

    private static final int DEFAULT_SIZE = 12;
    private static final double BOARD_AREA = 560; // same number as in GridCanvas

    private Stage stage; // the file dialogs need to know the window

    private SimulationController controller;
    private final GridCanvas canvas = new GridCanvas();

    // NEW - COMPOSITION: the window "has a" PerformanceAnalyzer for the Compare button.
    private final PerformanceAnalyzer analyzer = new PerformanceAnalyzer();

    private ComboBox<String> algorithmBox;
    private ComboBox<String> speedBox;
    private ComboBox<String> modeBox;
    private ComboBox<Integer> sizeBox;
    private Button startButton;
    private Button pauseButton;
    private Button resetButton;
    private Button newGridButton;
    private Button saveButton;
    private Button loadButton;
    private Button compareButton;                     // NEW
    private Label statusLabel;
    private Label pathLengthLabel;
    private Label nodesLabel;
    private Label timeLabel;
    private Label stepsLabel;

    // The result we are drawing now. Only the JavaFX thread touches it.
    private PathResult shownResult;

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        try {
            controller = new SimulationController(DEFAULT_SIZE, DEFAULT_SIZE);
        } catch (InvalidGridException e) {
            // Cannot happen for 12 x 12, but Java forces us to handle it.
            throw new IllegalStateException("Default grid size is wrong", e);
        }
        controller.setListener(this); // "tell ME when something happens"
        canvas.setCellClickHandler(this::handleCellClick);

        // The board has a fixed area, so the window does not change size.
        StackPane boardArea = new StackPane(canvas);
        boardArea.setMinSize(BOARD_AREA, BOARD_AREA);
        boardArea.setPrefSize(BOARD_AREA, BOARD_AREA);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));
        root.setCenter(boardArea);
        root.setRight(buildControlPanel());

        stage.setTitle("RoboMind - Intelligent Robot Navigation Simulator");
        stage.setScene(new Scene(root));
        stage.show();

        showState(SimulationState.IDLE);
        redraw(controller.getRobot().getPosition());
    }

    // ------------------------------------------------------------------
    // Building the right-side panel
    // ------------------------------------------------------------------

    private VBox buildControlPanel() {
        Label title = new Label("RoboMind");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        algorithmBox = new ComboBox<>();
        algorithmBox.getItems().addAll("BFS", "DFS", "Dijkstra", "A*");
        algorithmBox.setValue("BFS");
        algorithmBox.setOnAction(e ->
                controller.setAlgorithm(createAlgorithm(algorithmBox.getValue())));

        speedBox = new ComboBox<>();
        speedBox.getItems().addAll("Slow", "Normal", "Fast");
        speedBox.setValue("Normal");
        speedBox.setOnAction(e ->
                controller.setStepDelayMillis(delayFor(speedBox.getValue())));

        modeBox = new ComboBox<>();
        modeBox.getItems().addAll("Wall", "Start", "Goal");
        modeBox.setValue("Wall");

        Label hint = new Label("Click a cell in the maze. Wall mode: click again to remove it.");
        hint.setWrapText(true);

        sizeBox = new ComboBox<>();
        sizeBox.getItems().addAll(8, 10, 12, 15, 20);
        sizeBox.setValue(DEFAULT_SIZE);

        newGridButton = new Button("New Grid");
        newGridButton.setOnAction(e -> {
            try {
                controller.newGrid(sizeBox.getValue(), sizeBox.getValue());
            } catch (InvalidGridException ex) {
                showError(ex.getMessage());
            }
        });

        saveButton = new Button("Save Maze");
        saveButton.setOnAction(e -> handleSave());
        loadButton = new Button("Load Maze");
        loadButton.setOnAction(e -> handleLoad());

        startButton = new Button("Start");
        startButton.setOnAction(e -> controller.start());

        pauseButton = new Button("Pause");
        pauseButton.setOnAction(e -> {
            if (controller.getState() == SimulationState.PAUSED) {
                controller.resume();
            } else {
                controller.pause();
            }
        });

        resetButton = new Button("Reset");
        resetButton.setOnAction(e -> controller.reset());

        // NEW: the Compare button
        compareButton = new Button("Compare All Algorithms");
        compareButton.setOnAction(e -> handleCompare());

        statusLabel = new Label("Ready");
        statusLabel.setStyle("-fx-font-weight: bold;");
        pathLengthLabel = new Label("Path length: -");
        nodesLabel = new Label("Nodes explored: -");
        timeLabel = new Label("Time: -");
        stepsLabel = new Label("Steps taken: 0");

        HBox buttons = new HBox(8, startButton, pauseButton, resetButton);

        VBox panel = new VBox(8,
                title,
                new Label("Algorithm:"), algorithmBox,
                new Label("Speed:"), speedBox,
                new Label("Click mode:"), modeBox, hint,
                new Label("Grid size:"), new HBox(8, sizeBox, newGridButton),
                new HBox(8, saveButton, loadButton),
                buttons,
                compareButton,                                   // NEW
                new Label("Status:"), statusLabel,
                new Label("Performance:"), pathLengthLabel, nodesLabel, timeLabel, stepsLabel);
        panel.setPadding(new Insets(0, 0, 0, 15));
        panel.setPrefWidth(240);
        return panel;
    }

    // ------------------------------------------------------------------
    // User actions
    // ------------------------------------------------------------------

    private void handleCellClick(Position position) {
        try {
            String mode = modeBox.getValue();
            if ("Start".equals(mode)) {
                controller.setStart(position);
            } else if ("Goal".equals(mode)) {
                controller.setGoal(position);
            } else {
                controller.toggleObstacle(position);
            }
        } catch (InvalidGridException e) {
            showError(e.getMessage()); // a wrong action shows a message, no crash
        }
    }

    private void handleSave() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save maze");
        chooser.setInitialFileName("maze.json");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("RoboMind maze (*.json)", "*.json"));

        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return; // the user pressed Cancel
        }
        try {
            controller.saveMaze(file.toPath());
            showInfo("Maze saved: " + file.getName());
        } catch (StorageException e) {
            showError(e.getMessage()); // for example: no permission to write there
        }
    }

    private void handleLoad() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load maze");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("RoboMind maze (*.json)", "*.json"));

        File file = chooser.showOpenDialog(stage);
        if (file == null) {
            return; // the user pressed Cancel
        }
        try {
            MazeData data = controller.loadMaze(file.toPath());
            // Show the algorithm that was saved in the file (if we know it)
            if (data.getAlgorithm() != null
                    && algorithmBox.getItems().contains(data.getAlgorithm())) {
                algorithmBox.setValue(data.getAlgorithm());
            }
        } catch (StorageException | InvalidGridException e) {
            showError(e.getMessage()); // a broken file shows a message, no crash
        }
    }

    // NEW: the Compare button. The comparison runs on a BACKGROUND thread.
    private void handleCompare() {
        compareButton.setDisable(true);

        // A Task = a background job that gives a result back when it finishes.
        // This is an ANONYMOUS INNER CLASS: a class with no name, written on the spot.
        Task<List<ComparisonEntry>> task = new Task<List<ComparisonEntry>>() {
            @Override
            protected List<ComparisonEntry> call() throws Exception {
                return analyzer.compare(controller.getGrid());
            }
        };

        // JavaFX runs these two on the JavaFX thread by itself,
        // so a Task does not need Platform.runLater().
        task.setOnSucceeded(e -> {
            compareButton.setDisable(false);
            showComparison(task.getValue());
        });
        task.setOnFailed(e -> {
            compareButton.setDisable(false);
            showError(task.getException().getMessage());
        });

        Thread thread = new Thread(task, "robomind-compare");
        thread.setDaemon(true);
        thread.start();
    }

    // NEW: a new small window with the comparison table (plain text).
    private void showComparison(List<ComparisonEntry> entries) {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%-10s %6s %6s %10s %11s\n",
                "Algorithm", "Moves", "Cost", "Explored", "Time (ms)"));
        text.append("-".repeat(47)).append("\n");
        for (ComparisonEntry entry : entries) {
            if (entry.isPathFound()) {
                text.append(String.format("%-10s %6d %6d %10d %11.4f\n",
                        entry.getAlgorithmName(), entry.getPathLength(), entry.getTotalCost(),
                        entry.getNodesExplored(), entry.getTimeMillis()));
            } else {
                text.append(String.format("%-10s no path found\n", entry.getAlgorithmName()));
            }
        }
        text.append("\n");
        text.append("Moves    = number of steps on the path\n");
        text.append("Cost     = total cost of the path\n");
        text.append("Explored = cells the algorithm looked at\n");
        text.append("Time     = average of 20 runs\n");

        TextArea area = new TextArea(text.toString());
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Consolas', 'Monospaced'; -fx-font-size: 14px;");

        Stage window = new Stage();
        window.setTitle("Algorithm comparison");
        window.setScene(new Scene(area, 540, 300));
        window.show();
    }

    // Turns the text from the drop-down into a real algorithm object.
    // The return type is the INTERFACE, so we can return any of the 4 classes.
    private PathfindingAlgorithm createAlgorithm(String name) {
        switch (name) {
            case "DFS":
                return new DFSAlgorithm();
            case "Dijkstra":
                return new DijkstraAlgorithm();
            case "A*":
                return new AStarAlgorithm();
            default:
                return new BFSAlgorithm();
        }
    }

    private int delayFor(String speed) {
        switch (speed) {
            case "Slow":
                return 600;
            case "Fast":
                return 80;
            default:
                return 300;
        }
    }

    // ------------------------------------------------------------------
    // SimulationListener: the controller calls these from the background
    // thread, so each one uses Platform.runLater(...)
    // ------------------------------------------------------------------

    @Override
    public void onStateChanged(SimulationState newState) {
        Platform.runLater(() -> showState(newState));
    }

    @Override
    public void onGridChanged() {
        Platform.runLater(() -> {
            shownResult = null;
            pathLengthLabel.setText("Path length: -");
            nodesLabel.setText("Nodes explored: -");
            timeLabel.setText("Time: -");
            stepsLabel.setText("Steps taken: 0");
            redraw(controller.getRobot().getPosition());
        });
    }

    @Override
    public void onSearchFinished(PathResult result) {
        Platform.runLater(() -> {
            shownResult = result;
            pathLengthLabel.setText("Path length: " + result.getPathLength() + " moves");
            nodesLabel.setText("Nodes explored: " + result.getNodesExplored());
            timeLabel.setText(String.format("Time: %.3f ms", result.getExecutionTimeMillis()));
            stepsLabel.setText("Steps taken: 0");
            redraw(result.getPath().get(0)); // the robot is on the start cell
        });
    }

    @Override
    public void onRobotMoved(Position position, int stepsTaken) {
        Platform.runLater(() -> {
            stepsLabel.setText("Steps taken: " + stepsTaken);
            redraw(position);
        });
    }

    @Override
    public void onError(String message) {
        Platform.runLater(() -> showError(message));
    }

    // ------------------------------------------------------------------
    // Small helpers (they run on the JavaFX thread)
    // ------------------------------------------------------------------

    private void showState(SimulationState state) {
        statusLabel.setText(state.getLabel());
        boolean busy = state == SimulationState.SEARCHING
                || state == SimulationState.RUNNING
                || state == SimulationState.PAUSED;
        startButton.setDisable(busy);
        pauseButton.setDisable(state != SimulationState.RUNNING && state != SimulationState.PAUSED);
        pauseButton.setText(state == SimulationState.PAUSED ? "Resume" : "Pause");
    }

    private void redraw(Position robotPosition) {
        canvas.draw(controller.getGrid(), robotPosition, shownResult);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("RoboMind");
        alert.setHeaderText("Something went wrong");
        alert.setContentText(message);
        alert.show();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("RoboMind");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
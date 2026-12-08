/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point3D;
import javafx.scene.canvas.Canvas;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.scene.layout.Pane;

/**
 * FXML Controller class
 *
 * @author anasi
 */
public class SimulationController implements Initializable {

    @FXML
    private Canvas simulationCanvas;

    @FXML
    private Pane simulationPane;

    @FXML
    private Pane canvasPane;

    @FXML
    private ComboBox<String> bodyPicker;

    @FXML
    private ComboBox<String> playbackSpeed;

    @FXML
    private VBox simulationSidebar;

    @FXML
    private ScrollPane sidebarScroll;

    @FXML
    private VBox informationPanel;

    @FXML
    private Label bodyName, bodyMass, bodyRadius, bodySpeed, bodyVelocity, sunDistance, bodyDescription;

    @FXML
    private VBox planetStory, planetFieldNotes;

    @FXML
    private Label planetFacts, planetHistory, planetNotes;

    @FXML
    private LineChart<Number, Number> energyChart;

    @FXML
    private Button sidebarToggleButton;

    @FXML
    private Button pauseButton, stepButton, profileButton;

    @FXML
    private MenuItem pauseMenuItem;

    @FXML
    private CheckMenuItem showOrbitTrails, showBodyLabels;

    private static final int ENERGY_SAMPLE_DAYS = 10;
    private static final int MEASUREMENT_SAMPLE_DAYS = 5;
    private static final int MAX_ENERGY_POINTS = 240;
    private static final double SOLAR_MASS_KG = 1.9884e30;
    private static final double SECONDS_PER_DAY = 86400;

    private final Set<KeyCode> keys = EnumSet.noneOf(KeyCode.class);
    private final SimulationClock clock = new SimulationClock();
    private final XYChart.Series<Number, Number> energySeries = new XYChart.Series<>();
    private AnimationTimer animationTimer;
    private boolean renderNeeded = true;
    private boolean paused;
    private int stepsPerSecond = SimulationClock.DEFAULT_STEPS_PER_SECOND;
    private Simulation simulation;
    private SimulationView simulationView;
    private Body selectedBody;
    private Body pressedBody;
    private boolean updatingBodyPicker;
    private final long durationDays;
    private final double timestep;
    private SimulationSave pendingCameraRestore;
    private List<Body> selectableBodies;

    @FXML
    private Label simulationTimeLabel;

    /** Creates a default run when the simulation FXML is opened directly. */
    public SimulationController() {
        this(new Simulation(SetupController.DEFAULT_TIMESTEP, SolarSystemData.newSimulationBodies()),
                SetupController.DEFAULT_DURATION, null);
    }

    /**
     * Assigns a new or loaded run to this controller before JavaFX initializes the screen.
     *
     * @param simulation the run for this screen
     * @param durationDays the requested length of the run, or zero for a continuous run
     * @param saved the camera and selection to restore, or {@code null} for a new run
     */
    SimulationController(Simulation simulation, long durationDays, SimulationSave saved) {
        this.simulation = simulation;
        this.timestep = simulation.getTimestep();
        this.durationDays = durationDays;
        this.pendingCameraRestore = saved;
    }

    /**
     * Configures the canvas, chart, and input handlers, restores any saved settings, and starts the
     * animation timer.
     *
     * @param url the location of the FXML resource supplied by JavaFX
     * @param rb the resource bundle supplied by JavaFX
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Make the simulation canvas the same size as the program
        simulationCanvas.widthProperty().bind(canvasPane.widthProperty());
        simulationCanvas.heightProperty().bind(canvasPane.heightProperty());

        simulationView = new SimulationView(simulationCanvas, simulation);
        simulationCanvas.widthProperty().addListener(observable -> renderNeeded = true);
        simulationCanvas.heightProperty().addListener(observable -> renderNeeded = true);

        simulationSidebar.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.min(440, Math.max(320, simulationPane.getWidth() * 0.36)),
                simulationPane.widthProperty()));
        energyChart.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> Math.min(380, Math.max(250, sidebarScroll.getViewportBounds().getHeight() * 0.6)),
                sidebarScroll.viewportBoundsProperty()));
        simulationSidebar.managedProperty().bind(simulationSidebar.visibleProperty());
        profileButton.disableProperty().bind(informationPanel.visibleProperty().not());

        NumberAxis energyAxis = (NumberAxis) energyChart.getYAxis();
        energyAxis.setTickLabelFormatter(new NumberAxis.DefaultFormatter(energyAxis) {
            /**
             * Formats an energy axis value in scientific notation.
             *
             * @param value the numeric tick value
             * @return the formatted tick label with five digits after the decimal point
             */
            @Override
            public String toString(Number value) {
                return String.format(Locale.ROOT, "%.5e", value.doubleValue());
            }
        });
        energyChart.getData().add(energySeries);
        playbackSpeed.getItems().setAll("0.5×", "1×", "2×", "4×");
        playbackSpeed.getSelectionModel().select(1);
        playbackSpeed.setOnAction(event -> {
            stepsPerSecond = switch (playbackSpeed.getValue()) {
                case "0.5×" -> 15;
                case "2×" -> 60;
                case "4×" -> 120;
                default -> SimulationClock.DEFAULT_STEPS_PER_SECOND;
            };
            clock.reset();
        });
        startRunDisplays();

        bodyPicker.setOnAction(event -> {
            int index = bodyPicker.getSelectionModel().getSelectedIndex();
            if (index >= 0 && !updatingBodyPicker) {
                selectBody(selectableBodies.get(index), true);
                simulationPane.requestFocus();
            }
        });

        simulationCanvas.setOnMouseClicked(event -> {
            Body body = pressedBody;
            pressedBody = null;
            if (event.getButton() == MouseButton.PRIMARY && event.isStillSincePress() && body != null) {
                selectBodyInPicker(body, simulationView.isFocused());
            }
            simulationPane.requestFocus();
        });

        // Initializes mouse controls like dragging and zooming
        initializeMouseControls();
        simulationPane.setFocusTraversable(true);
        simulationPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode code = event.getCode();
            boolean firstPress = keys.add(code);
            if (code == KeyCode.ESCAPE && !bodyPicker.isShowing()) {
                event.consume();
                if (firstPress) {
                    pauseSimulation();
                    keys.add(code);
                }
            } else if ((code == KeyCode.UP || code == KeyCode.DOWN)
                    && !bodyPicker.isFocused()) {
                double factor = code == KeyCode.UP ? 1.2 : 0.8;
                simulationView.zoomAt(0, 0, factor);
                renderNeeded = true;
                event.consume();
            }
        });
        simulationPane.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.remove(event.getCode()));

        animationTimer = new AnimationTimer() {
            /**
             * Advances and redraws the simulation on each JavaFX animation pulse.
             *
             * @param now the animation pulse timestamp in nanoseconds
             */
            @Override
            public void handle(long now) {
                advanceSimulation(now);
            }
        };
        simulationPane.sceneProperty().addListener((observable, previousScene, currentScene) -> {
            clock.reset();
            if (currentScene == null) {
                animationTimer.stop();
            } else {
                animationTimer.start();
            }
        });
    }

    /**
     * Restores any pending camera state, handles movement, advances physics, updates sampled
     * displays, and redraws the canvas.
     *
     * @param now the animation pulse timestamp in nanoseconds
     */
    private void advanceSimulation(long now) {
        if (pendingCameraRestore != null && simulationCanvas.getWidth() > 0 && simulationCanvas.getHeight() > 0) {
            simulationView.restoreCamera(pendingCameraRestore);
            int selectedIndex = pendingCameraRestore.getSelectedPlanet();
            if (selectedIndex >= 0 && selectedIndex < selectableBodies.size()) {
                selectBodyInPicker(selectableBodies.get(selectedIndex), false);
            }
            SimulationSave.FocusView focus = pendingCameraRestore.getFocusView();
            if (focus != null && selectedBody != null) {
                simulationView.focusOn(selectedBody);
                simulationView.restoreFocusView(focus);
            }
            pendingCameraRestore = null;
            renderNeeded = true;
        }
        if (!simulationView.isFocused()) {
            if (keys.contains(KeyCode.W)) {
                simulationView.moveCameraBy(0, 10);
                renderNeeded = true;
            } else if (keys.contains(KeyCode.S)) {
                simulationView.moveCameraBy(0, -10);
                renderNeeded = true;
            } else if (keys.contains(KeyCode.D)) {
                simulationView.moveCameraBy(-10, 0);
                renderNeeded = true;
            } else if (keys.contains(KeyCode.A)) {
                simulationView.moveCameraBy(10, 0);
                renderNeeded = true;
            }
        }

        int steps = paused ? 0 : clock.stepsDue(now, stepsPerSecond);
        for (int step = 0; step < steps && (durationDays == 0 || simulation.getElapsedDays() < durationDays); step++) {
            advancePhysics();
            renderNeeded = true;
        }
        if (renderNeeded) {
            simulationView.render();
            renderNeeded = false;
        }
    }

    /** Advances by one configured timestep and refreshes displays at their sample intervals. */
    private void advancePhysics() {
        double previousDay = simulation.getElapsedDays();
        if (durationDays == 0 || previousDay < durationDays) {
            double step = durationDays == 0 ? timestep : Math.min(timestep, durationDays - previousDay);
            simulation.setTimestep(step);
            simulation.update();
            double day = simulation.getElapsedDays();
            boolean finished = durationDays > 0 && day >= durationDays;
            updateTimeLabel();
            if (selectedBody != null && (finished || crossedSampleDay(previousDay, day, MEASUREMENT_SAMPLE_DAYS))) {
                updateMeasurements();
            }
            if (finished || crossedSampleDay(previousDay, day, ENERGY_SAMPLE_DAYS)) {
                sampleEnergy();
            }
        }
    }

    /**
     * Checks whether a timestep crossed a scheduled sampling boundary.
     *
     * @param previousDay the time before the update in days
     * @param day the time after the update in days
     * @param interval the spacing between samples in days
     * @return whether the new time reached a later sampling interval
     */
    private static boolean crossedSampleDay(double previousDay, double day, int interval) {
        return Math.floor(day / interval) > Math.floor(previousDay / interval);
    }

    /**
     * Displays the current simulation day or reports that the configured duration is complete.
     */
    private void updateTimeLabel() {
        double day = simulation.getElapsedDays();
        boolean finished = durationDays > 0 && day >= durationDays;
        stepButton.setDisable(!paused || finished);
        String text = finished ? "Simulation complete: " + durationDays + " days"
                : (paused ? "Paused · " : "") + "Day " + (long) day + (durationDays == 0 ? "" : " / " + durationDays);
        if (!text.equals(simulationTimeLabel.getText())) {
            simulationTimeLabel.setText(text);
        }
    }

    private double previousMouseX;
    private double previousMouseY;

    /**
     * Connects mouse dragging and scrolling to camera movement and zoom on the canvas.
     */
    private void initializeMouseControls() {
        simulationCanvas.setOnMousePressed(event -> {
            // Remember the body before it can move away during the click.
            pressedBody = event.getButton() == MouseButton.PRIMARY
                    ? simulationView.findBody(event.getX(), event.getY()) : null;
            previousMouseX = event.getX();
            previousMouseY = event.getY();
        });
        simulationCanvas.setOnMouseDragged(event -> {
            if (event.isPrimaryButtonDown()) {
                simulationView.moveCameraBy(event.getX() - previousMouseX, event.getY() - previousMouseY);
                renderNeeded = true;
                previousMouseX = event.getX();
                previousMouseY = event.getY();
            }
        });
        simulationCanvas.setOnScroll(event -> {
            double factor = event.getDeltaY() > 0 ? 1.2 : 0.8;
            simulationView.zoomAt(event.getX() - simulationCanvas.getWidth() / 2,
                    event.getY() - simulationCanvas.getHeight() / 2, factor);
            renderNeeded = true;
        });
    }

    /**
     * Updates the highlighted body and its information and optionally makes the camera follow it.
     *
     * @param body the body to select
     * @param focusCamera whether the camera should follow the selected body
     */
    private void selectBody(Body body, boolean focusCamera) {
        selectedBody = body;
        if (focusCamera) {
            simulationView.focusOn(body);
        } else {
            simulationView.setSelectedBody(body);
        }
        bodyName.setText(body.getName());
        bodyMass.setText(String.format(Locale.ROOT, "Mass: %.3e kg", body.getMass() * SOLAR_MASS_KG));
        bodyRadius.setText(String.format(Locale.ROOT, "Radius: %,.1f km", body.getRadius() / SolarSystemData.kmToAU(1)));
        showBodyDescription(body.getDescription());
        updateMeasurements();
        informationPanel.setVisible(true);
        simulationView.render();
    }

    /**
     * Displays the description and gives the planet profile sections their own headings.
     *
     * @param description the selected body's description from the solar system data
     */
    private void showBodyDescription(String description) {
        String[] sections = description.split("\n\n(?:Key facts|History and exploration|Look closer)\n", 4);
        bodyDescription.setText(sections[0]);
        boolean hasPlanetStory = sections.length >= 3;
        planetStory.setVisible(hasPlanetStory);
        planetFacts.setText(hasPlanetStory ? sections[1] : "");
        planetHistory.setText(hasPlanetStory ? sections[2] : "");
        planetFieldNotes.setVisible(sections.length == 4);
        planetNotes.setText(sections.length == 4 ? sections[3] : "");
    }

    /**
     * Advances the picker to the next planet, starting again at Mercury after Neptune or when the
     * Sun is selected.
     */
    @FXML
    private void selectNextPlanet() {
        int selectedIndex = bodyPicker.getSelectionModel().getSelectedIndex();
        // The Sun is the last picker entry, after Neptune.
        int planetCount = selectableBodies.size() - 1;
        int nextIndex = selectedIndex >= planetCount - 1 ? 0 : selectedIndex + 1;
        bodyPicker.getSelectionModel().select(nextIndex);
    }

    /** Moves backward through the planet picker and wraps from Mercury to Neptune. */
    @FXML
    private void selectPreviousPlanet() {
        int selectedIndex = bodyPicker.getSelectionModel().getSelectedIndex();
        int lastPlanet = selectableBodies.size() - 2;
        int previousIndex = selectedIndex <= 0 || selectedIndex > lastPlanet ? lastPlanet : selectedIndex - 1;
        bodyPicker.getSelectionModel().select(previousIndex);
    }

    /** Scrolls past the energy chart to the current planet's information card. */
    @FXML
    private void jumpToPlanetProfile() {
        double scrollableHeight = sidebarScroll.getContent().getLayoutBounds().getHeight()
                - sidebarScroll.getViewportBounds().getHeight();
        if (scrollableHeight > 0) {
            sidebarScroll.setVvalue(Math.min(1, informationPanel.getLayoutY() / scrollableHeight));
        }
    }

    /**
     * Synchronizes the picker with a programmatic selection and applies the requested camera
     * behavior.
     *
     * @param body the body to select
     * @param focusCamera whether the camera should follow the selected body
     */
    private void selectBodyInPicker(Body body, boolean focusCamera) {
        updatingBodyPicker = true;
        bodyPicker.getSelectionModel().select(selectableBodies.indexOf(body));
        updatingBodyPicker = false;
        selectBody(body, focusCamera);
    }

    /**
     * Starts following the selected body and redraws the canvas.
     */
    @FXML
    private void focusOnSelectedBody() {
        if (selectedBody != null) {
            simulationView.focusOn(selectedBody);
            simulationView.render();
            simulationPane.requestFocus();
        }
    }

    /**
     * Stops following the selected body while keeping its highlight and the current view.
     */
    @FXML
    private void unfocusSelectedBody() {
        if (selectedBody != null) {
            simulationView.setSelectedBody(selectedBody);
            simulationView.render();
            simulationPane.requestFocus();
        }
    }

    /**
     * Refreshes the selected body's speed, velocity components, and distance from the Sun.
     */
    private void updateMeasurements() {
        Body sun = simulation.getBodies().get(0);
        double distance = selectedBody.getPosition().distance(sun.getPosition());
        Point3D velocity = selectedBody.getVelocity().multiply(1 / (SolarSystemData.kmToAU(1) * SECONDS_PER_DAY));
        bodySpeed.setText(String.format(Locale.ROOT, "Speed: %.2f km/s", velocity.magnitude()));
        bodyVelocity.setText(String.format(Locale.ROOT, "Velocity (x, y, z): %.2f, %.2f, %.2f km/s",
                velocity.getX(), velocity.getY(), velocity.getZ()));
        sunDistance.setText(String.format(Locale.ROOT, "Distance from Sun: %.3f AU", distance));
    }

    /**
     * Clears the current selection, hides the information panel, and restores the previous overview
     * camera.
     */
    @FXML
    private void returnToOverview() {
        selectedBody = null;
        bodyPicker.getSelectionModel().clearSelection();
        simulationView.returnToOverview();
        simulationView.setSelectedBody(null);
        informationPanel.setVisible(false);
        simulationPane.requestFocus();
        simulationView.render();
    }

    /**
     * Records the system's current energy if it is finite and removes the oldest sample when the
     * series is full.
     */
    private void sampleEnergy() {
        double energy = simulation.getTotalEnergy();
        if (Double.isFinite(energy)) {
            if (energySeries.getData().size() == MAX_ENERGY_POINTS) {
                energySeries.getData().remove(0);
            }
            energySeries.getData().add(new XYChart.Data<>(simulation.getElapsedDays(), energy));
        }
    }

    /**
     * Hides or shows the whole sidebar and updates the toggle label while keeping the current chart
     * data.
     */
    @FXML
    private void toggleSimulationSidebar() {
        boolean showSidebar = !simulationSidebar.isVisible();
        simulationSidebar.setVisible(showSidebar);
        if (showSidebar) {
            energyChart.getData().add(energySeries);
        } else {
            energyChart.getData().remove(energySeries);
        }
        sidebarToggleButton.setText(showSidebar ? "Hide Sidebar" : "Show Sidebar");
    }

    /** Applies the View menu's orbit trail and body name settings on the next frame. */
    @FXML
    private void updateDisplayOptions() {
        simulationView.setDisplayOptions(showOrbitTrails.isSelected(), showBodyLabels.isSelected());
        renderNeeded = true;
    }

    /**
     * Creates a new simulation from the starting positions using the current settings and refreshes
     * the view.
     */
    @FXML
    private void resetSimulation() {
        simulation = new Simulation(timestep, SolarSystemData.newSimulationBodies());
        simulationView.reset(simulation);
        startRunDisplays();
    }

    /**
     * Rebuilds the body picker, returns to the overview, and seeds the energy chart for a new or
     * restored run.
     */
    private void startRunDisplays() {
        clock.reset();
        List<Body> bodies = simulation.getBodies();
        // Version 1 saves index Mercury through Neptune from zero. Add the Sun last.
        selectableBodies = new ArrayList<>(bodies.subList(1, bodies.size()));
        selectableBodies.add(bodies.get(0));
        bodyPicker.getItems().setAll(selectableBodies.stream().map(Body::getName).toList());
        updateTimeLabel();
        returnToOverview();
        energySeries.getData().clear();
        sampleEnergy();
    }

    /**
     * Pauses or resumes physics while keeping camera and planet controls available.
     */
    @FXML
    private void pauseSimulation() {
        paused = !paused;
        keys.clear();
        clock.reset();
        pauseButton.setText(paused ? "Resume" : "Pause");
        pauseMenuItem.setText(paused ? "_Resume Simulation" : "_Pause Simulation");
        updateTimeLabel();
        simulationPane.requestFocus();
    }

    /** Advances exactly one physics update while the simulation is paused. */
    @FXML
    private void stepSimulation() {
        if (paused && !stepButton.isDisabled()) {
            advancePhysics();
            renderNeeded = true;
        }
    }

    /**
     * Clears the selected body and resets the camera to the centered full-system view.
     */
    @FXML
    private void showFullSystem() {
        returnToOverview();
        simulationView.showFullSystem();
        simulationView.render();
    }

    // ActionEvents for the menu items
    /**
     * Stops the simulation timer and returns to the main menu.
     *
     * @param event the exit to main menu action
     * @throws IOException if the main menu layout cannot be loaded
     */
    @FXML
    void onMenuItemExitToMainMenu(ActionEvent event) throws IOException {
        animationTimer.stop();
        App.setRoot("primary");
    }

    /**
     * Closes the application window from the File menu.
     *
     * @param event the exit action
     */
    @FXML
    void onMenuItemExit(ActionEvent event) {
        App.closeWindow();
    }

    /**
     * Pauses or resumes the simulation from the Edit menu.
     *
     * @param event the pause action
     */
    @FXML
    void onMenuItemPauseSimulation(ActionEvent event) {
        pauseSimulation();
    }

    /**
     * Pauses updates while choosing a destination and writing the current simulation state to a
     * file.
     *
     * @param event the save simulation action
     */
    @FXML
    void onMenuItemSaveSimulation(ActionEvent event) {
        animationTimer.stop();
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Save Simulation");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Simulation files", "*.txt"));
            File file = chooser.showSaveDialog(App.getPrimaryStage());
            if (file != null) {
                SimulationSave saved = simulationView.snapshot(timestep, durationDays,
                        bodyPicker.getSelectionModel().getSelectedIndex());
                saved.save(file);
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Save Simulation");
                alert.setHeaderText(null);
                alert.setContentText("Simulation saved to " + file.getName());
                alert.showAndWait();
            }
        } catch (IOException exception) {
            showFileError("Save Simulation", exception);
        } finally {
            clock.reset();
            animationTimer.start();
            simulationPane.requestFocus();
        }
    }

    /**
     * Pauses updates while choosing a saved file and replaces the current run if loading succeeds.
     *
     * @param event the load simulation action
     */
    @FXML
    void onMenuItemLoadSimulation(ActionEvent event) {
        animationTimer.stop();
        boolean loaded = false;
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Load Simulation");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Simulation files", "*.txt"));
            File file = chooser.showOpenDialog(App.getPrimaryStage());
            if (file != null) {
                SimulationSave saved = SimulationSave.load(file);
                App.openSavedSimulation(saved);
                loaded = true;
            }
        } catch (IOException exception) {
            showFileError("Load Simulation", exception);
        } finally {
            if (!loaded) {
                clock.reset();
                animationTimer.start();
                simulationPane.requestFocus();
            }
        }
    }

    /**
     * Displays an error dialog with the reason a file operation failed.
     *
     * @param title the title for the dialog
     * @param exception the error reported by the file operation
     */
    private void showFileError(String title, IOException exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("The file operation could not be completed.");
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

}

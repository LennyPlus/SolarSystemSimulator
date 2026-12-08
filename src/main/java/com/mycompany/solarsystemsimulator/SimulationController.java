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
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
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
    private VBox simulationSidebar;

    @FXML
    private ScrollPane sidebarScroll;

    @FXML
    private VBox informationPanel;

    @FXML
    private Label bodyName, bodyMass, bodyRadius, bodySpeed, bodyVelocity, sunDistance, bodyDescription;

    @FXML
    private LineChart<Number, Number> energyChart;

    @FXML
    private Button sidebarToggleButton;

    private static final long UPDATE_INTERVAL = 30_000_000; // About 30 physics updates per second.
    private static final int ENERGY_SAMPLE_DAYS = 10;
    private static final int MEASUREMENT_SAMPLE_DAYS = 5;
    private static final int MAX_ENERGY_POINTS = 240;
    private static final double SOLAR_MASS_KG = 1.9884e30;
    private static final double SECONDS_PER_DAY = 86400;

    private final Set<KeyCode> keys = EnumSet.noneOf(KeyCode.class);
    private final XYChart.Series<Number, Number> energySeries = new XYChart.Series<>();
    @FXML
    private MenuItem pauseMenuItem;

    private boolean paused;
    private long lastSimulationUpdate;
    private AnimationTimer animationTimer;
    private Simulation simulation;
    private SimulationView simulationView;
    private Body selectedBody;
    private Body pressedBody;
    private boolean updatingBodyPicker;
    private long durationDays;
    private double timestep;
    private SimulationSave pendingCameraRestore;
    private List<Body> selectableBodies;

    @FXML
    private Label simulationTimeLabel;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Make the simulation canvas the same size as the program
        simulationCanvas.widthProperty().bind(canvasPane.widthProperty());
        simulationCanvas.heightProperty().bind(canvasPane.heightProperty());

        SimulationSave saved = App.getSavedSimulation();
        if (saved != null) {
            SetupController.setSettings(saved.getTimestep(), saved.getLength());
        }
        timestep = SetupController.getTimestep();
        durationDays = SetupController.getSimulationLength();
        simulation = saved == null
                ? new Simulation(timestep, SolarSystemData.newSimulationBodies())
                : new Simulation(timestep, saved.getBodies(), saved.getElapsedDays());
        pendingCameraRestore = saved;
        simulationView = new SimulationView(simulationCanvas, simulation);

        simulationSidebar.prefWidthProperty().bind(Bindings.createDoubleBinding(
                () -> Math.min(440, Math.max(320, simulationPane.getWidth() * 0.36)),
                simulationPane.widthProperty()));
        energyChart.prefHeightProperty().bind(Bindings.createDoubleBinding(
                () -> Math.min(380, Math.max(250, sidebarScroll.getViewportBounds().getHeight() * 0.6)),
                sidebarScroll.viewportBoundsProperty()));
        simulationSidebar.managedProperty().bind(simulationSidebar.visibleProperty());

        NumberAxis energyAxis = (NumberAxis) energyChart.getYAxis();
        energyAxis.setTickLabelFormatter(new NumberAxis.DefaultFormatter(energyAxis) {
            @Override
            public String toString(Number value) {
                return String.format(Locale.ROOT, "%.5e", value.doubleValue());
            }
        });
        energyChart.getData().add(energySeries);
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
            boolean repeated = keys.contains(code);
            keys.add(code);
            if (code == KeyCode.ESCAPE && !bodyPicker.isShowing()) {
                event.consume();
                if (!repeated) {
                    pauseSimulation();
                    keys.add(code);
                }
            } else if ((code == KeyCode.UP || code == KeyCode.DOWN)
                    && !bodyPicker.isFocused()) {
                double factor = code == KeyCode.UP ? 1.2 : 0.8;
                simulationView.zoomAt(0, 0, factor);
                event.consume();
            }
        });
        simulationPane.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.remove(event.getCode()));

        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                advanceSimulation(now);
            }
        };
        animationTimer.start();
    }

    /**
     * Updates the simulation by one timestep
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
        }
        if (!simulationView.isFocused()) {
            if (keys.contains(KeyCode.W)) {
                simulationView.moveCameraBy(0, 10);
            } else if (keys.contains(KeyCode.S)) {
                simulationView.moveCameraBy(0, -10);
            } else if (keys.contains(KeyCode.D)) {
                simulationView.moveCameraBy(-10, 0);
            } else if (keys.contains(KeyCode.A)) {
                simulationView.moveCameraBy(10, 0);
            }
        }

        double previousDay = simulation.getElapsedDays();
        if (!paused && now - lastSimulationUpdate >= UPDATE_INTERVAL
                && (durationDays == 0 || previousDay < durationDays)) {
            lastSimulationUpdate = now;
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
        simulationView.render();
    }

    private static boolean crossedSampleDay(double previousDay, double day, int interval) {
        return Math.floor(day / interval) > Math.floor(previousDay / interval);
    }

    private void updateTimeLabel() {
        double day = simulation.getElapsedDays();
        if (durationDays > 0 && day >= durationDays) {
            simulationTimeLabel.setText("Simulation complete: " + durationDays + " days");
        } else {
            simulationTimeLabel.setText("Day " + (long) day + (durationDays == 0 ? "" : " / " + durationDays));
        }
        if (paused) {
            simulationTimeLabel.setText("Paused - " + simulationTimeLabel.getText());
        }
    }

    private double previousMouseX;
    private double previousMouseY;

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
                previousMouseX = event.getX();
                previousMouseY = event.getY();
            }
        });
        simulationCanvas.setOnScroll(event -> {
            double factor = event.getDeltaY() > 0 ? 1.2 : 0.8;
            simulationView.zoomAt(event.getX() - simulationCanvas.getWidth() / 2,
                    event.getY() - simulationCanvas.getHeight() / 2, factor);
        });
    }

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
        bodyDescription.setText(body.getDescription());
        updateMeasurements();
        informationPanel.setVisible(true);
        simulationView.render();
    }

    @FXML
    private void selectNextPlanet() {
        int selectedIndex = bodyPicker.getSelectionModel().getSelectedIndex();
        // The Sun is the last picker entry, after Neptune.
        int planetCount = selectableBodies.size() - 1;
        int nextIndex = selectedIndex >= planetCount - 1 ? 0 : selectedIndex + 1;
        bodyPicker.getSelectionModel().select(nextIndex);
    }

    private void selectBodyInPicker(Body body, boolean focusCamera) {
        updatingBodyPicker = true;
        bodyPicker.getSelectionModel().select(selectableBodies.indexOf(body));
        updatingBodyPicker = false;
        selectBody(body, focusCamera);
    }

    @FXML
    private void focusOnSelectedBody() {
        if (selectedBody != null) {
            simulationView.focusOn(selectedBody);
            simulationView.render();
            simulationPane.requestFocus();
        }
    }

    @FXML
    private void unfocusSelectedBody() {
        if (selectedBody != null) {
            simulationView.setSelectedBody(selectedBody);
            simulationView.render();
            simulationPane.requestFocus();
        }
    }

    private void updateMeasurements() {
        Body sun = simulation.getBodies().get(0);
        double distance = selectedBody.getPosition().distance(sun.getPosition());
        Point3D velocity = selectedBody.getVelocity().multiply(1 / (SolarSystemData.kmToAU(1) * SECONDS_PER_DAY));
        bodySpeed.setText(String.format(Locale.ROOT, "Speed: %.2f km/s", velocity.magnitude()));
        bodyVelocity.setText(String.format(Locale.ROOT, "Velocity (x, y, z): %.2f, %.2f, %.2f km/s",
                velocity.getX(), velocity.getY(), velocity.getZ()));
        sunDistance.setText(String.format(Locale.ROOT, "Distance from Sun: %.3f AU", distance));
    }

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

    private void sampleEnergy() {
        double energy = simulation.getTotalEnergy();
        if (Double.isFinite(energy)) {
            if (energySeries.getData().size() == MAX_ENERGY_POINTS) {
                energySeries.getData().remove(0);
            }
            energySeries.getData().add(new XYChart.Data<>(simulation.getElapsedDays(), energy));
        }
    }

    @FXML
    private void toggleSimulationSidebar() {
        boolean showSidebar = !simulationSidebar.isVisible();
        simulationSidebar.setVisible(showSidebar);
        sidebarToggleButton.setText(showSidebar ? "Hide Sidebar" : "Show Sidebar");
    }

    /**
     * Resets the entire simulation
     */
    @FXML
    private void resetSimulation() {
        simulation = new Simulation(timestep, SolarSystemData.newSimulationBodies());
        simulationView.reset(simulation);
        startRunDisplays();
    }

    private void startRunDisplays() {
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
     * Pauses or resumes the planets while keeping navigation available.
     */
    private void pauseSimulation() {
        paused = !paused;
        keys.clear();
        if (paused) {
            pauseMenuItem.setText("_Resume Simulation");
        } else {
            pauseMenuItem.setText("_Pause Simulation");
        }
        updateTimeLabel();
        simulationPane.requestFocus();
    }

    @FXML
    private void showFullSystem() {
        returnToOverview();
        simulationView.showFullSystem();
        simulationView.render();
    }

    // ActionEvents for the menu items
    @FXML
    void onMenuItemExitToMainMenu(ActionEvent event) throws IOException {
        animationTimer.stop();
        App.setRoot("primary");
    }
    
    @FXML
    void onMenuItemExit(ActionEvent event) {
        App.closeWindow();
    }
    
    @FXML
    void onMenuItemPauseSimulation(ActionEvent event) {
        pauseSimulation();
    }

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
            animationTimer.start();
            simulationPane.requestFocus();
        }
    }
    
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
                animationTimer.start();
                simulationPane.requestFocus();
            }
        }
    }

    private void showFileError(String title, IOException exception) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText("The file operation could not be completed.");
        alert.setContentText(exception.getMessage());
        alert.showAndWait();
    }

}

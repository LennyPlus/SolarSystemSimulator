/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.IOException;
import java.net.URL;
<<<<<<< HEAD
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
=======
import java.util.HashMap;
import java.util.List;
import java.util.Map;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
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
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
<<<<<<< HEAD
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;
=======
import javafx.scene.input.MouseButton;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
import javafx.scene.layout.Pane;
import javafx.stage.FileChooser;

/**
 * FXML Controller class
 *
 * @author anasi
 */
public class SimulationController implements Initializable {

    @FXML
    private Label simulationTimeLabel;

    private double elapsedDays;

    @FXML
    private Canvas simulationCanvas;
    
    @FXML
    private Pane simulationPane;

    @FXML
<<<<<<< HEAD
    private Pane canvasPane;

    @FXML
    private ComboBox<String> bodyPicker;

    @FXML
    private VBox informationPanel;

    @FXML
    private Label bodyName, bodyMass, bodyRadius, bodySpeed, bodyVelocity, sunDistance, bodyDescription;

    @FXML
    private LineChart<Number, Number> energyChart;

    private static final int ENERGY_SAMPLE_DAYS = 15;
    private static final int MEASUREMENT_SAMPLE_DAYS = 5;
    private static final int MAX_ENERGY_POINTS = 240;
    private static final double SOLAR_MASS_KG = 1.9884e30;
    private static final double SECONDS_PER_DAY = 86400;

    private final Set<KeyCode> keys = EnumSet.noneOf(KeyCode.class);
    private final XYChart.Series<Number, Number> energySeries = new XYChart.Series<>();
=======
    private ChoiceBox<String> planetSelector;

    @FXML
    private Label planetFacts;

    @FXML
    private Label planetName;

>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    private AnimationTimer animationTimer;
    private Simulation simulation;
    private SimulationView simulationView;
    private Body selectedBody;
    private long durationDays;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
<<<<<<< HEAD
        simulationCanvas.widthProperty().bind(canvasPane.widthProperty());
        simulationCanvas.heightProperty().bind(canvasPane.heightProperty());

        simulation = new Simulation(1, SolarSystemData.newBodies());
        simulationView = new SimulationView(simulationCanvas, simulation);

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
            if (index >= 0) {
                selectBody(simulation.getBodies().get(index));
                simulationPane.requestFocus();
=======
        keys.put(KeyCode.W, false);
        keys.put(KeyCode.S, false);
        keys.put(KeyCode.D, false);
        keys.put(KeyCode.A, false);
        
        // Make the canvas the same size as its parent
        simulationCanvas.widthProperty().bind(simulationPane.widthProperty());
        simulationCanvas.heightProperty().bind(simulationPane.heightProperty());
        
        // Initialize mouse dragging
        initializeMouseControls();
        
        
        SimulationSave saved = App.getSavedSimulation();
        List<Body> bodies;
        if (saved == null) {
            bodies = SolarSystemData.newSimulationBodies();
        } else {
            bodies = saved.getBodies();
            elapsedDays = saved.getElapsedDays();
            SetupController.setSettings(saved.getTimestep(), saved.getLength());
        }
        simulation = new Simulation(SetupController.getTimestep(), bodies);
        simulationView = new SimulationView(simulationCanvas, simulation);
        if (saved != null) {
            simulationView.setCameraX(saved.getCameraX());
            simulationView.setCameraY(saved.getCameraY());
            simulationView.setZoomX(saved.getZoomX());
            simulationView.setZoomY(saved.getZoomY());
        }
        updateTimeLabel();

        List<Body> planets = bodies.stream().filter(body -> body.getDescription() != null).toList();
        planetSelector.getItems().setAll(planets.stream().map(Body::getName).toList());
        planetSelector.getSelectionModel().selectedIndexProperty().addListener((obs, previous, selected) -> {
            int index = selected.intValue();
            simulationView.setSelectedBody(index < 0 ? null : planets.get(index));
            planetName.setText(index < 0 ? "Planet facts" : planets.get(index).getName());
            planetFacts.setText(index < 0 ? "" : planets.get(index).getDescription());
        });
        if (saved == null) {
            planetSelector.getSelectionModel().selectFirst();
        } else {
            planetSelector.getSelectionModel().select(saved.getSelectedPlanet());
        }
        simulationCanvas.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.isStillSincePress()) {
                simulationPane.requestFocus();
                Body planet = simulationView.findPlanetAt(event.getX(), event.getY());
                if (planet != null) {
                    planetSelector.getSelectionModel().select(planets.indexOf(planet));
                }
            }
        });
        
        
        // Updates and renders the simulation each frame
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                if (keys.get(KeyCode.W)) {
                    simulationView.moveCameraBy(0, 10);
                }
                if (keys.get(KeyCode.S)) {
                    simulationView.moveCameraBy(0, -10);
                }
                if (keys.get(KeyCode.D)) {
                    simulationView.moveCameraBy(-10, 0);
                }
                if (keys.get(KeyCode.A)) {
                    simulationView.moveCameraBy(10, 0);
                }
                
                
                int length = SetupController.getSimulationLength();
                if (elapsedDays < length) {
                    double step = SetupController.getTimestep();
                    if (elapsedDays + step >= length) {
                        step = length - elapsedDays;
                    }
                    simulation.setTimestep(step);
                    simulation.update();
                    elapsedDays += step;
                    updateTimeLabel();
                }
                simulationView.render();
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
            }
        });
        simulationCanvas.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY) {
                Body body = simulationView.findBody(event.getX(), event.getY());
                if (body != null) {
                    bodyPicker.getSelectionModel().select(simulation.getBodies().indexOf(body));
                }
            }
            simulationPane.requestFocus();
        });

        simulationPane.setFocusTraversable(true);
        simulationPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            KeyCode code = event.getCode();
            keys.add(code);
            if (code == KeyCode.ESCAPE && !bodyPicker.isShowing()) {
                event.consume();
                pauseSimulation();
            } else if ((code == KeyCode.UP || code == KeyCode.DOWN)
                    && !bodyPicker.isFocused()) {
                double factor = code == KeyCode.UP ? 1.2 : 0.8;
                simulationView.setZoomX(simulationView.getZoomX() * factor);
                simulationView.setZoomY(simulationView.getZoomY() * factor);
                event.consume();
            }
<<<<<<< HEAD
=======

            keys.put(event.getCode(), true);
            
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
        });
        simulationPane.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.remove(event.getCode()));

<<<<<<< HEAD
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                advanceSimulation();
            }
        };
        animationTimer.start();
    }

    private void advanceSimulation() {
        if (selectedBody == null) {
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

        if (durationDays == 0 || simulation.getElapsedDays() < durationDays) {
            simulation.update();
            double day = simulation.getElapsedDays();
            boolean finished = day == durationDays;
            if (selectedBody != null && (finished || day % MEASUREMENT_SAMPLE_DAYS == 0)) {
                updateMeasurements();
            }
            if (finished || day % ENERGY_SAMPLE_DAYS == 0) {
                sampleEnergy();
            }
        }
        simulationView.render();
    }

    void setDurationDays(long durationDays) {
        this.durationDays = durationDays;
    }

    private void selectBody(Body body) {
        selectedBody = body;
        simulationView.focusOn(body);
        bodyName.setText(body.getName());
        bodyMass.setText(String.format(Locale.ROOT, "Mass: %.3e kg", body.getMass() * SOLAR_MASS_KG));
        bodyRadius.setText(String.format(Locale.ROOT, "Radius: %,.1f km", body.getRadius() / SolarSystemData.kmToAU(1)));
        bodyDescription.setText(body.getDescription());
        updateMeasurements();
        informationPanel.setVisible(true);
        simulationView.render();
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

    private void resetSimulation() {
        simulation = new Simulation(1, SolarSystemData.newBodies());
        simulationView.reset(simulation);
        startRunDisplays();
    }

    private void startRunDisplays() {
        bodyPicker.getItems().clear();
        for (Body body : simulation.getBodies()) {
            bodyPicker.getItems().add(body.getName());
        }
        returnToOverview();
        energySeries.getData().clear();
        sampleEnergy();
    }

=======
        simulationPane.setOnKeyReleased(event -> {
            keys.put(event.getCode(), false);
        });
        
        // Handle zooming with the mouse
        simulationPane.setOnScroll(event -> {
            double oldZoom = simulationView.getZoomX();
            double zoomFactor = event.getDeltaY() > 0 ? 1.2 : 0.8;
            double newZoom = oldZoom * zoomFactor;

            double mouseX = event.getX();
            double mouseY = event.getY();

            double translateX = simulationView.getCameraX();
            double translateY = simulationView.getCameraY();

            double newTranslateX = mouseX - (mouseX - translateX) * zoomFactor;
            double newTranslateY= mouseY - (mouseY - translateY) * zoomFactor;

            simulationView.setZoomX(newZoom);
            simulationView.setZoomY(newZoom);

            simulationView.setCameraX(newTranslateX);
            simulationView.setCameraY(newTranslateY);
            
        });
        
        animationTimer.start();
    }    
    
    // Used to calculate the amount we should move the canvas by when the user drags their mouse
    private double previousMouseX;
    private double previousMouseY;

    // Initialize the mouse dragging
    private void initializeMouseControls() {
        simulationPane.setOnMousePressed(event -> {
            previousMouseX = event.getX();
            previousMouseY = event.getY();
        });

        simulationPane.setOnMouseDragged(event -> {
            double deltaX = event.getX() - previousMouseX;
            double deltaY = event.getY() - previousMouseY;

            simulationView.moveCameraBy(deltaX, deltaY);

            previousMouseX = event.getX();
            previousMouseY = event.getY();
        });
    }
    
    private void updateTimeLabel() {
        int length = SetupController.getSimulationLength();
        if (elapsedDays >= length) {
            simulationTimeLabel.setText("Simulation complete: " + length + " days");
        } else {
            simulationTimeLabel.setText("Day " + (int) elapsedDays + " / " + length);
        }
    }

>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    private void pauseSimulation() {
        animationTimer.stop();
        keys.clear();

        ButtonType resumeButton = new ButtonType("Resume", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType resetButton = new ButtonType("Reset Simulation");
        ButtonType menuButton = new ButtonType("Back to Main Menu");

        Alert pauseMenu = new Alert(Alert.AlertType.CONFIRMATION);
        pauseMenu.initOwner(simulationPane.getScene().getWindow());
        pauseMenu.setTitle("Pause Menu");
        pauseMenu.setHeaderText("Simulation paused");
        pauseMenu.setContentText("Resume, start over, or return to the main menu.");
        pauseMenu.getButtonTypes().setAll(resumeButton, resetButton, menuButton);

        Optional<ButtonType> result = pauseMenu.showAndWait();
        if (result.isPresent() && result.get() == menuButton) {
            try {
                App.setRoot("primary");
                return;
            } catch (IOException exception) {
                Alert error = new Alert(Alert.AlertType.ERROR);
                error.setTitle("Navigation Error");
                error.setHeaderText(null);
                error.setContentText("The main menu could not be opened.");
                error.showAndWait();
            }
        }

        if (result.isPresent() && result.get() == resetButton) {
            resetSimulation();
        }

        // Resume also handles Escape or closing the pause menu.
        animationTimer.start();
        simulationPane.requestFocus();
    }
    
    @FXML
    private void showFullSystem() {
        simulationView.showFullSystem();
        simulationPane.requestFocus();
    }

    //ActionEvents for the menu items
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
        System.out.println("MenuItemPauseSimulation");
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
                SimulationSave saved = new SimulationSave(SetupController.getTimestep(),
                        SetupController.getSimulationLength(), elapsedDays,
                        simulationView.getCameraX(), simulationView.getCameraY(),
                        simulationView.getZoomX(), simulationView.getZoomY(),
                        planetSelector.getSelectionModel().getSelectedIndex(), simulation.getBodies());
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

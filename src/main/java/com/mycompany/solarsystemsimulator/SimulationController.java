/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import java.net.URL;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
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
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.VBox;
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
    private AnimationTimer animationTimer;
    private Simulation simulation;
    private SimulationView simulationView;
    private Body selectedBody;
    private long durationDays;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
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
        });
        simulationPane.addEventFilter(KeyEvent.KEY_RELEASED, event -> keys.remove(event.getCode()));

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
    
}

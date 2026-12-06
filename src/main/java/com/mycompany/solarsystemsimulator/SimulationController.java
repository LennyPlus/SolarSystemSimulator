/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Point3D;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.input.KeyCode;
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

    private static final double SOLAR_MASS_KG = 1.9884e30;
    private static final double SECONDS_PER_DAY = 86400;

    private AnimationTimer animationTimer;
    
    Simulation simulation;
    SimulationView simulationView;
    
    private final Map<KeyCode, Boolean> keys = new HashMap<>();
    
    /**
     * Initializes the controller class.
     */
    private Body selectedBody;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        keys.put(KeyCode.W, false);
        keys.put(KeyCode.S, false);
        keys.put(KeyCode.D, false);
        keys.put(KeyCode.A, false);
        
        simulationPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.setOnKeyPressed(event -> {
                    keys.put(event.getCode(), true);
                });
                
                newScene.setOnKeyReleased(event -> {
                    keys.put(event.getCode(), false);
                });
            }
        });
        
        
        // Make the canvas the same size as its parent
        simulationCanvas.widthProperty().bind(canvasPane.widthProperty());
        simulationCanvas.heightProperty().bind(canvasPane.heightProperty());
        
        simulation = new Simulation(1, SolarSystemData.newBodies());
        simulationView = new SimulationView(simulationCanvas, simulation);
        
        
        for (Body body : simulation.getBodies()) {
            bodyPicker.getItems().add(body.getName());
        }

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

        // Updates and renders the simulation each frame
        animationTimer = new AnimationTimer() {
            @Override
            public void handle(long l) {
                if (keys.get(KeyCode.W)) {
                    simulationView.moveCameraBy(0, 10);
                } else if (keys.get(KeyCode.S)) {
                    simulationView.moveCameraBy(0, -10);
                } else if (keys.get(KeyCode.D)) {
                    simulationView.moveCameraBy(-10, 0);
                } else if (keys.get(KeyCode.A)) {
                    simulationView.moveCameraBy(10, 0);
                }
                
//                
                
                
                simulation.update();
                simulationView.render();
            }
        };
        
        // Escape opens the pause menu from anywhere on this screen.
        simulationPane.setFocusTraversable(true);
        simulationPane.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                event.consume();
                pauseSimulation();
            }
            
            if (event.getCode() == KeyCode.UP) {
                simulationView.setZoomX(simulationView.getZoomX() * 1.2);
                simulationView.setZoomY(simulationView.getZoomY() * 1.2);
            } else if (event.getCode() == KeyCode.DOWN) {
                simulationView.setZoomX(simulationView.getZoomX() * 0.8);
                simulationView.setZoomY(simulationView.getZoomY() * 0.8);
            }
            
        });

        animationTimer.start();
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

    private void pauseSimulation() {
        animationTimer.stop();

        ButtonType resumeButton = new ButtonType("Resume", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType menuButton = new ButtonType("Back to Main Menu");

        Alert pauseMenu = new Alert(Alert.AlertType.CONFIRMATION);
        pauseMenu.initOwner(simulationPane.getScene().getWindow());
        pauseMenu.setTitle("Pause Menu");
        pauseMenu.setHeaderText("Simulation paused");
        pauseMenu.setContentText("Resume the simulation or return to the main menu.");
        pauseMenu.getButtonTypes().setAll(resumeButton, menuButton);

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

        // Resume also handles Escape or closing the pause menu.
        animationTimer.start();
        simulationPane.requestFocus();
    }
    
}

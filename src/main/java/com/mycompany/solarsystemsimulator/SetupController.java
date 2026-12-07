package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import javafx.fxml.FXML;
<<<<<<< HEAD
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
=======
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70

public class SetupController {

    @FXML
<<<<<<< HEAD
    private TextField lengthField;

    @FXML
    private void startSimulation() throws IOException {
        String length = lengthField.getText().trim();
        long durationDays = 0;
        if (!length.isEmpty()) {
            try {
                durationDays = Long.parseLong(length);
                if (durationDays <= 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException exception) {
                Alert error = new Alert(Alert.AlertType.ERROR,
                        "Enter a positive whole number of days, or leave the length blank to run continuously.");
                error.initOwner(lengthField.getScene().getWindow());
                error.showAndWait();
                lengthField.requestFocus();
                return;
            }
        }
        App.startSimulation(durationDays);
=======
    private Slider timestepSlider;
    @FXML
    private Slider lengthSlider;
    @FXML
    private Label timestepValueLabel;
    @FXML
    private Label lengthValueLabel;

    private static double timestep = 1.0;
    private static int simulationLength = 365;

    @FXML
    public void initialize() {
        timestepSlider.setValue(timestep);
        lengthSlider.setValue(simulationLength);
        updateLabels();

        timestepSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
        lengthSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
    }

    private void updateLabels() {
        double days = (int) (timestepSlider.getValue() * 10 + 0.5) / 10.0;
        int length = (int) (lengthSlider.getValue() + 0.5);
        timestepValueLabel.setText("Timestep: " + days + " days");
        lengthValueLabel.setText("Simulation length: " + length + " days");
    }

    static void setSettings(double savedTimestep, int savedLength) {
        timestep = savedTimestep;
        simulationLength = savedLength;
    }

    static double getTimestep() {
        return timestep;
    }

    static int getSimulationLength() {
        return simulationLength;
    }

    @FXML
    private void startSimulation() throws IOException {
        timestep = (int) (timestepSlider.getValue() * 10 + 0.5) / 10.0;
        simulationLength = (int) (lengthSlider.getValue() + 0.5);
        App.setRoot("simulation");
>>>>>>> dcce4875909d49d33d3f2ca75ba2f7c269ac8f70
    }

    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }
}

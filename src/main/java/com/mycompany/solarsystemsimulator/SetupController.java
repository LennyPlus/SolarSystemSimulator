package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Slider;

public class SetupController {

    @FXML
    private Slider timestepSlider;
    @FXML
    private Slider lengthSlider;
    @FXML
    private Label timestepValueLabel;
    @FXML
    private Label lengthValueLabel;
    @FXML
    private CheckBox customTimestep;
    @FXML
    private TextField timestepField;

    private static double timestep = 1.0;
    private static long simulationLength = 365;
    @FXML
    private CheckBox customLength;
    @FXML
    private TextField lengthField;

    @FXML
    public void initialize() {
        timestepSlider.setValue(timestep);
        timestepField.setText(Double.toString(timestep));
        customTimestep.setSelected(timestep != sliderTimestep());
        timestepSlider.disableProperty().bind(customTimestep.selectedProperty());
        timestepField.disableProperty().bind(customTimestep.selectedProperty().not());
        customTimestep.selectedProperty().addListener((observable, oldValue, newValue) -> updateLabels());
        boolean outsideSlider = simulationLength < lengthSlider.getMin() || simulationLength > lengthSlider.getMax();
        customLength.setSelected(outsideSlider);
        lengthSlider.setValue(outsideSlider ? 365 : simulationLength);
        lengthSlider.disableProperty().bind(customLength.selectedProperty());
        lengthField.disableProperty().bind(customLength.selectedProperty().not());
        if (outsideSlider && simulationLength > 0) {
            lengthField.setText(Long.toString(simulationLength));
        }
        updateLabels();

        timestepSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
        lengthSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
    }

    private void updateLabels() {
        int length = (int) (lengthSlider.getValue() + 0.5);
        timestepValueLabel.setText(customTimestep.isSelected() ? "Timestep: custom"
                : "Timestep: " + sliderTimestep() + " days");
        lengthValueLabel.setText("Simulation length: " + length + " days");
    }

    private double sliderTimestep() {
        return Math.round(timestepSlider.getValue() * 10) / 10.0;
    }

    static void setSettings(double savedTimestep, long savedLength) {
        timestep = savedTimestep;
        simulationLength = savedLength;
    }

    static double getTimestep() {
        return timestep;
    }

    static long getSimulationLength() {
        return simulationLength;
    }

    @FXML
    private void startSimulation() throws IOException {
        double step = sliderTimestep();
        if (customTimestep.isSelected()) {
            try {
                step = Double.parseDouble(timestepField.getText().trim());
            } catch (NumberFormatException exception) {
                step = Double.NaN;
            }
            if (!Double.isFinite(step) || step < timestepSlider.getMin() || step > timestepSlider.getMax()) {
                Alert error = new Alert(Alert.AlertType.ERROR, "Enter a timestep from 0.1 to 2.0 days.");
                error.initOwner(timestepField.getScene().getWindow());
                error.showAndWait();
                timestepField.requestFocus();
                return;
            }
        }
        long duration = Math.round(lengthSlider.getValue());
        if (customLength.isSelected()) {
            String length = lengthField.getText().trim();
            duration = 0;
            if (!length.isEmpty()) {
                try {
                    duration = Long.parseLong(length);
                    if (duration <= 0) {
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
        }
        setSettings(step, duration);
        App.setRoot("simulation");
    }

    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }
}

package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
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
    private TextField timestepField;
    @FXML
    private TextField lengthField;

    private static double timestep = 1.0;
    private static long simulationLength = 365;

    /**
     * Restores setup settings and makes each slider available only when its matching field is blank.
     */
    @FXML
    public void initialize() {
        timestepSlider.setValue(timestep);
        if (timestep != sliderTimestep()) {
            timestepField.setText(Double.toString(timestep));
        }
        boolean outsideSlider = simulationLength < lengthSlider.getMin() || simulationLength > lengthSlider.getMax();
        lengthSlider.setValue(outsideSlider ? 365 : simulationLength);
        if (outsideSlider) {
            lengthField.setText(simulationLength == 0 ? "continuous" : Long.toString(simulationLength));
        }

        timestepSlider.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !timestepField.getText().isBlank(), timestepField.textProperty()));
        lengthSlider.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !lengthField.getText().isBlank(), lengthField.textProperty()));
        timestepSlider.disableProperty().addListener((observable, oldValue, newValue) -> updateLabels());
        lengthSlider.disableProperty().addListener((observable, oldValue, newValue) -> updateLabels());
        updateLabels();

        timestepSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
        lengthSlider.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateLabels();
        });
    }

    /**
     * Displays the current slider values or indicates that typed input takes priority.
     */
    private void updateLabels() {
        int length = (int) (lengthSlider.getValue() + 0.5);
        timestepValueLabel.setText(timestepSlider.isDisable() ? "Timestep: custom"
                : "Timestep: " + sliderTimestep() + " days");
        lengthValueLabel.setText(lengthSlider.isDisable() ? "Simulation length: custom"
                : "Simulation length: " + length + " days");
    }

    /**
     * Reads the timestep slider using the precision shown in the interface.
     *
     * @return the slider value in days, rounded to one decimal place
     */
    private double sliderTimestep() {
        return Math.round(timestepSlider.getValue() * 10) / 10.0;
    }

    /**
     * Stores the run settings used when opening the simulation and when returning to setup.
     *
     * @param savedTimestep the number of days per simulation update
     * @param savedLength the total run length in days, or zero for a continuous run
     */
    static void setSettings(double savedTimestep, long savedLength) {
        timestep = savedTimestep;
        simulationLength = savedLength;
    }

    /**
     * Gets the timestep selected for the simulation.
     *
     * @return the number of days per update
     */
    static double getTimestep() {
        return timestep;
    }

    /**
     * Gets the selected duration of the simulation.
     *
     * @return the total number of days, or zero for a continuous run
     */
    static long getSimulationLength() {
        return simulationLength;
    }

    /**
     * Validates the typed settings, uses the sliders for blank fields, and opens the simulation.
     *
     * @throws IOException if the simulation layout cannot be loaded
     */
    @FXML
    private void startSimulation() throws IOException {
        double step = sliderTimestep();
        if (timestepSlider.isDisable()) {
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
        if (lengthSlider.isDisable()) {
            String length = lengthField.getText().trim();
            duration = 0;
            if (!length.equalsIgnoreCase("continuous")) {
                try {
                    duration = Long.parseLong(length);
                    if (duration <= 0) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException exception) {
                    Alert error = new Alert(Alert.AlertType.ERROR,
                            "Enter a positive whole number of days or type continuous to run without a time limit.");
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

    /**
     * Leaves setup and opens the main menu.
     *
     * @throws IOException if the main menu layout cannot be loaded
     */
    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }
}

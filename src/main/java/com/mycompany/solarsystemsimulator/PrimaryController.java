package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;

/**
 * Controls the main menu, handling navigation, simulation loading, and application exit.
 */
public class PrimaryController {

    @FXML
    private Button newSimulationButton;

    @FXML
    private Button loadSimulationButton;

    @FXML
    private Button creditsButton;

    @FXML
    private Button quitButton;

    /**
     * Opens a file chooser, loads the selected simulation, and shows an error if it cannot be
     * loaded.
     *
     * @param event the load button action
     */
    @FXML
    private void loadSimulationButtonPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Simulation");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        File file = chooser.showOpenDialog(App.getPrimaryStage());
        if (file != null) {
            try {
                App.openSavedSimulation(file);
            } catch (IOException exception) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Load Simulation");
                alert.setHeaderText("The simulation could not be loaded.");
                alert.setContentText(exception.getMessage());
                alert.showAndWait();
            }
        }
    }

    /**
     * Opens the help screen from the main menu.
     *
     * @param event the button action that opens Help
     * @throws IOException if the help layout cannot be loaded
     */
    @FXML
    private void creditsButtonPressed(ActionEvent event) throws IOException {
        App.setRoot("help");
    }

    /**
     * Returns to the main menu.
     *
     * @throws IOException if the main menu layout cannot be loaded
     */
    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }

    /**
     * Opens the setup screen for a new simulation.
     *
     * @throws IOException if the setup layout cannot be loaded
     */
    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("setup");
    }

    /**
     * Closes the simulation application's window.
     *
     * @param event the quit button action
     */
    @FXML
    private void quitButtonPressed(ActionEvent event) {
        App.closeWindow();
    }
}

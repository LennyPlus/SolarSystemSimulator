package com.mycompany.solarsystemsimulator;

import java.io.File;
import java.io.IOException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;

public class PrimaryController {

    @FXML
    private Button newSimulationButton;

    @FXML
    private Button loadSimulationButton;

    @FXML
    private Button creditsButton;

    @FXML
    private Button quitButton;

    @FXML
    private void loadSimulationButtonPressed(ActionEvent event) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Load Simulation");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Simulation files", "*.txt"));
        File file = chooser.showOpenDialog(App.getPrimaryStage());
        if (file != null) {
            try {
                SimulationSave saved = SimulationSave.load(file);
                App.openSavedSimulation(saved);
            } catch (IOException exception) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Load Simulation");
                alert.setHeaderText("The simulation could not be loaded.");
                alert.setContentText(exception.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void creditsButtonPressed(ActionEvent event) throws IOException {
        App.setRoot("help");
    }

    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("setup");
    }

    @FXML
    private void quitButtonPressed(ActionEvent event) {
        App.closeWindow();
    }
}

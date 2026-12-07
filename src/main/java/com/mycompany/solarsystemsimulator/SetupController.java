package com.mycompany.solarsystemsimulator;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;

public class SetupController {

    @FXML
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
    }

    @FXML
    private void backToMenu() throws IOException {
        App.setRoot("primary");
    }
}

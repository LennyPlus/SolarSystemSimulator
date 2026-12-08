package com.mycompany.solarsystemsimulator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * JavaFX App
 * https://github.com/LennyPlus/SolarSystemSimulator
 */
public class App extends Application {

    private static Scene scene;
    private static Stage primaryStage;
    private static SimulationSave savedSimulation;

    /**
     * Opens the main menu in the maximized primary window.
     *
     * @param stage the primary JavaFX stage
     * @throws IOException if the main menu layout cannot be loaded
     */
    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        scene = new Scene(loadFXML("primary"));
        stage.setTitle("Solar System Simulator");
        stage.setScene(scene);
//        stage.setFullScreen(true);
        stage.setMaximized(true);
        stage.show();
    }

    /**
     * Gets the application's main window.
     *
     * @return the stage used to display the application
     */
    static Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Opens the simulation screen with the supplied save and clears the temporary handoff after
     * loading.
     *
     * @param saved the simulation state to restore
     * @throws IOException if the simulation layout cannot be loaded
     */
    static void openSavedSimulation(SimulationSave saved) throws IOException {
        savedSimulation = saved;
        try {
            setRoot("simulation");
        } finally {
            savedSimulation = null;
        }
    }

    /**
     * Gets the save currently being handed to the simulation controller during loading.
     *
     * @return the saved state, or {@code null} for a new run
     */
    static SimulationSave getSavedSimulation() {
        return savedSimulation;
    }

    /**
     * Closes the application's primary stage.
     */
    static void closeWindow() {
        primaryStage.close();
    }

    /**
     * Loads a named FXML screen and displays it in the current scene.
     *
     * @param fxml the layout resource name without its extension
     * @throws IOException if the layout cannot be loaded
     */
    static void setRoot(String fxml) throws IOException {
        showRoot(loadFXML(fxml));
    }

    /**
     * Replaces the displayed screen and gives its root keyboard focus.
     *
     * @param root the root node of the new screen
     */
    private static void showRoot(Parent root) {
        scene.setRoot(root);
        // Keep commented for every loaded fxml file to stay maximized
        //primaryStage.sizeToScene();
        scene.getRoot().requestFocus();
    }

    /**
     * Loads an FXML resource and creates its scene graph and controller.
     *
     * @param fxml the resource name without its extension
     * @return the root node of the loaded layout
     * @throws IOException if the layout cannot be loaded
     */
    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        launch();
    }

}

package com.mycompany.solarsystemsimulator;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

/**
 * JavaFX App
 * https://github.com/LennyPlus/SolarSystemSimulator
 */
public class App extends Application {

    private static final String WINDOW_TITLE = "Solar System Simulator";
    private static Scene scene;
    private static Stage primaryStage;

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
        stage.setTitle(WINDOW_TITLE);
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
     * Opens a new run with fresh bodies and the settings entered in setup.
     *
     * @param timestep the number of simulated days per update
     * @param duration the total days to simulate, or zero for a continuous run
     * @throws IOException if the simulation layout cannot be loaded
     */
    static void openNewSimulation(double timestep, long duration) throws IOException {
        openSimulation(new Simulation(timestep, SolarSystemData.newSimulationBodies()), duration, null);
        primaryStage.setTitle(WINDOW_TITLE);
    }

    /**
     * Opens a run using the state and settings from the selected save.
     *
     * @param file the save file selected by the user
     * @throws IOException if the save or simulation layout cannot be loaded
     */
    static void openSavedSimulation(File file) throws IOException {
        SimulationSave saved = SimulationSave.load(file);
        openSimulation(saved.restoreRun(), saved.getLength(), saved);
        primaryStage.setTitle(WINDOW_TITLE + " — " + file.getName());
    }

    /**
     * Creates a simulation screen with its own run and optional saved camera settings.
     *
     * @param simulation the run assigned to the new screen
     * @param duration the maximum run length in days, or zero for a continuous run
     * @param saved the camera and selection to restore, or {@code null} for a new run
     * @throws IOException if the simulation layout cannot be loaded
     */
    private static void openSimulation(Simulation simulation, long duration, SimulationSave saved) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("simulation.fxml"));
        loader.setControllerFactory(type -> new SimulationController(simulation, duration, saved));
        showRoot(loader.load());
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
        primaryStage.setTitle(WINDOW_TITLE);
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

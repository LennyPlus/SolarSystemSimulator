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

    static Stage getPrimaryStage() {
        return primaryStage;
    }

    static void openSavedSimulation(SimulationSave saved) throws IOException {
        savedSimulation = saved;
        try {
            setRoot("simulation");
        } finally {
            savedSimulation = null;
        }
    }

    static SimulationSave getSavedSimulation() {
        return savedSimulation;
    }

    static void closeWindow() {
        primaryStage.close();
    }

    static void setRoot(String fxml) throws IOException {
        showRoot(loadFXML(fxml));
    }

    private static void showRoot(Parent root) {
        scene.setRoot(root);
        // Keep commented for every loaded fxml file to stay maximized
        //primaryStage.sizeToScene();
        scene.getRoot().requestFocus();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }

}

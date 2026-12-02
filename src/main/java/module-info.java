module com.mycompany.solarsystemsimulator {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.base;
    requires java.net.http;

    opens com.mycompany.solarsystemsimulator to javafx.fxml;
    exports com.mycompany.solarsystemsimulator;
}

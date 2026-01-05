module com.example.ocp {

    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports com.example.ocp.application;
    exports com.example.ocp.controlleur;
    exports com.example.ocp.models;
    exports com.example.ocp.implementation;
    exports com.example.ocp.connection;

    opens com.example.ocp.controlleur to javafx.fxml;
}

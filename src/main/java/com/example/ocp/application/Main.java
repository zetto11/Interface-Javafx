package com.example.ocp.application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.util.Objects;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Main.class.getResource("/com/example/ocp/interface.fxml")
            );

            Parent root = loader.load();
            Scene scene = new Scene(root);
            Image ocp = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/example/ocp/ocp.png")));            stage.getIcons().add(ocp);
            stage.setTitle("Gestion des Salaires - OCP");
            stage.setResizable(false);
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

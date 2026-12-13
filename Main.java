package com.univalle.memoria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlLocation = Main.class.getResource("/com/univalle/memoria/vista_juego.fxml");
        if (fxmlLocation == null) {
            throw new IllegalStateException("No se encontró vista_juego.fxml en resources.");
        }

        FXMLLoader loader = new FXMLLoader(fxmlLocation);
        Scene scene = new Scene(loader.load(), 780, 620);

        stage.setTitle("Bloques de memoria - Miniproyecto 3");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
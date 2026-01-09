package com.example.tunisair;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.kordamp.bootstrapfx.BootstrapFX;

public class MainApp extends javafx.application.Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader;


            if (!com.example.tunisair.Util.SessionManager.isLoggedIn()) {
                loader = new FXMLLoader(getClass().getResource("fxml/LoginView.fxml"));
                primaryStage.setTitle("Connexion");
            } else {
                loader = new FXMLLoader(getClass().getResource("fxml/DashboardView.fxml"));
                primaryStage.setTitle("Tableau de bord");
            }

            Parent root = loader.load();
            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(BootstrapFX.bootstrapFXStylesheet());

            primaryStage.setScene(scene);
            //primaryStage.setFullScreen(true);
            primaryStage.show();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }


    public static void main(String[] args) {
        launch(args);
    }



}
package com.example.tunisair.Controller;

import com.example.tunisair.Model.AgentProgrammation;
import com.example.tunisair.Service.AuthService;
import com.example.tunisair.Util.SessionManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ImageView logoImageView;

    @FXML
    private ImageView backgroundImageView;

    private final AuthService authService = new AuthService();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load the logo image
        Image logoImage = new Image(getClass()
                .getResource("/com/example/tunisair/images/logo-tunisair-white.png")
                .toExternalForm());
        logoImageView.setImage(logoImage);

        // Load the background image
        Image backgroundImage = new Image(getClass()
                .getResource("/com/example/tunisair/images/bg-login.png")
                .toExternalForm());
        backgroundImageView.setImage(backgroundImage);
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String email = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        AgentProgrammation agent = authService.login(email, password);

        if (agent != null) {

            SessionManager.setCurrentAgent(agent);


            try {
                FXMLLoader loader = new FXMLLoader(getClass()
                        .getResource("/com/example/tunisair/fxml/DashboardView.fxml"));
                Parent root = loader.load();

                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setTitle("Tunisair - Tableau de bord");
                stage.setScene(new Scene(root));
                stage.setFullScreen(true);
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Erreur", "Impossible de charger le tableau de bord.");
            }

        } else {

            showAlert("Connexion échouée", "Email ou mot de passe incorrect.");
        }
    }

    @FXML
    public void handleRegister(javafx.event.ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/SimpleRegistrationView.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("Tunisair - Inscription");
            stage.setScene(new Scene(root));
            stage.setFullScreen(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la vue d'inscription.");
        }
    }

    private void showAlert(String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

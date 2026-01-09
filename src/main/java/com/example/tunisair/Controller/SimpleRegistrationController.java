package com.example.tunisair.Controller;

import com.example.tunisair.DAO.PersonnelDAO;
import com.example.tunisair.DAO.PiloteDAO;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.io.IOException;

public class SimpleRegistrationController {
    @FXML private StackPane formPane;
    @FXML private Button registerPiloteBtn;
    @FXML private Button registerPersonnelBtn;

    private final PiloteDAO piloteDAO = new PiloteDAO();
    private final PersonnelDAO personnelDAO = new PersonnelDAO();

    @FXML
    public void showPiloteForm() {
        formPane.getChildren().clear();
        VBox form = new VBox(10);
        form.setStyle("-fx-padding: 20;");
        TextField nom = new TextField(); nom.setPromptText("Nom");
        TextField prenom = new TextField(); prenom.setPromptText("Prénom");
        TextField licence = new TextField(); licence.setPromptText("Numéro de licence");
        TextField heures = new TextField(); heures.setPromptText("Heures de vol");
        TextField dateObt = new TextField(); dateObt.setPromptText("Date obtention (YYYY-MM-DD)");
        Button submit = new Button("Valider l'inscription Pilote");
        Label result = new Label();
        submit.setOnAction(e -> {
            try {
                // Contrôles de saisie
                if (nom.getText().trim().isEmpty() || prenom.getText().trim().isEmpty() ||
                    licence.getText().trim().isEmpty() || heures.getText().trim().isEmpty() || dateObt.getText().trim().isEmpty()) {
                    result.setText("Veuillez remplir tous les champs.");
                    return;
                }
                int heuresVal;
                try {
                    heuresVal = Integer.parseInt(heures.getText());
                    if (heuresVal < 100) {
                        result.setText("Heures de vol doit être supérieur ou égal à 100.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    result.setText("Heures de vol doit être un nombre positif.");
                    return;
                }
                java.time.LocalDate date;
                try {
                    date = java.time.LocalDate.parse(dateObt.getText());
                    java.time.LocalDate now = java.time.LocalDate.now();
                    if (date.isAfter(now.minusYears(1))) {
                        result.setText("La date d'obtention doit dépasser un an.");
                        return;
                    }
                } catch (Exception ex) {
                    result.setText("Date obtention invalide (format attendu: YYYY-MM-DD).");
                    return;
                }
                Pilote p = new Pilote();
                p.setNom(nom.getText());
                p.setPrenom(prenom.getText());
                p.setNumeroLicence(licence.getText());
                p.setHeuresVol(heuresVal);
                p.setDateObtentionLicence(date);
                piloteDAO.create(p);
                result.setText("Pilote ajouté avec succès !");
            } catch (Exception ex) {
                result.setText("Erreur: " + ex.getMessage());
            }
        });
        Button returnBtn = new Button("Retour à la connexion");
        returnBtn.getStyleClass().add("return-login-btn");
        returnBtn.setOnAction(ev -> {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/LoginView.fxml"));
                javafx.scene.Parent root = loader.load();
                javafx.stage.Stage stage = (javafx.stage.Stage) formPane.getScene().getWindow();
                stage.setScene(new javafx.scene.Scene(root));
                stage.setFullScreen(true);
                stage.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        form.getChildren().addAll(new Label("Formulaire Pilote"), nom, prenom, licence, heures, dateObt, submit, result, returnBtn);
        formPane.getChildren().add(form);
    }

    @FXML
    public void showPersonnelForm() {
        formPane.getChildren().clear();
        VBox form = new VBox(10);
        form.setStyle("-fx-padding: 20;");
        TextField nom = new TextField(); nom.setPromptText("Nom");
        TextField prenom = new TextField(); prenom.setPromptText("Prénom");
        ComboBox<String> type = new ComboBox<>();
        type.setPromptText("Type");
        type.getItems().addAll("Steward", "Hôtesse");
        ComboBox<String> langue = new ComboBox<>();
        langue.setPromptText("Langue");
        langue.getItems().addAll(
            "Français", "Anglais", "Arabe", "Espagnol", "Allemand",
            "Italien", "Russe", "Chinois", "Turc", "Portugais"
        );
        Button submit = new Button("Valider l'inscription Personnel");
        Label result = new Label();
        submit.setOnAction(e -> {
            try {
                // Contrôles de saisie
                if (nom.getText().trim().isEmpty() || prenom.getText().trim().isEmpty() ||
                    type.getValue() == null || type.getValue().trim().isEmpty() || langue.getValue() == null || langue.getValue().trim().isEmpty()) {
                    result.setText("Veuillez remplir tous les champs.");
                    return;
                }
                Personnel p = new Personnel();
                p.setNom(nom.getText());
                p.setPrenom(prenom.getText());
                p.setType(type.getValue());
                p.setLangueParlee(langue.getValue());
                personnelDAO.create(p);
                result.setText("Personnel ajouté avec succès !");
            } catch (Exception ex) {
                result.setText("Erreur: " + ex.getMessage());
            }
        });
        Button returnBtn = new Button("Retour à la connexion");
        returnBtn.getStyleClass().add("return-login-btn");
        returnBtn.setOnAction(ev -> {
            try {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/LoginView.fxml"));
                javafx.scene.Parent root = loader.load();
                javafx.stage.Stage stage = (javafx.stage.Stage) formPane.getScene().getWindow();
                stage.setScene(new javafx.scene.Scene(root));
                stage.setFullScreen(true);
                stage.show();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
        form.getChildren().addAll(new Label("Formulaire Personnel"), nom, prenom, type, langue, submit, result, returnBtn);
        formPane.getChildren().add(form);
    }
}

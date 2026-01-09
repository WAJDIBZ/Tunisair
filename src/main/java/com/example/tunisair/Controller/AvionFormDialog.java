package com.example.tunisair.Controller;

import com.example.tunisair.Model.Avion;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.Node;

import java.util.Optional;

public class AvionFormDialog extends Dialog<Avion> {

    private final TextField immatriculationField  = new TextField();
    private final TextField modeleField           = new TextField();
    private final TextField capaciteField         = new TextField();
    private final ComboBox<String> statutCombo    = new ComboBox<>();

    public AvionFormDialog(Avion avionExistant) {
        setTitle(avionExistant == null ? "Nouvel Avion" : "Modifier Avion");
        setHeaderText(avionExistant == null
                ? "Veuillez entrer les informations du nouvel avion."
                : "Modifiez les informations de l'avion.");


        ButtonType okButtonType = new ButtonType("Valider", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // Contenu : GridPane
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        statutCombo.getItems().addAll("DISPONIBLE", "EN MAINTENANCE");
        statutCombo.setEditable(false);

        grid.add(new Label("Immatriculation :"), 0, 0);
        grid.add(immatriculationField,           1, 0);
        grid.add(new Label("Modèle :"),           0, 1);
        grid.add(modeleField,                     1, 1);
        grid.add(new Label("Capacité :"),         0, 2);
        grid.add(capaciteField,                   1, 2);
        grid.add(new Label("Statut :"),           0, 3);
        grid.add(statutCombo,                     1, 3);

        getDialogPane().setContent(grid);

        // Pré-remplissage si modification
        if (avionExistant != null) {
            immatriculationField.setText(avionExistant.getImmatriculation());
            modeleField.setText(avionExistant.getModele());
            capaciteField.setText(String.valueOf(avionExistant.getCapacite()));
            statutCombo.setValue(avionExistant.getStatut());
        }

        // Validation : désactiver OK si champs vides
        Node okButton = getDialogPane().lookupButton(okButtonType);
        okButton.setDisable(true);
        immatriculationField.textProperty().addListener((obs, old, val) -> validate(okButton));
        modeleField.textProperty().addListener((obs, old, val) -> validate(okButton));
        capaciteField.textProperty().addListener((obs, old, val) -> validate(okButton));
        statutCombo.valueProperty().addListener((obs, old, val)    -> validate(okButton));

        // Récupération du résultat
        setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                Avion a = avionExistant == null
                        ? new Avion()
                        : avionExistant;
                a.setImmatriculation(immatriculationField.getText().trim());
                a.setModele(modeleField.getText().trim());
                a.setCapacite(Integer.parseInt(capaciteField.getText().trim()));
                a.setStatut(statutCombo.getValue());
                return a;
            }
            return null;
        });
    }

    private void validate(Node okButton) {
        boolean disable = immatriculationField.getText().trim().isEmpty()
                || modeleField.getText().trim().isEmpty()
                || capaciteField.getText().trim().isEmpty()
                || statutCombo.getValue() == null;
        okButton.setDisable(disable);
    }


}

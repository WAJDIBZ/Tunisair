package com.example.tunisair.Controller;

import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.ResourceBundle;

import com.example.tunisair.DAO.AvionDAO;
import com.example.tunisair.Model.Avion;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;

public class AvionController implements Initializable {

    @FXML private TextField tfImmatriculation;
    @FXML private ComboBox<String> cbMarque;
    @FXML private ComboBox<String> cbModele;
    @FXML private ComboBox<Integer> cbCapacite;
    @FXML private ComboBox<String> cbStatut;
    @FXML private ImageView avionImageView;

    @FXML private TableView<Avion> avionTable;
    @FXML private TableColumn<Avion, String> colId;
    @FXML private TableColumn<Avion, String> colImmatric;
    @FXML private TableColumn<Avion, String> colMarque;
    @FXML private TableColumn<Avion, String> colModele;
    @FXML private TableColumn<Avion, Integer> colCapacite;
    @FXML private TableColumn<Avion, String> colStatut;

    private final AvionDAO dao = new AvionDAO();
    private final Map<String, ArrayList<String>> modelesParMarque = new HashMap<>();



    private final ObservableList<Avion> avionList = FXCollections.observableArrayList();


    private final Map<String, Avion> avionCache = new HashMap<>();    @Override
    public void initialize(URL location, ResourceBundle resources) {

        cbMarque.setOnAction(e -> {
            String selectedMarque = cbMarque.getValue();
            ArrayList<String> modeles = modelesParMarque.get(selectedMarque);
            if (modeles != null) {
                cbModele.setItems(FXCollections.observableArrayList(modeles));
                cbModele.getSelectionModel().clearSelection();
            } else {
                cbModele.setItems(FXCollections.observableArrayList());
            }
        });
        
        // Lorsqu'un modèle est sélectionné, mettre à jour automatiquement la capacité
        cbModele.setOnAction(e -> {
            String selectedModele = cbModele.getValue();
            if (selectedModele != null) {
                Avion tempAvion = new Avion();
                tempAvion.setModele(selectedModele);
                // La capacité est mise à jour automatiquement dans la méthode setModele
                cbCapacite.setValue(tempAvion.getCapacite());
            }
        });


        ArrayList<String> marqueList = new ArrayList<>();
        marqueList.add("Airbus");
        marqueList.add("Boeing");
        marqueList.add("Embraer");
        marqueList.add("ATR");
        cbMarque.setItems(FXCollections.observableArrayList(marqueList));


        ArrayList<String> airbusModels = new ArrayList<>();
        airbusModels.add("A320");
        airbusModels.add("A330");
        airbusModels.add("A350");
        modelesParMarque.put("Airbus", airbusModels);

        ArrayList<String> boeingModels = new ArrayList<>();
        boeingModels.add("737");
        boeingModels.add("747");
        boeingModels.add("777");
        modelesParMarque.put("Boeing", boeingModels);

        ArrayList<String> embraerModels = new ArrayList<>();
        embraerModels.add("E170");
        embraerModels.add("E190");
        modelesParMarque.put("Embraer", embraerModels);

        ArrayList<String> atrModels = new ArrayList<>();
        atrModels.add("ATR 42");
        atrModels.add("ATR 72");
        modelesParMarque.put("ATR", atrModels);


        cbModele.setItems(FXCollections.observableArrayList());


        ArrayList<Integer> capaciteList = new ArrayList<>();
        capaciteList.add(80);
        capaciteList.add(120);
        capaciteList.add(150);
        capaciteList.add(180);
        capaciteList.add(200);
        capaciteList.add(220);
        cbCapacite.setItems(FXCollections.observableArrayList(capaciteList));

        ArrayList<String> statutList = new ArrayList<>();
        statutList.add("DISPONIBLE");
        statutList.add("EN_MAINTENANCE");
        cbStatut.setItems(FXCollections.observableArrayList(statutList));


        colId.setCellValueFactory(c -> c.getValue().idProperty());
        colImmatric.setCellValueFactory(c -> c.getValue().immatriculationProperty());
        colMarque.setCellValueFactory(c -> c.getValue().marqueProperty());
        colModele.setCellValueFactory(c -> c.getValue().modeleProperty());
        colCapacite.setCellValueFactory(c -> c.getValue().capaciteProperty().asObject());
        colStatut.setCellValueFactory(c -> c.getValue().statutProperty());


        avionTable.setItems(avionList);


        avionTable.setOnMouseClicked(this::onRowSelected);


        // Always set the default image at startup
        try {
            Image defaultImage = new Image("https://images.pexels.com/photos/104826/aircraft-holiday-sun-tourism-104826.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2", true);
            avionImageView.setImage(defaultImage);
        } catch (Exception e) {
            avionImageView.setImage(null);
        }

        loadAvions();
    }


    private void loadAvions() {
        try {
            avionCache.clear();
            for (Avion a : dao.findAll()) {
                avionCache.put(a.getId(), a);
            }
            avionList.setAll(avionCache.values());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible de charger la liste des avions.");
        }
    }


    private void onRowSelected(MouseEvent event) {
        Avion sel = avionTable.getSelectionModel().getSelectedItem();
        if (sel != null) {
            tfImmatriculation.setText(sel.getImmatriculation());
            cbMarque.getSelectionModel().select(sel.getMarque());
            cbModele.getSelectionModel().select(sel.getModele());
            cbCapacite.getSelectionModel().select(sel.getCapacite());
            cbStatut.getSelectionModel().select(sel.getStatut());
            // Load and display the image for the selected avion from its link
            String imageLink = sel.getImage();
            try {
                Image img;
                if (imageLink != null && !imageLink.isEmpty()) {
                    if (imageLink.startsWith("http://") || imageLink.startsWith("https://")) {
                        img = new Image(imageLink, true);
                    } else {
                        img = new Image("file:" + imageLink, true);
                    }
                } else {
                    img = new Image("https://images.pexels.com/photos/104826/aircraft-holiday-sun-tourism-104826.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2", true);
                }
                avionImageView.setImage(img);
            } catch (Exception e) {
                avionImageView.setImage(new Image("https://images.pexels.com/photos/104826/aircraft-holiday-sun-tourism-104826.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2", true));
            }
        } else {
            avionImageView.setImage(new Image("https://images.pexels.com/photos/104826/aircraft-holiday-sun-tourism-104826.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2", true));
        }
    }

    @FXML private void handleNewAvion()  { saveOrUpdate(null); }
    @FXML private void handleEditAvion() {
        Avion sel = avionTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            showAlert("Sélection requise", "Veuillez sélectionner un avion à modifier.");
            return;
        }
        saveOrUpdate(sel.getId());
    }
    private void saveOrUpdate(String idToEdit) {
        String marque   = cbMarque.getValue();
        String modele   = cbModele.getValue();
        String statut   = cbStatut.getValue();

        if (marque == null || modele == null || statut == null) {
            showAlert("Champs manquants", "Veuillez remplir tous les champs nécessaires.");
            return;
        }

        try {
            Avion a;
            if (idToEdit == null) {
                // Nouvel avion - l'immatriculation sera générée automatiquement
                a = new Avion();
            } else {
                a = avionCache.get(idToEdit);
                // Pour un avion existant, on ne change pas l'immatriculation
            }

            a.setMarque(marque);
            a.setModele(modele); // Cela définira automatiquement la capacité
            a.setStatut(statut);

            if (idToEdit == null) {
                dao.create(a);
                avionCache.put(a.getId(), a);
            } else {
                dao.update(a);
            }            
            
            // Update the observable list to reflect changes
            avionList.setAll(avionCache.values());
            
            // Reset the form
            clearForm();
            
            // Refresh the table to ensure it displays the latest data
            avionTable.refresh();
            
            // Show success message without blocking or navigating away
            showAlert("Succès", idToEdit == null ? 
                    "Avion ajouté avec succès. Immatriculation: " + a.getImmatriculation() : 
                    "Avion modifié avec succès.");
            
        } catch (Exception e) {
            e.printStackTrace();
            String msg = (idToEdit == null) ?
                    "Impossible d'ajouter l'avion." :
                    "Impossible de modifier l'avion.";
            showAlert("Erreur", msg);
        }
    }


    private void clearForm() {
        tfImmatriculation.clear();
        cbMarque.getSelectionModel().clearSelection();
        cbModele.getSelectionModel().clearSelection();
        cbCapacite.getSelectionModel().clearSelection();
        cbStatut.getSelectionModel().clearSelection();
        avionTable.getSelectionModel().clearSelection();
        // Always reset the image to default after clearing
        try {
            avionImageView.setImage(new Image("https://images.pexels.com/photos/104826/aircraft-holiday-sun-tourism-104826.jpeg?auto=compress&cs=tinysrgb&w=1260&h=750&dpr=2", true));
        } catch (Exception e) {
            avionImageView.setImage(null);
        }
    }
    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        a.setHeaderText(null);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        
        // Set modality to NONE to ensure it doesn't block the application
        a.initModality(Modality.NONE);
        
        // Center the alert relative to the current window
        a.initOwner(tfImmatriculation.getScene().getWindow());
        
        // Show the alert without waiting for it to close (non-modal)
        a.show();
    }
}

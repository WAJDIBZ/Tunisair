package com.example.tunisair.Controller;

import com.example.tunisair.DAO.*;
import com.example.tunisair.DAO.EquipageDAO;
import com.example.tunisair.DAO.PersonnelDAO;
import com.example.tunisair.Model.Equipage;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;

import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class EquipageController implements Initializable {
    @FXML private TextField tfPiloteNom;
    @FXML private TextField tfPilotePrenom;
    @FXML private TextField tfPiloteLicence;
    @FXML private DatePicker dpPiloteDate;
    @FXML private TextField tfPiloteHeures;

    @FXML private TextField searchField;
    @FXML private ListView<Equipage> equipageList;
    @FXML private TableView<Personnel> membresTable;
    @FXML private TableColumn<Personnel, String> colId;
    @FXML private TableColumn<Personnel, String> colNom;
    @FXML private TableColumn<Personnel, String> colPrenom;
    @FXML private TableColumn<Personnel, String> colRole;
    @FXML private TableColumn<Personnel, String> colStatut;
    @FXML private Label statusLabel;
    @FXML private TableView<Pilote> piloteTable;
    @FXML private TableColumn<Pilote, String> colPiloteId;
    @FXML private TableColumn<Pilote, String> colPiloteNom;
    @FXML private TableColumn<Pilote, String> colPilotePrenom;
    @FXML private TableColumn<Pilote, String> colPiloteLicence;
    @FXML private TableColumn<Pilote, String> colPiloteDate;
    @FXML private TableColumn<Pilote, String> colPiloteHeures;

    private final PiloteDAO piloteDAO = new PiloteDAO();
    private final ObservableList<Pilote> piloteList = FXCollections.observableArrayList();


    @FXML private TextField searchEquipageField;
    @FXML private TextField searchPiloteField;

    private final EquipageDAO equipageDAO = new EquipageDAO();
    private final PersonnelDAO personnelDAO = new PersonnelDAO();

    private final ObservableList<Equipage> eqList = FXCollections.observableArrayList();
    private final ObservableList<Personnel> persList = FXCollections.observableArrayList();


    @Override

    public void initialize(URL location, ResourceBundle resources) {
        piloteTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                tfPiloteNom.setText(newVal.getNom());
                tfPilotePrenom.setText(newVal.getPrenom());
                tfPiloteLicence.setText(newVal.getNumeroLicence());
                tfPiloteHeures.setText(String.valueOf(newVal.getHeuresVol()));
                dpPiloteDate.setValue(newVal.getDateObtentionLicence());
            }
        });

        // Liste des équipages
        equipageList.setItems(eqList);

        // Table des membres de l’équipage
        colId.setCellValueFactory(data -> data.getValue().idProperty());
        colNom.setCellValueFactory(data -> data.getValue().nomProperty());
        colPrenom.setCellValueFactory(data -> data.getValue().prenomProperty());
        colRole.setCellValueFactory(data -> data.getValue().typeProperty());
        colStatut.setCellValueFactory(data -> {
            Personnel p = data.getValue();
            String statut = p.getType().equals("HOTESSE")
                    ? "Maîtrise langue : " + p.getLangueParlee()
                    : p.getFormationSecours() ? "Formé Secours" : "Non Formé";
            return new ReadOnlyStringWrapper(statut);
        });
        membresTable.setItems(persList);

        // Table des pilotes
        colPiloteId.setCellValueFactory(p -> p.getValue().idProperty());
        colPiloteNom.setCellValueFactory(p -> p.getValue().nomProperty());
        colPilotePrenom.setCellValueFactory(p -> p.getValue().prenomProperty());
        colPiloteLicence.setCellValueFactory(p -> p.getValue().numeroLicenceProperty());
        colPiloteDate.setCellValueFactory(p ->
                new ReadOnlyStringWrapper(p.getValue().getDateObtentionLicence().toString()));
        colPiloteHeures.setCellValueFactory(p ->
                new ReadOnlyStringWrapper(String.valueOf(p.getValue().getHeuresVol())));
        piloteTable.setItems(piloteList);

        // Chargement des données
        loadEquipages();
        chargerPilotes();

        // Sélection d’un équipage → affichage des membres
        equipageList.getSelectionModel().selectedItemProperty().addListener((obs, oldEq, newEq) -> {
            if (newEq != null) {
                loadMembres(newEq);
                statusLabel.setText("Équipage sélectionné : " + newEq.getId());
            } else {
                persList.clear();
                statusLabel.setText("Prêt");
            }
        });
    }



    private void loadEquipages() {
        try {
            List<Equipage> list = equipageDAO.findAll();
            eqList.setAll(list);
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors du chargement des équipages");
        }
    }



    private void loadMembres(Equipage eq) {
        try {
            List<Personnel> list = equipageDAO.findMembers(eq.getId());
            persList.setAll(list);
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors du chargement des membres");
        }
    }

    @FXML
    private void handleNewEquipage() {
        try {
            equipageDAO.create(new Equipage());
            loadEquipages();
            statusLabel.setText("Nouvel équipage créé");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors de la création d’un équipage");
        }
    }

    @FXML
    private void handleAddMember() {
        Equipage selectedEq = equipageList.getSelectionModel().getSelectedItem();
        if (selectedEq == null) {
            statusLabel.setText("Veuillez sélectionner un équipage d’abord");
            return;
        }
        // boîte de dialogue
        ChoiceDialog<Personnel> dialog = new ChoiceDialog<>();
        try {
            dialog.getItems().addAll(personnelDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
        }
        dialog.setTitle("Ajouter membre");
        dialog.setHeaderText("Sélectionner un personnel à ajouter");
        dialog.setContentText("Personnel :");
        dialog.showAndWait().ifPresent(p -> {
            try {
                equipageDAO.addMember(selectedEq.getId(), p.getId());
                loadMembres(selectedEq);
                statusLabel.setText("Membre ajouté : " + p);
            } catch (Exception e) {
                e.printStackTrace();
                statusLabel.setText("Erreur lors de l’ajout du membre");
            }
        });
    }

    @FXML
    private void handleRemoveMember() {
        Equipage selectedEq = equipageList.getSelectionModel().getSelectedItem();
        Personnel selectedP = membresTable.getSelectionModel().getSelectedItem();
        if (selectedEq == null || selectedP == null) {
            statusLabel.setText("Veuillez sélectionner un équipage et un membre");
            return;
        }
        try {
            equipageDAO.removeMember(selectedEq.getId(), selectedP.getId());
            loadMembres(selectedEq);
            statusLabel.setText("Membre retiré : " + selectedP);
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors de la suppression du membre");
        }
    }

    @FXML
    private void handleDeleteEquipage() {
        Equipage selectedEq = equipageList.getSelectionModel().getSelectedItem();
        if (selectedEq == null) {
            statusLabel.setText("Veuillez sélectionner un équipage à supprimer.");
            return;
        }

        // Confirmation
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer l'équipage " + selectedEq.getId());
        alert.setContentText("Êtes-vous sûr de vouloir supprimer cet équipage ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    equipageDAO.delete(selectedEq.getId());
                    loadEquipages();
                    membresTable.getItems().clear();
                    statusLabel.setText("Équipage supprimé : " + selectedEq.getId());
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Erreur lors de la suppression.");
                }
            }
        });
    }



    @FXML
    private void onSearch(KeyEvent event) {
        String filter = searchField.getText().trim().toLowerCase();
        if (filter.isEmpty()) {
            loadEquipages();
        } else {
            eqList.removeIf(eq -> !eq.getId().toLowerCase().contains(filter));
        }
    }
    @FXML
    private void handleAddPilote() {
        try {
            String nom = tfPiloteNom.getText().trim();
            String prenom = tfPilotePrenom.getText().trim();
            String licence = tfPiloteLicence.getText().trim();
            LocalDate date = dpPiloteDate.getValue();
            int heures = Integer.parseInt(tfPiloteHeures.getText().trim());

            if (nom.isEmpty() || prenom.isEmpty() || licence.isEmpty() || date == null) {
                statusLabel.setText("Veuillez remplir tous les champs.");
                return;
            }

            Pilote nouveau = new Pilote();
            nouveau.setNom(nom);
            nouveau.setPrenom(prenom);
            nouveau.setNumeroLicence(licence);
            nouveau.setDateObtentionLicence(date);
            nouveau.setHeuresVol(heures);

            piloteDAO.create(nouveau);
            chargerPilotes();
            clearPiloteForm();
            statusLabel.setText("Pilote ajouté avec succès.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors de l'ajout du pilote.");
        }
    }



    @FXML
    private void handleEditPilote() {
        Pilote selected = piloteTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Sélectionnez un pilote à modifier.");
            return;
        }

        try {
            String nom = tfPiloteNom.getText().trim();
            String prenom = tfPilotePrenom.getText().trim();
            String licence = tfPiloteLicence.getText().trim();
            LocalDate date = dpPiloteDate.getValue();
            int heures = Integer.parseInt(tfPiloteHeures.getText().trim());

            selected.setNom(nom);
            selected.setPrenom(prenom);
            selected.setNumeroLicence(licence);
            selected.setDateObtentionLicence(date);
            selected.setHeuresVol(heures);

            piloteDAO.update(selected);
            chargerPilotes();
            clearPiloteForm();
            statusLabel.setText("Pilote modifié avec succès.");
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors de la modification du pilote.");
        }
    }
    private void clearPiloteForm() {
        tfPiloteNom.clear();
        tfPilotePrenom.clear();
        tfPiloteLicence.clear();
        tfPiloteHeures.clear();
        dpPiloteDate.setValue(null);
    }



    @FXML
    private void handleDeletePilote() {
        Pilote selected = piloteTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Aucun pilote sélectionné.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText("Supprimer le pilote " + selected.getNom());
        confirm.setContentText("Êtes-vous sûr ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    piloteDAO.delete(selected.getId());
                    chargerPilotes();
                    statusLabel.setText("Pilote supprimé.");
                } catch (Exception e) {
                    e.printStackTrace();
                    statusLabel.setText("Erreur lors de la suppression.");
                }
            }
        });
    }
    private void chargerPilotes() {
        try {
            piloteList.setAll(piloteDAO.findAll());
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Erreur lors du chargement des pilotes.");
        }
    }



    @FXML
    private void handleSearchEquipage() {
        String filter = searchEquipageField.getText().trim().toLowerCase();
        if (filter.isEmpty()) {
            equipageList.getSelectionModel().clearSelection();
            statusLabel.setText("Recherche équipage réinitialisée.");
            return;
        }

        MultipleSelectionModel<Equipage> selModel = equipageList.getSelectionModel();
        selModel.clearSelection();

        List<Equipage> all = eqList;
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            Equipage eq = all.get(i);
            if (eq.getId().toLowerCase().contains(filter)) {
                selModel.select(i);
                found = true;
            }
        }
        if (found) {
            // Scroll
            equipageList.scrollTo(selModel.getSelectedIndices().get(0));
            statusLabel.setText("Équipage(s) trouvé(s) pour : \"" + filter + "\"");
        } else {
            statusLabel.setText("Aucun équipage pour : \"" + filter + "\"");
        }
    }


    @FXML
    private void handleSearchPilote() {
        String filter = searchPiloteField.getText().trim().toLowerCase();
        System.out.println("Recherche pilote : " + filter);
        if (filter.isEmpty()) {
            piloteTable.getSelectionModel().clearSelection();
            statusLabel.setText("Recherche pilote réinitialisée.");
            return;
        }

        MultipleSelectionModel<Pilote> selModel = piloteTable.getSelectionModel();
        selModel.clearSelection();

        ObservableList<Pilote> all = piloteList;
        boolean found = false;
        for (int i = 0; i < all.size(); i++) {
            Pilote p = all.get(i);
            // Tu peux adapter : ici on cherche dans ID, nom, ou licence
            if (p.getId().toLowerCase().contains(filter)
                    || p.getNom().toLowerCase().contains(filter)
                    || p.getNumeroLicence().toLowerCase().contains(filter)) {
                selModel.select(i);
                found = true;
            }
        }
        if (found) {
            piloteTable.scrollTo(selModel.getSelectedIndices().getFirst());
            statusLabel.setText("Pilote(s) trouvé(s) pour : \"" + filter + "\"");
        } else {
            statusLabel.setText("Aucun pilote pour : \"" + filter + "\"");
        }
    }




}

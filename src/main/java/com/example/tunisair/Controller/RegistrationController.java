package com.example.tunisair.Controller;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.example.tunisair.DAO.PersonnelDAO;
import com.example.tunisair.DAO.PiloteDAO;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;

public class RegistrationController {
    @FXML private TableView<Pilote> piloteTable;
    @FXML private TableColumn<Pilote, String> piloteIdCol, piloteNomCol, pilotePrenomCol, piloteLicenceCol, piloteDateObtCol, piloteHeuresCol, piloteImageCol;
    @FXML private TableColumn<Pilote, Void> piloteActionsCol;
    @FXML private Button addPiloteBtn;
    @FXML private TextField searchPiloteField;

    @FXML private TableView<Personnel> personnelTable;
    @FXML private TableColumn<Personnel, String> personnelIdCol, personnelNomCol, personnelPrenomCol, personnelTypeCol, personnelLangueCol, personnelSecoursCol, personnelImageCol;
    @FXML private TableColumn<Personnel, Void> personnelActionsCol;
    @FXML private Button addPersonnelBtn;
    @FXML private TextField searchPersonnelField;

    private PiloteDAO piloteDAO = new PiloteDAO();
    private PersonnelDAO personnelDAO = new PersonnelDAO();
    private final ObservableList<Pilote> piloteData = FXCollections.observableArrayList();
    private final ObservableList<Personnel> personnelData = FXCollections.observableArrayList();
    private static final String PLACEHOLDER_AVATAR = "/com/example/tunisair/images/user-avatar.webp";

    @FXML
    public void initialize() {
        setupPiloteTable();
        setupPersonnelTable();
        refreshPiloteTable();
        refreshPersonnelTable();
        addPiloteBtn.setOnAction(e -> openPiloteDialog(null, false));
        addPersonnelBtn.setOnAction(e -> openPersonnelDialog(null, false));
        searchPiloteField.textProperty().addListener((obs, oldVal, newVal) -> filterPiloteTable(newVal));
        searchPersonnelField.textProperty().addListener((obs, oldVal, newVal) -> filterPersonnelTable(newVal));
    }

    private void setupPiloteTable() {
        piloteIdCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        piloteNomCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        pilotePrenomCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrenom()));
        piloteLicenceCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNumeroLicence()));
        piloteDateObtCol.setCellValueFactory(data -> new SimpleStringProperty(
            data.getValue().getDateObtentionLicence() != null ?
                data.getValue().getDateObtentionLicence().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) : ""
        ));
        piloteHeuresCol.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getHeuresVol())));
        piloteImageCol.setCellFactory(col -> new TableCell<Pilote, String>() {
            private final ImageView img = new ImageView();
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Pilote p = (Pilote) getTableRow().getItem();
                    String url = p.getImage() != null && !p.getImage().isEmpty() ? p.getImage() : PLACEHOLDER_AVATAR;
                    try {
                        img.setImage(new Image(url.startsWith("http") ? url : getClass().getResource(url).toExternalForm(), 32, 32, true, true));
                    } catch (Exception e) {
                        img.setImage(new Image(getClass().getResource(PLACEHOLDER_AVATAR).toExternalForm(), 32, 32, true, true));
                    }
                    img.getStyleClass().add("avatar-thumbnail");
                    setGraphic(img);
                }
            }
        });
        piloteActionsCol.setCellFactory(col -> new TableCell<Pilote, Void>() {
            private final Button editBtn = makeIconButton("✏", "Éditer", () -> onEditPilote(getTableRow().getItem()));
            private final Button copyBtn = makeIconButton("⎘", "Copier", () -> onCopyPilote(getTableRow().getItem()));
            private final Button archiveBtn = makeIconButton("🗄", "Archiver", () -> onArchivePilote(getTableRow().getItem()));
            private final Button viewBtn = makeIconButton("👁", "Voir", () -> onViewPilote(getTableRow().getItem()));
            private final HBox box = new HBox(4, editBtn, copyBtn, archiveBtn, viewBtn);
            { box.setStyle("-fx-alignment: center;"); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        piloteTable.setItems(piloteData);
    }

    private void setupPersonnelTable() {
        personnelIdCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        personnelNomCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        personnelPrenomCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPrenom()));
        personnelTypeCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType()));
        personnelLangueCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getLangueParlee()));
        personnelSecoursCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFormationSecours() ? "Oui" : "Non"));
        personnelImageCol.setCellFactory(col -> new TableCell<Personnel, String>() {
            private final ImageView img = new ImageView();
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Personnel p = (Personnel) getTableRow().getItem();
                    String url = p.getImage() != null && !p.getImage().isEmpty() ? p.getImage() : PLACEHOLDER_AVATAR;
                    try {
                        img.setImage(new Image(url.startsWith("http") ? url : getClass().getResource(url).toExternalForm(), 32, 32, true, true));
                    } catch (Exception e) {
                        img.setImage(new Image(getClass().getResource(PLACEHOLDER_AVATAR).toExternalForm(), 32, 32, true, true));
                    }
                    img.getStyleClass().add("avatar-thumbnail");
                    setGraphic(img);
                }
            }
        });
        personnelActionsCol.setCellFactory(col -> new TableCell<Personnel, Void>() {
            private final Button editBtn = makeIconButton("✏", "Éditer", () -> onEditPersonnel(getTableRow().getItem()));
            private final Button copyBtn = makeIconButton("⎘", "Copier", () -> onCopyPersonnel(getTableRow().getItem()));
            private final Button archiveBtn = makeIconButton("🗄", "Archiver", () -> onArchivePersonnel(getTableRow().getItem()));
            private final Button viewBtn = makeIconButton("👁", "Voir", () -> onViewPersonnel(getTableRow().getItem()));
            private final HBox box = new HBox(4, editBtn, copyBtn, archiveBtn, viewBtn);
            { box.setStyle("-fx-alignment: center;"); }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });
        personnelTable.setItems(personnelData);
    }

    private Button makeIconButton(String icon, String tooltip, Runnable action) {
        Button btn = new Button(icon);
        btn.getStyleClass().add("table-action-button");
        btn.setTooltip(new Tooltip(tooltip));
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private void filterPiloteTable(String filter) {
        if (filter == null || filter.isEmpty()) {
            piloteTable.setItems(piloteData);
        } else {
            String f = filter.toLowerCase();
            piloteTable.setItems(piloteData.filtered(p ->
                (p.getNom() != null && p.getNom().toLowerCase().contains(f)) ||
                (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(f)) ||
                (p.getId() != null && p.getId().toLowerCase().contains(f))
            ));
        }
    }

    private void filterPersonnelTable(String filter) {
        if (filter == null || filter.isEmpty()) {
            personnelTable.setItems(personnelData);
        } else {
            String f = filter.toLowerCase();
            personnelTable.setItems(personnelData.filtered(p ->
                (p.getNom() != null && p.getNom().toLowerCase().contains(f)) ||
                (p.getPrenom() != null && p.getPrenom().toLowerCase().contains(f)) ||
                (p.getId() != null && p.getId().toLowerCase().contains(f))
            ));
        }
    }

    public void refreshPiloteTable() {
        try {
            List<Pilote> list = piloteDAO.findAll();
            piloteData.setAll(list.stream().filter(p -> p.isActive()).toList());
            filterPiloteTable(searchPiloteField.getText());
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }

    public void refreshPersonnelTable() {
        try {
            List<Personnel> list = personnelDAO.findAll();
            personnelData.setAll(list.stream().filter(p -> p.isActive()).toList());
            filterPersonnelTable(searchPersonnelField.getText());
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }
    }

    // --- Table action handlers ---
    public void onEditPilote(Pilote pilote) { openPiloteDialog(pilote, false); }
    public void onCopyPilote(Pilote pilote) { openPiloteDialog(pilote, true); }
    public void onArchivePilote(Pilote pilote) {
        if (pilote != null) {
            pilote.setActive(false);
            try {
                piloteDAO.update(pilote);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            refreshPiloteTable();
        }
    }
    public void onViewPilote(Pilote pilote) { openPiloteDialog(pilote, false, true); }

    public void onEditPersonnel(Personnel personnel) { openPersonnelDialog(personnel, false); }
    public void onCopyPersonnel(Personnel personnel) { openPersonnelDialog(personnel, true); }
    public void onArchivePersonnel(Personnel personnel) {
        if (personnel != null) {
            personnel.setActive(false);
            try {
                personnelDAO.update(personnel);
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            refreshPersonnelTable();
        }
    }
    public void onViewPersonnel(Personnel personnel) { openPersonnelDialog(personnel, false, true); }

    // --- Dialog launching ---
    private void openPiloteDialog(Pilote pilote, boolean isCopy) { openPiloteDialog(pilote, isCopy, false); }
    private void openPiloteDialog(Pilote pilote, boolean isCopy, boolean readOnly) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/RegisterDialog.fxml"));
            DialogPane pane = loader.load();
            RegisterDialogController ctrl = loader.getController();
            ctrl.setMode(true);
            if (pilote != null) ctrl.setPilote(pilote, isCopy);
            ctrl.setReadOnly(readOnly);
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(pane);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(readOnly ? "Voir Pilote" : (pilote == null || isCopy ? "Ajouter Pilote" : "Éditer Pilote"));
            dialog.showAndWait();
            refreshPiloteTable();
        } catch (Exception e) { e.printStackTrace(); }
    }
    private void openPersonnelDialog(Personnel personnel, boolean isCopy) { openPersonnelDialog(personnel, isCopy, false); }
    private void openPersonnelDialog(Personnel personnel, boolean isCopy, boolean readOnly) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/RegisterDialog.fxml"));
            DialogPane pane = loader.load();
            RegisterDialogController ctrl = loader.getController();
            ctrl.setMode(false);
            if (personnel != null) ctrl.setPersonnel(personnel, isCopy);
            ctrl.setReadOnly(readOnly);
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(pane);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle(readOnly ? "Voir Personnel" : (personnel == null || isCopy ? "Ajouter Personnel" : "Éditer Personnel"));
            dialog.showAndWait();
            refreshPersonnelTable();
        } catch (Exception e) { e.printStackTrace(); }
    }
}

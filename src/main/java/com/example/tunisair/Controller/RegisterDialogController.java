package com.example.tunisair.Controller;

import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;
import com.example.tunisair.DAO.PiloteDAO;
import com.example.tunisair.DAO.PersonnelDAO;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.scene.image.Image;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class RegisterDialogController {
    @FXML private DialogPane dialogPane;
    @FXML private ImageView avatarImage;
    @FXML private Button chooseImageBtn;
    @FXML private TextField nomField, prenomField, licenceOrTypeField, dateOrLangueField, heuresOrSecoursField;
    @FXML private Label labelLicenceOrType, labelDateOrLangue, labelHeuresOrSecours;
    @FXML private Button saveBtn, cancelBtn;

    private Pilote editingPilote;
    private Personnel editingPersonnel;
    private boolean isPiloteMode;
    private PiloteDAO piloteDAO = new PiloteDAO();
    private PersonnelDAO personnelDAO = new PersonnelDAO();
    private Runnable onSaved;
    private boolean readOnly = false;

    @FXML
    public void initialize() {
        saveBtn.setOnAction(e -> {
            try {
                onSave();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });
        cancelBtn.setOnAction(e -> onCancel());
        chooseImageBtn.setOnAction(e -> onChooseImage());
        // Validation: disable save if invalid
        saveBtn.disableProperty().bind(Bindings.createBooleanBinding(() -> !isFormValid(),
            nomField.textProperty(), prenomField.textProperty(), licenceOrTypeField.textProperty(),
            dateOrLangueField.textProperty(), heuresOrSecoursField.textProperty()
        ));
    }

    public void setMode(boolean piloteMode) {
        this.isPiloteMode = piloteMode;
        if (piloteMode) {
            labelLicenceOrType.setText("Licence:");
            labelDateOrLangue.setText("Date obtention:");
            labelHeuresOrSecours.setText("Heures vol:");
            dateOrLangueField.setPromptText("yyyy-MM-dd");
        } else {
            labelLicenceOrType.setText("Type:");
            labelDateOrLangue.setText("Langue(s):");
            labelHeuresOrSecours.setText("Secours:");
            dateOrLangueField.setPromptText("");
        }
    }

    public void setPilote(Pilote pilote, boolean isCopy) {
        this.editingPilote = isCopy ? clonePilote(pilote) : pilote;
        this.isPiloteMode = true;
        if (pilote != null) {
            nomField.setText(pilote.getNom());
            prenomField.setText(pilote.getPrenom());
            licenceOrTypeField.setText(pilote.getNumeroLicence());
            dateOrLangueField.setText(pilote.getDateObtentionLicence() != null ? pilote.getDateObtentionLicence().toString() : "");
            heuresOrSecoursField.setText(String.valueOf(pilote.getHeuresVol()));
            setAvatar(pilote.getImage());
        }
    }
    public void setPersonnel(Personnel personnel, boolean isCopy) {
        this.editingPersonnel = isCopy ? clonePersonnel(personnel) : personnel;
        this.isPiloteMode = false;
        if (personnel != null) {
            nomField.setText(personnel.getNom());
            prenomField.setText(personnel.getPrenom());
            licenceOrTypeField.setText(personnel.getType());
            dateOrLangueField.setText(personnel.getLangueParlee());
            heuresOrSecoursField.setText(personnel.getFormationSecours() ? "Oui" : "Non");
            setAvatar(personnel.getImage());
        }
    }
    public void setReadOnly(boolean readOnly) {
        this.readOnly = readOnly;
        nomField.setDisable(readOnly);
        prenomField.setDisable(readOnly);
        licenceOrTypeField.setDisable(readOnly);
        dateOrLangueField.setDisable(readOnly);
        heuresOrSecoursField.setDisable(readOnly);
        chooseImageBtn.setDisable(readOnly);
        saveBtn.setDisable(readOnly);
    }
    public void setOnSaved(Runnable cb) { this.onSaved = cb; }

    private void setAvatar(String url) {
        if (url == null || url.isEmpty()) url = "/com/example/tunisair/images/user-avatar.webp";
        try {
            avatarImage.setImage(new Image(url.startsWith("http") ? url : getClass().getResource(url).toExternalForm(), 64, 64, true, true));
        } catch (Exception e) {
            avatarImage.setImage(new Image(getClass().getResource("/com/example/tunisair/images/user-avatar.webp").toExternalForm(), 64, 64, true, true));
        }
    }

    public boolean isFormValid() throws SQLException {
        if (isPiloteMode) {
            return !nomField.getText().trim().isEmpty() && !prenomField.getText().trim().isEmpty()
                && !licenceOrTypeField.getText().trim().isEmpty()
                && !dateOrLangueField.getText().trim().isEmpty()
                && !heuresOrSecoursField.getText().trim().isEmpty()
                && isLicenceUnique(licenceOrTypeField.getText().trim(), editingPilote);
        } else {
            return !nomField.getText().trim().isEmpty() && !prenomField.getText().trim().isEmpty()
                && (licenceOrTypeField.getText().equals("HOTESSE") || licenceOrTypeField.getText().equals("STEWARD"))
                && !dateOrLangueField.getText().trim().isEmpty()
                && (heuresOrSecoursField.getText().equalsIgnoreCase("Oui") || heuresOrSecoursField.getText().equalsIgnoreCase("Non"));
        }
    }

    private boolean isLicenceUnique(String licence, Pilote current) throws SQLException {
        List<Pilote> all = piloteDAO.findAll();
        for (Pilote p : all) {
            if (p.getNumeroLicence().equals(licence) && (current == null || !p.getId().equals(current.getId()))) {
                return false;
            }
        }
        return true;
    }

    public void onSave() throws SQLException {
        if (!isFormValid()) return;
        if (isPiloteMode) {
            Pilote p = editingPilote != null ? editingPilote : new Pilote();
            p.setNom(nomField.getText().trim());
            p.setPrenom(prenomField.getText().trim());
            p.setNumeroLicence(licenceOrTypeField.getText().trim());
            try {
                p.setDateObtentionLicence(LocalDate.parse(dateOrLangueField.getText().trim()));
            } catch (Exception e) { p.setDateObtentionLicence(null); }
            try {
                p.setHeuresVol(Integer.parseInt(heuresOrSecoursField.getText().trim()));
            } catch (Exception e) { p.setHeuresVol(0); }
            if (avatarImage.getImage() != null) p.setImage(avatarImage.getImage().getUrl());
            p.setActive(true);
            if (p.getId() == null || p.getId().isEmpty()) piloteDAO.create(p); else piloteDAO.update(p);
        } else {
            Personnel per = editingPersonnel != null ? editingPersonnel : new Personnel();
            per.setNom(nomField.getText().trim());
            per.setPrenom(prenomField.getText().trim());
            per.setType(licenceOrTypeField.getText().trim());
            per.setLangueParlee(dateOrLangueField.getText().trim());
            per.setFormationSecours(heuresOrSecoursField.getText().equalsIgnoreCase("Oui"));
            if (avatarImage.getImage() != null) per.setImage(avatarImage.getImage().getUrl());
            per.setActive(true);
            if (per.getId() == null || per.getId().isEmpty()) personnelDAO.create(per); else personnelDAO.update(per);
        }
        if (onSaved != null) onSaved.run();
        dialogPane.getScene().getWindow().hide();
    }

    public void onCancel() {
        dialogPane.getScene().getWindow().hide();
    }

    public void onChooseImage() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Choisir une image");
        fc.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp", "*.gif")
        );
        Window window = dialogPane.getScene().getWindow();
        File file = fc.showOpenDialog(window);
        if (file != null) {
            avatarImage.setImage(new Image(file.toURI().toString(), 64, 64, true, true));
        }
    }

    private Pilote clonePilote(Pilote p) {
        Pilote c = new Pilote();
        c.setNom(p.getNom());
        c.setPrenom(p.getPrenom());
        c.setNumeroLicence("");
        c.setDateObtentionLicence(p.getDateObtentionLicence());
        c.setHeuresVol(p.getHeuresVol());
        c.setImage(p.getImage());
        c.setActive(true);
        return c;
    }
    private Personnel clonePersonnel(Personnel p) {
        Personnel c = new Personnel();
        c.setNom(p.getNom());
        c.setPrenom(p.getPrenom());
        c.setType(p.getType());
        c.setLangueParlee(p.getLangueParlee());
        c.setFormationSecours(p.getFormationSecours());
        c.setImage(p.getImage());
        c.setActive(true);
        return c;
    }
}

package com.example.tunisair.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

public class Pilote {

    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty nom = new SimpleStringProperty();
    private final StringProperty prenom = new SimpleStringProperty();
    private final StringProperty numeroLicence = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateObtentionLicence = new SimpleObjectProperty<>();
    private final IntegerProperty heuresVol = new SimpleIntegerProperty();
    private final StringProperty image = new SimpleStringProperty();
    private final ObservableList<Pair<LocalDateTime, LocalDateTime>> busyPeriods = FXCollections.observableArrayList();

    private boolean active = true;

    public Pilote() {}

    public Pilote(String id, String nom, String prenom, String numeroLicence, int heuresVol , LocalDate dateObtentionLicence) {
        this.id.set(id);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.numeroLicence.set(numeroLicence);
        this.dateObtentionLicence.set(dateObtentionLicence);
        this.heuresVol.set(heuresVol);
    }

    // --- Getters
    public String getId() {
        return id.get();
    }

    public String getNom() {
        return nom.get();
    }

    public String getPrenom() {
        return prenom.get();
    }

    public String getNumeroLicence() {
        return numeroLicence.get();
    }

    public LocalDate getDateObtentionLicence() {
        return dateObtentionLicence.get();
    }

    public int getHeuresVol() {
        return heuresVol.get();
    }

    public String getImage() { return image.get(); }

    public ObservableList<Pair<LocalDateTime, LocalDateTime>> getBusyPeriods() { return busyPeriods; }

    public boolean isActive() { return active; }

    // --- Setters
    public void setId(String id) {
        this.id.set(id);
    }

    public void setNom(String nom) {
        this.nom.set(nom);
    }

    public void setPrenom(String prenom) {
        this.prenom.set(prenom);
    }

    public void setNumeroLicence(String numeroLicence) {
        this.numeroLicence.set(numeroLicence);
    }

    public void setDateObtentionLicence(LocalDate date) {
        this.dateObtentionLicence.set(date);
    }

    public void setHeuresVol(int heures) {
        this.heuresVol.set(heures);
    }

    public void setImage(String img) { this.image.set(img); }

    public void setBusyPeriods(java.util.List<Pair<LocalDateTime, LocalDateTime>> periods) { busyPeriods.setAll(periods); }

    public void setActive(boolean active) { this.active = active; }

    // --- Properties (JavaFX bindings)
    public StringProperty idProperty() {
        return id;
    }

    public StringProperty nomProperty() {
        return nom;
    }

    public StringProperty prenomProperty() {
        return prenom;
    }

    public StringProperty numeroLicenceProperty() {
        return numeroLicence;
    }

    public ObjectProperty<LocalDate> dateObtentionLicenceProperty() {
        return dateObtentionLicence;
    }

    public IntegerProperty heuresVolProperty() {
        return heuresVol;
    }

    public StringProperty imageProperty() { return image; }

    @Override
    public String toString() {
        return nom.get() + " " + prenom.get() + " (" + numeroLicence.get() + ")";
    }
}

package com.example.tunisair.Model;

import java.time.LocalDateTime;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

public class Personnel {

    private final StringProperty id              = new SimpleStringProperty();
    private final StringProperty nom             = new SimpleStringProperty();
    private final StringProperty prenom          = new SimpleStringProperty();
    private final StringProperty type            = new SimpleStringProperty();  // HOTESSE ou STEWARD
    private final StringProperty langueParlee    = new SimpleStringProperty();
    private final BooleanProperty formationSecours = new SimpleBooleanProperty();
    private final StringProperty image = new SimpleStringProperty();
    private final ObservableList<Pair<LocalDateTime, LocalDateTime>> busyPeriods = FXCollections.observableArrayList();

    private boolean active = true;

    public Personnel() {}

    public Personnel(String id, String nom, String prenom, String type )
    {
        this.id.set(id);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.type.set(type);
    }

    public Personnel(String id, String nom, String prenom, String type, String langueParlee, boolean formationSecours) {
        this.id.set(id);
        this.nom.set(nom);
        this.prenom.set(prenom);
        this.type.set(type);
        this.langueParlee.set(langueParlee);
        this.formationSecours.set(formationSecours);
    }

    // Getters standards (utiles dans le DAO ou le service)
    public String getId() {
        return id.get();
    }

    public String getNom() {
        return nom.get();
    }

    public String getPrenom() {
        return prenom.get();
    }

    public String getType() {
        return type.get();
    }

    public String getLangueParlee() {
        return langueParlee.get();
    }

    public boolean getFormationSecours() {
        return formationSecours.get();
    }

    public String getImage() { return image.get(); }

    public boolean isActive() { return active; }

    // Setters standards
    public void setId(String value) {
        id.set(value);
    }

    public void setNom(String value) {
        nom.set(value);
    }

    public void setPrenom(String value) {
        prenom.set(value);
    }

    public void setType(String value) {
        type.set(value);
    }

    public void setLangueParlee(String value) {
        langueParlee.set(value);
    }

    public void setFormationSecours(boolean value) {
        formationSecours.set(value);
    }

    public void setImage(String img) { this.image.set(img); }

    public void setActive(boolean active) { this.active = active; }

    // Méthodes property nécessaires pour la liaison TableView
    public StringProperty idProperty() {
        return id;
    }

    public StringProperty nomProperty() {
        return nom;
    }

    public StringProperty prenomProperty() {
        return prenom;
    }

    public StringProperty typeProperty() {
        return type;
    }

    public StringProperty langueParleeProperty() {
        return langueParlee;
    }

    public BooleanProperty formationSecoursProperty() {
        return formationSecours;
    }

    public StringProperty imageProperty() { return image; }

    public ObservableList<Pair<LocalDateTime, LocalDateTime>> getBusyPeriods() { return busyPeriods; }

    public void setBusyPeriods(java.util.List<Pair<LocalDateTime, LocalDateTime>> periods) { busyPeriods.setAll(periods); }

    @Override
    public String toString() {
        return nom.get() + " " + prenom.get() + " : " + type.get() ;
    }
}

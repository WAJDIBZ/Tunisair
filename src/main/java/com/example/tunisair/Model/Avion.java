package com.example.tunisair.Model;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.HashMap;
import java.util.Map;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

public class Avion {
    private final StringProperty id = new SimpleStringProperty();
    private final StringProperty immatriculation = new SimpleStringProperty();
    private final StringProperty marque = new SimpleStringProperty();
    private final StringProperty modele = new SimpleStringProperty();
    private final IntegerProperty capacite = new SimpleIntegerProperty();
    private final StringProperty statut = new SimpleStringProperty();
    private final StringProperty image = new SimpleStringProperty();
    
    // Map pour stocker les capacités par modèle d'avion
    private static final Map<String, Integer> CAPACITES_PAR_MODELE = new HashMap<>();
    
    static {
        // Airbus
        CAPACITES_PAR_MODELE.put("A320", 150);
        CAPACITES_PAR_MODELE.put("A330", 220);
        CAPACITES_PAR_MODELE.put("A350", 300);
        
        // Boeing
        CAPACITES_PAR_MODELE.put("737", 180);
        CAPACITES_PAR_MODELE.put("747", 400);
        CAPACITES_PAR_MODELE.put("777", 350);
        
        // Embraer
        CAPACITES_PAR_MODELE.put("E170", 80);
        CAPACITES_PAR_MODELE.put("E190", 100);
        
        // ATR
        CAPACITES_PAR_MODELE.put("ATR 42", 50);
        CAPACITES_PAR_MODELE.put("ATR 72", 70);
    }    public Avion() {
        // Génération automatique de l'immatriculation lors de la création
        generateImmatriculation();
    }
    
    /**
     * Génère une immatriculation unique au format 123TN2025
     */
    private void generateImmatriculation() {
        // Génération des 3 chiffres aléatoires
        int randomNum = (int)(Math.random() * 900) + 100; // Nombre entre 100 et 999
        
        // Année courante
        int currentYear = Year.now().getValue();
        
        // Format "123TN2025"
        String newImmatriculation = randomNum + "TN" + currentYear;
        this.immatriculation.set(newImmatriculation);
    }
    
    /**
     * Met à jour automatiquement la capacité en fonction du modèle sélectionné
     */
    public void updateCapaciteFromModele() {
        String modeleValue = this.modele.get();
        if (modeleValue != null && CAPACITES_PAR_MODELE.containsKey(modeleValue)) {
            this.capacite.set(CAPACITES_PAR_MODELE.get(modeleValue));
        }
    }

    // --- ID ---
    public String getId() {
        return id.get();
    }
    public void setId(String id) {
        this.id.set(id);
    }
    public StringProperty idProperty() {
        return id;
    }

    // --- Immatriculation ---
    public String getImmatriculation() {
        return immatriculation.get();
    }
    public void setImmatriculation(String immatriculation) {
        this.immatriculation.set(immatriculation);
    }
    public StringProperty immatriculationProperty() {
        return immatriculation;
    }

    // --- Marque ---
    public String getMarque() {
        return marque.get();
    }
    public void setMarque(String marque) {
        this.marque.set(marque);
    }
    public StringProperty marqueProperty() {
        return marque;
    }    // --- Modèle ---
    public String getModele() {
        return modele.get();
    }
    public void setModele(String modele) {
        this.modele.set(modele);
        // Mettre à jour automatiquement la capacité lors du changement de modèle
        updateCapaciteFromModele();
    }
    public StringProperty modeleProperty() {
        return modele;
    }

    // --- Capacité ---
    public int getCapacite() {
        return capacite.get();
    }
    public void setCapacite(int capacite) {
        this.capacite.set(capacite);
    }
    public IntegerProperty capaciteProperty() {
        return capacite;
    }

    // --- Statut ---
    public String getStatut() {
        return statut.get();
    }
    public void setStatut(String statut) {
        this.statut.set(statut);
    }
    public StringProperty statutProperty() {
        return statut;
    }

    // --- Image ---
    public String getImage() {
        return image.get();
    }
    public void setImage(String image) {
        this.image.set(image);
    }
    public StringProperty imageProperty() {
        return image;
    }

    private ObservableList<Pair<LocalDateTime, LocalDateTime>> busyPeriods = FXCollections.observableArrayList();

    public ObservableList<Pair<LocalDateTime, LocalDateTime>> getBusyPeriods() {
        return busyPeriods;
    }
    public void setBusyPeriods(java.util.List<Pair<LocalDateTime, LocalDateTime>> periods) {
        busyPeriods.setAll(periods);
    }

    @Override
    public String toString() {
        return immatriculation.get() + " (" + modele.get() + ")";
    }
}

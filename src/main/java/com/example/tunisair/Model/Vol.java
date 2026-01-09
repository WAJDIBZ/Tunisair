package com.example.tunisair.Model;

import java.time.LocalDateTime;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

public class Vol {
    private String id;
    private String code;
    private String destination;
    private LocalDateTime dateDepart;
    private LocalDateTime dateArrivee;
    private Equipage equipage;
    private Pilote pilote;
    private String origine;
    private Avion avion;
    private Pilote pilote2;
    private int passengers;
    private int userId;
    private ObservableList<Pair<java.time.LocalDateTime, java.time.LocalDateTime>> busyPeriods = FXCollections.observableArrayList();
    private String statut;
    private int heuresVol;

    // Constructeurs, getters/setters
    public Vol(String id, String code, String destination, LocalDateTime dateDepart, LocalDateTime dateArrivee, Equipage equipage, Pilote pilote) {
        this.id = id;
        this.code = code;
        this.destination = destination;
        this.dateDepart = dateDepart;
        this.dateArrivee = dateArrivee;
        this.equipage = equipage;
        this.pilote = pilote;
    }
    public Vol() {
        // Constructeur par défaut pour JavaFX et DAO
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }
    public String getDestination() {
        return destination;
    }
    public void setDestination(String destination) {
        this.destination = destination;
    }
    public LocalDateTime getDateDepart() {
        return dateDepart;
    }
    public void setDateDepart(LocalDateTime dateDepart) {
        this.dateDepart = dateDepart;
    }
    public LocalDateTime getDateArrivee() {
        return dateArrivee;
    }
    public void setDateArrivee(LocalDateTime dateArrivee) {
        this.dateArrivee = dateArrivee;
    }
    public Equipage getEquipage() {
        return equipage;
    }
    public void setEquipage(Equipage equipage) {
        this.equipage = equipage;
    }
    public Pilote getPilote() {
        return pilote;
    }
    public void setPilote(Pilote pilote) {
        this.pilote = pilote;
    }
    public String getOrigine() { return origine; }
    public void setOrigine(String origine) { this.origine = origine; }
    public Avion getAvion() { return avion; }
    public void setAvion(Avion avion) { this.avion = avion; }
    public Pilote getPilote2() { return pilote2; }
    public void setPilote2(Pilote pilote2) { this.pilote2 = pilote2; }
    public int getPassengers() { return passengers; }
    public void setPassengers(int passengers) { this.passengers = passengers; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public ObservableList<Pair<java.time.LocalDateTime, java.time.LocalDateTime>> getBusyPeriods() { return busyPeriods; }
    public void setBusyPeriods(java.util.List<Pair<java.time.LocalDateTime, java.time.LocalDateTime>> periods) { busyPeriods.setAll(periods); }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public int getHeuresVol() { return heuresVol; }
    public void setHeuresVol(int heuresVol) { this.heuresVol = heuresVol; }
    @Override
    public String toString() {
        return "Vol{" +
                "id='" + id + '\'' +
                ", code='" + code + '\'' +
                ", destination='" + destination + '\'' +
                ", dateDepart=" + dateDepart +
                ", dateArrivee=" + dateArrivee +
                ", equipage=" + equipage +
                ", pilote=" + pilote +
                '}';
    }
}
package com.example.tunisair.Model;

import java.time.LocalDateTime;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.util.Pair;

public class Equipage {
    private String id;
    private List<Personnel> personnel;
    private ObservableList<Pair<LocalDateTime, LocalDateTime>> busyPeriods = FXCollections.observableArrayList();

 public Equipage() {}
  public Equipage(String id, List<Personnel> personnel) {
        this.id = id;
        this.personnel = personnel;
    }
    public String getId() {
        return id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public List<Personnel> getPersonnel() {
        return personnel;
    }
    public void setPersonnel(List<Personnel> personnel) {
        this.personnel = personnel;
    }
    public ObservableList<Pair<LocalDateTime, LocalDateTime>> getBusyPeriods() { return busyPeriods; }
    public void setBusyPeriods(java.util.List<Pair<LocalDateTime, LocalDateTime>> periods) { busyPeriods.setAll(periods); }
    @Override
    public String toString() {
        return "Equipage {" +
                "id=" + id +

                '}';
    }
}
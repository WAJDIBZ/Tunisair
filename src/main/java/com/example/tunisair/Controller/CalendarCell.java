package com.example.tunisair.Controller;

import java.time.LocalDate;

import javafx.scene.layout.VBox;

public class CalendarCell extends VBox {
    private LocalDate date;
    public CalendarCell(LocalDate date) {
        this.date = date;
        getStyleClass().add("calendar-cell");
    }
    public LocalDate getDate() { return date; }
}

package com.example.tunisair.Controller;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import com.example.tunisair.DAO.VolDAO;
import com.example.tunisair.Model.Vol;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class FlightCalendarController {
    @FXML private GridPane calendarGrid;
    @FXML private Label monthYearLabel;
    @FXML private Button prevMonthBtn, nextMonthBtn;

    private YearMonth currentMonth;
    private Map<LocalDate, List<Vol>> flightsByDay = new HashMap<>();
    private ObservableList<Vol> allFlights = FXCollections.observableArrayList();

    private final VolDAO volDAO = new VolDAO();

    @FXML
    public void initialize() {
        currentMonth = YearMonth.now();
        loadFlights();
        setupNavigation();
        renderCalendar(currentMonth);
    }

    private void loadFlights() {
        try {
            allFlights.setAll(volDAO.findAll());
            flightsByDay = allFlights.stream()
                .collect(Collectors.groupingBy(v -> v.getDateDepart().toLocalDate()));
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("[DEBUG] Flights loaded: " + allFlights.size());
    }

    private void setupNavigation() {
        prevMonthBtn.setOnAction(e -> {
            currentMonth = currentMonth.minusMonths(1);
            renderCalendar(currentMonth);
        });
        nextMonthBtn.setOnAction(e -> {
            currentMonth = currentMonth.plusMonths(1);
            renderCalendar(currentMonth);
        });
    }

    public void renderCalendar(YearMonth month) {
        calendarGrid.getChildren().removeIf(n -> GridPane.getRowIndex(n) != null && GridPane.getRowIndex(n) > 0);
        monthYearLabel.setText(month.getMonth().getDisplayName(TextStyle.FULL, Locale.getDefault()) + " " + month.getYear());

        LocalDate firstOfMonth = month.atDay(1);
        int firstDayOfWeek = firstOfMonth.getDayOfWeek().getValue(); // 1=Mon, 7=Sun
        int daysInMonth = month.lengthOfMonth();

        for (int row = 1; row <= 6; row++) {
            for (int col = 0; col < 7; col++) {
                int cellDay = (row - 1) * 7 + col - (firstDayOfWeek - 1) + 1;
                VBox cell = new VBox(4);
                cell.getStyleClass().add("calendar-cell");
                if (cellDay >= 1 && cellDay <= daysInMonth) {
                    LocalDate date = month.atDay(cellDay);
                    Label dayNum = new Label(String.valueOf(cellDay));
                    dayNum.getStyleClass().add("calendar-daynum");
                    cell.getChildren().add(dayNum);

                    List<Vol> vols = flightsByDay.getOrDefault(date, Collections.emptyList())
                        .stream()
                        .sorted(Comparator.comparing(Vol::getDateDepart))
                        .collect(Collectors.toList());
                    for (Vol v : vols) {
                        Button badge = new Button(v.getCode() + " " + v.getDateDepart().toLocalTime().toString());
                        badge.getStyleClass().add("flight-badge");
                        badge.setOnAction(ev -> showFlightDetails(v));
                        cell.getChildren().add(badge);
                    }
                }
                GridPane.setRowIndex(cell, row);
                GridPane.setColumnIndex(cell, col);
                calendarGrid.getChildren().add(cell);
            }
        }
    }

    private void showFlightDetails(Vol vol) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/tunisair/fxml/FlightDetailsView.fxml"));
            DialogPane dialogPane = loader.load();
            FlightDetailsController ctrl = loader.getController();
            ctrl.setFlight(vol);
            Dialog<Void> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.initOwner(calendarGrid.getScene().getWindow());
            dialog.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void refreshCalendar() {
        loadFlights();
        renderCalendar(currentMonth);
    }
}

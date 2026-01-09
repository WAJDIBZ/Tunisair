package com.example.tunisair.Controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.example.tunisair.Service.StatisticsService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

public class StatsController {
    @FXML private WebView webView;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button refreshBtn;

    private final StatisticsService statisticsService = new com.example.tunisair.Service.StatisticsServiceImpl();
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @FXML
    public void initialize() {
        // Set default period to cover all test data (2025-05-01 to 2025-06-30)
        startDatePicker.setValue(LocalDate.of(2025, 5, 1));
        endDatePicker.setValue(LocalDate.of(2025, 6, 30));
        refreshBtn.setOnAction(e -> loadStats());
        webView.getStyleClass().add("stats-webview");
        loadStats();
    }

    private void loadStats() {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        // --- Data aggregation ---
        List<Map<String, Object>> volsParJour = statisticsService != null ? statisticsService.getVolsParJour(start, end) : List.of();
        double tauxOccupation = statisticsService != null ? statisticsService.getTauxOccupation(start, end) : 0.0;
        List<Map<String, Object>> topDest = statisticsService != null ? statisticsService.getTopDestinations(start, end, 5) : List.of();
        List<Map<String, Object>> personnelType = statisticsService != null ? statisticsService.getPersonnelTypeDistribution() : List.of();
        List<Map<String, Object>> heuresPilotes = statisticsService != null ? statisticsService.getHeuresVolPilotes(start, end, 5) : List.of();
        List<Map<String, Object>> volsParAvion = statisticsService != null ? statisticsService.getVolsParAvion(start, end, 5) : List.of();
        double moyennePassagers = statisticsService != null ? statisticsService.getMoyennePassagersParVol(start, end) : 0.0;
        List<Map<String, Object>> volsAnnulesParJour = statisticsService != null ? statisticsService.getVolsAnnulesParJour(start, end) : List.of();
        Map<String, Object> stats = new HashMap<>();
        stats.put("volsParJour", volsParJour);
        stats.put("tauxOccupation", tauxOccupation);
        stats.put("topDest", topDest);
        stats.put("personnelType", personnelType);
        stats.put("heuresPilotes", heuresPilotes);
        stats.put("volsParAvion", volsParAvion);
        stats.put("moyennePassagers", moyennePassagers);
        stats.put("volsAnnulesParJour", volsAnnulesParJour);
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String json = mapper.writeValueAsString(stats);
            WebEngine engine = webView.getEngine();
            engine.load(getClass().getResource("/com/example/tunisair/echarts_stats.html").toExternalForm());
            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    Platform.runLater(() -> {
                        engine.executeScript("renderStats(" + json + ")");
                    });
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

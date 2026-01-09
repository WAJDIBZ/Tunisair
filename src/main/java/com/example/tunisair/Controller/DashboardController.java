package com.example.tunisair.Controller;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import com.example.tunisair.Util.SessionManager;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DashboardController {

    @FXML
    private StackPane mainContent;

    @FXML
    private Label clockLabel;
    @FXML
    private Label dateLabel;

    @FXML
    private javafx.scene.layout.BorderPane statsView;

    @FXML
    private javafx.scene.layout.BorderPane flightCalendarView;

    @FXML
    private com.example.tunisair.Controller.FlightCalendarController flightCalendarController;

    @FXML
    public void initialize() {
        // Start the live clock and date
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            LocalDateTime now = LocalDateTime.now();
            clockLabel.setText(now.format(timeFormatter));
            dateLabel.setText(now.format(dateFormatter));
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        SessionManager.clear();
        //  retour au login
        try {
            FXMLLoader loader = new FXMLLoader(getClass()
                    .getResource("/com/example/tunisair/fxml/LoginView.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setTitle("login");
            stage.setScene(new Scene(root));
           // stage.setFullScreen(true);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();

        }


    }

    @FXML
    private void showFlightCalendar(ActionEvent event) {
        statsView.setVisible(false);
        flightCalendarView.setVisible(true);
        mainContent.getChildren().clear();
        mainContent.getChildren().add(flightCalendarView);
        if (flightCalendarController != null) {
            flightCalendarController.refreshCalendar();
        }
    }

    @FXML
    private void showDashboard(ActionEvent event) {
        flightCalendarView.setVisible(false);
        statsView.setVisible(true);
        mainContent.getChildren().clear();
        mainContent.getChildren().add(statsView);
    }

    @FXML
    private void showVols(ActionEvent event) {
        loadUI("VolView.fxml");
    }

    @FXML
    private void showAvions(ActionEvent event) {
        loadUI("AvionView.fxml");
    }

    @FXML
    private void showEquipages(ActionEvent event) {
        loadUI("EquipageView.fxml");
    }

    @FXML
    private void showPassagers(ActionEvent event) {
        loadUI("PassagerView.fxml");
    }

    @FXML
    private void showRecherche(ActionEvent event) {
        loadUI("RechercheVolView.fxml");
    }

    @FXML
    private void showRapports(ActionEvent event) {
        loadUI("RapportsView.fxml");
    }

    @FXML
    private void showStatistiques(ActionEvent event) {
        loadUI("StatistiquesView.fxml");
    }

    @FXML
    private void showProgrammation(ActionEvent event) {
        loadUI("ScheduleVolWizard.fxml");
    }

    private void loadUI(String fxmlFile) {
        try {
            // Vide l'ancien
            mainContent.getChildren().clear();
            // Charge le nouveau pane
            Parent pane = FXMLLoader.load(
                    getClass().getResource("/com/example/tunisair/fxml/" + fxmlFile)
            );
            mainContent.getChildren().add(pane);
        } catch (IOException e) {
            e.printStackTrace();

        }
    }
}

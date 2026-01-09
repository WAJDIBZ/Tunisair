package com.example.tunisair.Controller;

import com.example.tunisair.DAO.*;
import com.example.tunisair.Model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.*;
import java.util.List;

public class FlightDetailsController {
    @FXML private Label flightCodeLabel, routeLabel, datesLabel, passengersLabel;
    @FXML private ImageView planeImage;
    @FXML private Label planeImmatLabel, planeModelLabel;
    @FXML private HBox pilotsBox, crewBox;
    @FXML private DialogPane dialogPane;

    private final AvionDAO avionDAO = new AvionDAO();
    private final PiloteDAO piloteDAO = new PiloteDAO();
    private final PersonnelDAO personnelDAO = new PersonnelDAO();
    private final EquipageDAO equipageDAO = new EquipageDAO();

    public void setFlight(Vol vol) {
        try {
            flightCodeLabel.setText("Flight " + vol.getCode());
            routeLabel.setText(vol.getOrigine() + " → " + vol.getDestination());
            datesLabel.setText("Departure: " + vol.getDateDepart() + "\nArrival: " + vol.getDateArrivee());
            passengersLabel.setText("Passengers: " + vol.getPassengers());

            Avion avion = avionDAO.findById(vol.getAvion().getId());
            planeImmatLabel.setText(avion.getImmatriculation());
            planeModelLabel.setText(avion.getMarque() + " " + avion.getModele());
            planeImage.setImage(new Image(avion.getImage(), 60, 40, true, true));

            pilotsBox.getChildren().clear();
            Pilote p1 = piloteDAO.findById(vol.getPilote().getId());
            Pilote p2 = null;
            if (vol.getPilote2() != null) {
                p2 = piloteDAO.findById(vol.getPilote2().getId());
            }
            pilotsBox.getChildren().add(createAvatar(p1.getImage(), p1.getNom() + " " + p1.getPrenom()));
            if (p2 != null) {
                pilotsBox.getChildren().add(createAvatar(p2.getImage(), p2.getNom() + " " + p2.getPrenom()));
            }

            crewBox.getChildren().clear();
            Equipage equipage = null;
            List<Personnel> crew = null;
            if (vol.getEquipage() != null && vol.getEquipage().getId() != null) {
                equipage = equipageDAO.findById(vol.getEquipage().getId());
                if (equipage != null) {
                    crew = equipageDAO.findMembers(equipage.getId());
                }
            }
            if (crew != null && !crew.isEmpty()) {
                for (Personnel per : crew) {
                    crewBox.getChildren().add(createAvatar(per.getImage(), per.getNom() + " " + per.getPrenom() + " (" + per.getType() + ")"));
                }
            } else {
                Label noCrewLabel = new Label("Aucun équipage disponible pour ce vol.");
                noCrewLabel.setStyle("-fx-font-style: italic; -fx-text-fill: #888;");
                crewBox.getChildren().add(noCrewLabel);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private VBox createAvatar(String imgPath, String name) {
        VBox box = new VBox(2);
        String safeImgPath = (imgPath == null || imgPath.trim().isEmpty()) ? "https://cdn.corenexis.com/i/d/ma22/AGYLBb.png?token=a46eb31bf41ceadee9fbda1b7b84f860" : imgPath;
        ImageView img;
        try {
            img = new ImageView(new Image(safeImgPath, 32, 32, true, true));
        } catch (Exception e) {
            img = new ImageView(new Image("https://cdn.corenexis.com/i/d/ma22/AGYLBb.png?token=a46eb31bf41ceadee9fbda1b7b84f860", 32, 32, true, true));
        }
        img.getStyleClass().add("modal-avatar");
        Label lbl = new Label(name);
        lbl.setStyle("-fx-font-size: 0.9em;");
        box.getChildren().addAll(img, lbl);
        return box;
    }

    @FXML
    private void closeDialog() {
        dialogPane.getScene().getWindow().hide();
    }
}

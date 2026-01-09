package com.example.tunisair.Controller;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.example.tunisair.DAO.AvionDAO;
import com.example.tunisair.DAO.PersonnelDAO;
import com.example.tunisair.DAO.PiloteDAO;
import com.example.tunisair.DAO.VolDAO;
import com.example.tunisair.Model.Avion;
import com.example.tunisair.Model.Equipage;
import com.example.tunisair.Model.Personnel;
import com.example.tunisair.Model.Pilote;
import com.example.tunisair.Model.Vol;

import javafx.animation.FadeTransition;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Pair;

public class ScheduleVolController {
    @FXML private AnchorPane stepPane;
    // Step 1 fields
    @FXML private ComboBox<String> origineCombo;
    @FXML private TextField destinationField, passengersField;
    @FXML private DatePicker dateDepartPicker, dateArriveePicker;
    @FXML private TextField heureDepartField, heureArriveeField;
    @FXML private Button nextBtn1;
    // Step 2 fields
    @FXML private FlowPane avionCardsPane;
    @FXML private Button nextBtn2, prevBtn2;
    // Step 3 fields
    @FXML private FlowPane piloteCardsPane;
    @FXML private Button nextBtn3, prevBtn3;
    // Step 4 fields
    @FXML private FlowPane personnelCardsPane;
    @FXML private Button nextBtn4, prevBtn4;
    // Step 5 fields
    @FXML private VBox recapBox;
    @FXML private Button saveBtn, prevBtn5;
    @FXML private HBox progressBar;
    @FXML private Label origineMsg;
@FXML private Label destinationMsg;
@FXML private Label departMsg;
@FXML private Label arriveeMsg;
@FXML private Label passengersMsg;

    // Wizard state
    private int currentStep = 1;
    private final Vol vol = new Vol();
    private Avion selectedAvion;
    private final List<Pilote> selectedPilotes = new ArrayList<>();
    private final List<Personnel> selectedPersonnel = new ArrayList<>();

    private AvionDAO avionDAO = new AvionDAO();
    private PiloteDAO piloteDAO = new PiloteDAO();
    private PersonnelDAO personnelDAO = new PersonnelDAO();
    private VolDAO volDAO = new VolDAO();

    // Selected items panes
    private HBox selectedAvionPane;
    private HBox selectedPilotesPane;
    private HBox selectedPersonnelPane;

    private static final List<String> TUNISIAN_AIRPORTS = Arrays.asList(
        "Tunis-Carthage (TUN)",
        "Monastir Habib Bourguiba (MIR)",
        "Djerba-Zarzis (DJE)",
        "Sfax-Thyna (SFA)",
        "Tozeur–Nefta (TOE)",
        "Tabarka–Ain Draham (TBJ)",
        "Gabès–Matmata (GAE)",
        "Gafsa–Ksar (GAF)",
        "Enfidha–Hammamet (NBE)"
    );

    @FXML
    public void initialize() {
        showStep(1);
        
    }

    private void showStep(int step) {
        try {
            String fxml = "/com/example/tunisair/fxml/VolStep" + step + "View.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            Node content = loader.load();
            content.getStyleClass().add("wizard-step");
            FadeTransition ft = new FadeTransition(javafx.util.Duration.millis(500), content);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
            stepPane.getChildren().setAll(content);
            currentStep = step;
            updateProgressBar(step);
            switch (step) {
                case 1:
                    origineCombo = (ComboBox<String>) content.lookup("#origineCombo");
                    if (origineCombo != null) {
                        origineCombo.setItems(FXCollections.observableArrayList(TUNISIAN_AIRPORTS));
                    }
                    destinationField = (TextField) content.lookup("#destinationField");
                    dateDepartPicker = (DatePicker) content.lookup("#dateDepartPicker");
                    dateArriveePicker = (DatePicker) content.lookup("#dateArriveePicker");
                    passengersField = (TextField) content.lookup("#passengersField");
                    heureDepartField = (TextField) content.lookup("#heureDepartField");
                    heureArriveeField = (TextField) content.lookup("#heureArriveeField");
                    nextBtn1 = (Button) content.lookup("#nextBtn1");
                    origineMsg = (Label) content.lookup("#origineMsg");
                    destinationMsg = (Label) content.lookup("#destinationMsg");
                    departMsg = (Label) content.lookup("#departMsg");
                    arriveeMsg = (Label) content.lookup("#arriveeMsg");
                    passengersMsg = (Label) content.lookup("#passengersMsg");
                    if (nextBtn1 != null) nextBtn1.setOnAction(this::goToStep2);
                    setupStep1Validation();
                    break;
                case 2:
                    avionCardsPane = (FlowPane) content.lookup("#avionCardsPane");
                    selectedAvionPane = (HBox) content.lookup("#selectedAvionPane");
                    nextBtn2 = (Button) content.lookup("#nextBtn2");
                    prevBtn2 = (Button) content.lookup("#prevBtn2");
                    if (nextBtn2 != null) nextBtn2.setOnAction(this::goToStep3);
                    if (prevBtn2 != null) prevBtn2.setOnAction(e2 -> showStep(1));
                    loadAvionCards();
                    updateSelectedAvionPane();
                    break;
                case 3:
                    piloteCardsPane = (FlowPane) content.lookup("#piloteCardsPane");
                    selectedPilotesPane = (HBox) content.lookup("#selectedPilotesPane");
                    nextBtn3 = (Button) content.lookup("#nextBtn3");
                    prevBtn3 = (Button) content.lookup("#prevBtn3");
                    if (nextBtn3 != null) nextBtn3.setOnAction(this::goToStep4);
                    if (prevBtn3 != null) prevBtn3.setOnAction(e3 -> showStep(2));
                    loadPiloteCards();
                    updateSelectedPilotesPane();
                    break;
                case 4:
                    personnelCardsPane = (FlowPane) content.lookup("#personnelCardsPane");
                    selectedPersonnelPane = (HBox) content.lookup("#selectedPersonnelPane");
                    nextBtn4 = (Button) content.lookup("#nextBtn4");
                    prevBtn4 = (Button) content.lookup("#prevBtn4");
                    if (nextBtn4 != null) nextBtn4.setOnAction(this::goToStep5);
                    if (prevBtn4 != null) prevBtn4.setOnAction(e4 -> showStep(3));
                    loadPersonnelCards();
                    updateSelectedPersonnelPane();
                    break;
                case 5:
                    recapBox = (VBox) content.lookup("#recapBox");
                    saveBtn = (Button) content.lookup("#saveBtn");
                    prevBtn5 = (Button) content.lookup("#prevBtn5");
                    if (saveBtn != null) saveBtn.setOnAction(this::saveVol);
                    if (prevBtn5 != null) prevBtn5.setOnAction(e5 -> showStep(4));
                    loadRecap();
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Step 1: Validation
    private void setupStep1Validation() {
        if (origineCombo == null) return;
        nextBtn1.setDisable(true);
        ChangeListener<Object> validator = (obs, o, n) -> {
            boolean valid = true;
            // Origine
            if (origineCombo.getValue() == null) {
                if (origineMsg != null) origineMsg.setText("Veuillez choisir un aéroport de départ.");
                valid = false;
            } else {
                if (origineMsg != null) origineMsg.setText("");
            }
            // Destination
            if (destinationField.getText().trim().isEmpty()) {
                if (destinationMsg != null) destinationMsg.setText("Veuillez saisir la destination.");
                valid = false;
            } else {
                if (destinationMsg != null) destinationMsg.setText("");
            }
            // Passagers
            String passVal = passengersField.getText().trim();
            if (passVal.isEmpty()) {
                if (passengersMsg != null) passengersMsg.setText("Veuillez saisir le nombre de passagers.");
                valid = false;
            } else if (!passVal.matches("\\d+")) {
                if (passengersMsg != null) passengersMsg.setText("Nombre invalide.");
                valid = false;
            } else if (Integer.parseInt(passVal) < 20) {
                if (passengersMsg != null) passengersMsg.setText("Minimum 20 passagers.");
                valid = false;
            } else {
                if (passengersMsg != null) passengersMsg.setText("");
            }
            // Dates et heures
            boolean depValid = true, arrValid = true;
            if (dateDepartPicker.getValue() == null || heureDepartField == null || !heureDepartField.getText().matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
                if (departMsg != null) departMsg.setText("Date/heure de départ invalide.");
                depValid = false;
                valid = false;
            } else {
                if (departMsg != null) departMsg.setText("");
            }
            if (dateArriveePicker.getValue() == null || heureArriveeField == null || !heureArriveeField.getText().matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
                if (arriveeMsg != null) arriveeMsg.setText("Date/heure d'arrivée invalide.");
                arrValid = false;
                valid = false;
            } else {
                if (arriveeMsg != null) arriveeMsg.setText("");
            }
            // Logique temporelle
            if (depValid && arrValid) {
                try {
                    LocalDate depDate = dateDepartPicker.getValue();
                    LocalDate arrDate = dateArriveePicker.getValue();
                    LocalTime depTime = LocalTime.parse(heureDepartField.getText());
                    LocalTime arrTime = LocalTime.parse(heureArriveeField.getText());
                    LocalDateTime dep = LocalDateTime.of(depDate, depTime);
                    LocalDateTime arr = LocalDateTime.of(arrDate, arrTime);
                    LocalDateTime now = LocalDateTime.now();
                    if (dep.isBefore(now)) {
                        if (departMsg != null) departMsg.setText("Le départ doit être dans le futur.");
                        valid = false;
                    }
                    if (arr.isBefore(now)) {
                        if (arriveeMsg != null) arriveeMsg.setText("L'arrivée doit être dans le futur.");
                        valid = false;
                    }
                    if (!arr.isAfter(dep)) {
                        if (arriveeMsg != null) arriveeMsg.setText("L'arrivée doit être après le départ.");
                        valid = false;
                    }
                } catch (Exception ex) {
                    // ignore, already handled
                }
            }
            nextBtn1.setDisable(!valid);
        };
        origineCombo.valueProperty().addListener(validator);
        destinationField.textProperty().addListener(validator);
        dateDepartPicker.valueProperty().addListener(validator);
        dateArriveePicker.valueProperty().addListener(validator);
        passengersField.textProperty().addListener(validator);
        if (heureDepartField != null) heureDepartField.textProperty().addListener(validator);
        if (heureArriveeField != null) heureArriveeField.textProperty().addListener(validator);
    }

    @FXML
    private void goToStep2(ActionEvent e) {
        // Save step 1 data
        vol.setOrigine(origineCombo.getValue());
        vol.setDestination(destinationField.getText().trim());
        LocalTime heureDepart = LocalTime.parse(heureDepartField.getText().trim());
        LocalTime heureArrivee = LocalTime.parse(heureArriveeField.getText().trim());
        LocalDateTime depart = LocalDateTime.of(dateDepartPicker.getValue(), heureDepart);
        LocalDateTime arrivee = LocalDateTime.of(dateArriveePicker.getValue(), heureArrivee);
        vol.setDateDepart(depart);
        vol.setDateArrivee(arrivee);
        vol.setPassengers(Integer.parseInt(passengersField.getText().trim()));
        showStep(2);
    }

    @FXML
    private void goToStep3(ActionEvent e) {
        if (selectedAvion == null) return;
        vol.setAvion(selectedAvion);
        showStep(3);
    }

    private void loadAvionCards() throws Exception {
        if (avionCardsPane == null) return;
        avionCardsPane.getChildren().clear();
        List<Avion> avions = avionDAO.findAll();
        int needed = vol.getPassengers();
        for (Avion avion : avions) {
            VBox card = createAvionCard(avion, "DISPONIBLE".equalsIgnoreCase(avion.getStatut()) && avion.getCapacite() >= needed);
            // Store the Avion in the card's properties for selection logic
            card.getProperties().put("avion", avion);
            // If this is the selectedAvion, apply .selected style
            if (selectedAvion != null && selectedAvion.getId().equals(avion.getId())) {
                if (!card.getStyleClass().contains("selected")) card.getStyleClass().add("selected");
            }
            avionCardsPane.getChildren().add(card);
        }
        // If a card is already selected, enable nextBtn2
        nextBtn2.setDisable(selectedAvion == null);
    }

    private void updateProgressBar(int step) {
        if (progressBar == null) {
            progressBar = (HBox) stepPane.getScene().lookup("#progressBar");
        }
        if (progressBar != null) {
            for (int i = 0; i < progressBar.getChildren().size(); i++) {
                Node n = progressBar.getChildren().get(i);
                n.getStyleClass().remove("active");
                if (i == step - 1) n.getStyleClass().add("active");
            }
        }
    }

    private VBox createAvionCard(Avion avion, boolean enabled) {
        VBox card = new VBox(5);
        card.getStyleClass().add("card");
        if (!enabled) card.getStyleClass().add("card-disabled");
        // DEBUG
        System.out.println("Avion card style classes: " + card.getStyleClass());

        ImageView img;
        String imagePath = avion.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            Image image = null;
            try {
                if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.startsWith("file:")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.matches("[A-Za-z]:.*") || imagePath.startsWith("/")) { // local absolute path
                    image = new Image("file:" + imagePath, true);
                } else {
                    // Try as resource
                    java.net.URL url = getClass().getResource("/com/example/tunisair/images/" + imagePath);
                    if (url != null) image = new Image(url.toExternalForm(), true);
                }
            } catch (Exception e) {
                image = null;
            }
            if (image == null || image.isError()) {
                image = resolveImage(null, "/user-avatar.webp");
            }
            img = new ImageView(image);
        } else {
            img = new ImageView(resolveImage(null, "/user-avatar.webp"));
        }
        img.setFitHeight(60); img.setPreserveRatio(true);
        img.getStyleClass().add("icon");
        Tooltip.install(img, new Tooltip("Avion: " + avion.getModele()));
        Label immat = new Label(avion.getImmatriculation());
        Label modele = new Label(avion.getModele());
        Label cap = new Label("Capacité: " + avion.getCapacite());
        Label marque = new Label(avion.getMarque());
        card.getChildren().addAll(img, immat, modele, cap, marque);
        Tooltip.install(card, new Tooltip("Sélectionner cet avion"));
        if (enabled) {
            card.setOnMouseClicked(ev -> {
                for (Node n : avionCardsPane.getChildren()) {
                    n.getStyleClass().remove("selected");
                }
                if (!card.getStyleClass().contains("selected")) card.getStyleClass().add("selected");
                selectedAvion = avion;
                nextBtn2.setDisable(false);
                updateSelectedAvionPane();
            });
        }
        return card;
    }

    private void loadPiloteCards() throws SQLException {
        if (piloteCardsPane == null) return;
        piloteCardsPane.getChildren().clear();
        List<Pilote> pilotes = piloteDAO.findAll();
        selectedPilotes.clear();
        for (Pilote pilote : pilotes) {
            boolean dispo = isAvailable(pilote.getBusyPeriods(), vol.getDateDepart(), vol.getDateArrivee());
            VBox card = createPiloteCard(pilote, dispo);
            piloteCardsPane.getChildren().add(card);
        }
        nextBtn3.setDisable(true);
    }

    private VBox createPiloteCard(Pilote pilote, boolean enabled) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        if (!enabled) card.getStyleClass().add("card-disabled");
        // DEBUG: print style classes
        System.out.println("Pilote card style classes: " + card.getStyleClass());

        ImageView img;
        String imagePath = pilote.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            Image image = null;
            try {
                if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.startsWith("file:")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.matches("[A-Za-z]:.*") || imagePath.startsWith("/")) { // local absolute path
                    image = new Image("file:" + imagePath, true);
                } else {
                    // Try as resource
                    java.net.URL url = getClass().getResource("/com/example/tunisair/images/" + imagePath);
                    if (url != null) image = new Image(url.toExternalForm(), true);
                }
            } catch (Exception e) {
                image = null;
            }
            if (image == null || image.isError()) {
                image = resolveImage(null, "/user-avatar.webp");
            }
            img = new ImageView(image);
        } else {
            img = new ImageView(resolveImage(null, "/user-avatar.webp"));
        }
        img.setFitHeight(60); img.setPreserveRatio(true);
        img.getStyleClass().add("icon");
        Tooltip.install(img, new Tooltip("Pilote: " + pilote.getNom() + " " + pilote.getPrenom()));
        Label nom = new Label(pilote.getNom() + " " + pilote.getPrenom());
        nom.getStyleClass().add("name-label");
        Label lic = new Label("Licence: " + pilote.getNumeroLicence());
        lic.getStyleClass().add("role-label");
        Label status = new Label();
        status.getStyleClass().add("status-label");
        Tooltip.install(card, new Tooltip(enabled ? "Sélectionner ce pilote" : "Pilote indisponible pour ce créneau"));
        if (enabled) {
            status.setText("Disponible");
        } else {
            Optional<Pair<LocalDateTime, LocalDateTime>> nextBusy = pilote.getBusyPeriods().stream()
                .filter(p -> p.getValue().isAfter(vol.getDateDepart()))
                .min(Comparator.comparing(Pair::getValue));
            if (nextBusy.isPresent()) {
                status.setText("Occupé jusqu'au " + nextBusy.get().getValue().toLocalDate().toString());
                status.getStyleClass().add("busy");
            } else {
                status.setText("Indisponible");
                status.getStyleClass().add("unavailable");
            }
        }
        card.getChildren().addAll(img, nom, lic, status);
        if (enabled) {
            card.setOnMouseClicked(ev -> {
                if (selectedPilotes.contains(pilote)) {
                    selectedPilotes.remove(pilote);
                    card.getStyleClass().remove("selected");
                } else if (selectedPilotes.size() < 2) {
                    selectedPilotes.add(pilote);
                    card.getStyleClass().add("selected");
                }
                for (Node n : piloteCardsPane.getChildren()) {
                    VBox c = (VBox) n;
                    Pilote p = pilotesFromCard(c);
                    if (p != null && selectedPilotes.contains(p)) {
                        c.getStyleClass().add("selected");
                    } else {
                        c.getStyleClass().remove("selected");
                    }
                }
                nextBtn3.setDisable(selectedPilotes.size() != 2);
                updateSelectedPilotesPane();
            });
        }
        return card;
    }
    // Helper to get Pilote from card (if needed)
    private Pilote pilotesFromCard(VBox card) {
        // Not implemented: you may want to store a reference in the card's properties if needed
        return null;
    }

    @FXML
    private void goToStep4(ActionEvent e) {
        if (selectedPilotes.size() != 2) return;
        vol.setPilote(selectedPilotes.get(0));
        vol.setPilote2(selectedPilotes.get(1));
        showStep(4);
    }

    private void loadPersonnelCards() throws SQLException {
        if (personnelCardsPane == null) return;
        personnelCardsPane.getChildren().clear();
        List<Personnel> personnels = personnelDAO.findAll();
        selectedPersonnel.clear();
        for (Personnel p : personnels) {
            boolean dispo = isAvailable(p.getBusyPeriods(), vol.getDateDepart(), vol.getDateArrivee());
            VBox card = createPersonnelCard(p, dispo);
            personnelCardsPane.getChildren().add(card);
        }
        nextBtn4.setDisable(true);
    }

    private VBox createPersonnelCard(Personnel p, boolean enabled) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card");
        if (!enabled) card.getStyleClass().add("card-disabled");
        // DEBUG: print style classes
        System.out.println("Personnel card style classes: " + card.getStyleClass());

        ImageView img;
        String imagePath = p.getImage();
        if (imagePath != null && !imagePath.isEmpty()) {
            Image image = null;
            try {
                if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.startsWith("file:")) {
                    image = new Image(imagePath, true);
                } else if (imagePath.matches("[A-Za-z]:.*") || imagePath.startsWith("/")) { // local absolute path
                    image = new Image("file:" + imagePath, true);
                } else {
                    // Try as resource
                    java.net.URL url = getClass().getResource("/com/example/tunisair/images/" + imagePath);
                    if (url != null) image = new Image(url.toExternalForm(), true);
                }
            } catch (Exception e) {
                image = null;
            }
            if (image == null || image.isError()) {
                image = resolveImage(null, "/user-avatar.webp");
            }
            img = new ImageView(image);
        } else {
            img = new ImageView(resolveImage(null, "/user-avatar.webp"));
        }
        img.setFitHeight(60); img.setPreserveRatio(true);
        img.getStyleClass().add("icon");
        Tooltip.install(img, new Tooltip("Personnel: " + p.getNom() + " " + p.getPrenom()));
        Label nom = new Label(p.getNom() + " " + p.getPrenom());
        nom.getStyleClass().add("name-label");
        Label type = new Label(p.getType());
        type.getStyleClass().add("role-label");
        Label status = new Label();
        status.getStyleClass().add("status-label");
        Tooltip.install(card, new Tooltip(enabled ? "Sélectionner ce membre d'équipage" : "Indisponible pour ce créneau"));
        if (enabled) {
            status.setText("Disponible");
        } else {
            Optional<Pair<LocalDateTime, LocalDateTime>> nextBusy = p.getBusyPeriods().stream()
                .filter(bp -> bp.getValue().isAfter(vol.getDateDepart()))
                .min(Comparator.comparing(Pair::getValue));
            if (nextBusy.isPresent()) {
                status.setText("Occupé jusqu'au " + nextBusy.get().getValue().toLocalDate().toString());
                status.getStyleClass().add("busy");
            } else {
                status.setText("Indisponible");
                status.getStyleClass().add("unavailable");
            }
        }
        card.getChildren().addAll(img, nom, type, status);
        if (enabled) {
            card.setOnMouseClicked(ev -> {
                if (selectedPersonnel.contains(p)) {
                    selectedPersonnel.remove(p);
                    card.getStyleClass().remove("selected");
                } else {
                    selectedPersonnel.add(p);
                    card.getStyleClass().add("selected");
                }
                for (Node n : personnelCardsPane.getChildren()) {
                    VBox c = (VBox) n;
                    Personnel per = personnelFromCard(c);
                    if (per != null && selectedPersonnel.contains(per)) {
                        c.getStyleClass().add("selected");
                    } else {
                        c.getStyleClass().remove("selected");
                    }
                }
                nextBtn4.setDisable(selectedPersonnel.isEmpty());
                updateSelectedPersonnelPane();
            });
        }
        return card;
    }
    // Helper to get Personnel from card (if needed)
    private Personnel personnelFromCard(VBox card) {
        // Not implemented: you may want to store a reference in the card's properties if needed
        return null;
    }

    @FXML
    private void goToStep5(ActionEvent e) {
        long stewards = selectedPersonnel.stream().filter(x -> "STEWARD".equalsIgnoreCase(x.getType())).count();
        long hotesses = selectedPersonnel.stream().filter(x -> "HOTESSE".equalsIgnoreCase(x.getType())).count();
        if (stewards < 2 || hotesses < 2) return;
        Equipage equipage = new Equipage();
        equipage.setPersonnel(new ArrayList<>(selectedPersonnel));
        vol.setEquipage(equipage);
        showStep(5);
    }

    private void loadRecap() {
        if (recapBox == null) return;
        recapBox.getChildren().clear();
        recapBox.getChildren().addAll(
            new Label("Code: " + (vol.getCode() != null ? vol.getCode() : "(auto)")),
            new Label("Origine: " + vol.getOrigine()),
            new Label("Destination: " + vol.getDestination()),
            new Label("Départ: " + vol.getDateDepart()),
            new Label("Arrivée: " + vol.getDateArrivee()),
            new Label("Avion: " + (vol.getAvion() != null ? vol.getAvion().getImmatriculation() : "")),
            new Label("Pilotes: " + vol.getPilote().getNom() + ", " + vol.getPilote2().getNom()),
            new Label("Équipage: " + selectedPersonnel.size() + " membres")
        );
    }

    @FXML
    private void saveVol(ActionEvent e) {
        try {
            volDAO.create(vol);
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Vol enregistré avec succès !", ButtonType.OK);
            alert.showAndWait();
            showStep(1);
        } catch (Exception ex) {
            ex.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Erreur lors de l'enregistrement du vol.", ButtonType.OK);
            alert.showAndWait();
        }
    }

    // Helpers
    private boolean isAvailable(List<Pair<LocalDateTime,LocalDateTime>> busyPeriods, LocalDateTime start, LocalDateTime end) {
        for (Pair<LocalDateTime,LocalDateTime> p : busyPeriods) {
            if (!(end.isBefore(p.getKey()) || start.isAfter(p.getValue()))) {
                return false;
            }
        }
        return true;
    }
    // Helper to resolve image path for local resources or fallback
    private Image resolveImage(String imagePath, String fallback) {
        if (imagePath != null && !imagePath.isEmpty()) {
            if (imagePath.startsWith("http") || imagePath.startsWith("file:")) {
                return new Image(imagePath);
            } else {
                String[] tryNames = {imagePath, imagePath.replace("status-", "statut_"), imagePath.replace("statut_", "status-")};
                for (String name : tryNames) {
                    try {
                        java.net.URL url = getClass().getResource("/com/example/tunisair/images/" + name);
                        if (url != null) return new Image(url.toExternalForm());
                    } catch (Exception e) { /* ignore */ }
                }
            }
        }
        try {
            String fb = fallback.startsWith("/") ? fallback.substring(1) : fallback;
            java.net.URL url = getClass().getResource("/com/example/tunisair/images/" + fb);
            if (url != null) return new Image(url.toExternalForm());
        } catch (Exception e) { /* ignore */ }
        // fallback to a generic avatar if all else fails
        java.net.URL url = getClass().getResource("/com/example/tunisair/images/user-avatar.webp");
        if (url != null) return new Image(url.toExternalForm());
        return new Image("https://ui-avatars.com/api/?name=Avatar");
    }

    private void updateSelectedAvionPane() {
        if (selectedAvionPane == null) return;
        selectedAvionPane.getChildren().clear();
        if (selectedAvion != null) {
            selectedAvionPane.getChildren().add(createSelectedAvionCard(selectedAvion));
        }
    }
    private void updateSelectedPilotesPane() {
        if (selectedPilotesPane == null) return;
        selectedPilotesPane.getChildren().clear();
        for (Pilote p : selectedPilotes) {
            selectedPilotesPane.getChildren().add(createSelectedPiloteCard(p));
        }
    }
    private void updateSelectedPersonnelPane() {
        if (selectedPersonnelPane == null) return;
        selectedPersonnelPane.getChildren().clear();
        for (Personnel p : selectedPersonnel) {
            selectedPersonnelPane.getChildren().add(createSelectedPersonnelCard(p));
        }
    }
    private Node createSelectedAvionCard(Avion avion) {
        HBox card = new HBox(8);
        card.getStyleClass().add("selected-mini-card");
        ImageView img = new ImageView(resolveImage(avion.getImage(), "/user-avatar.webp"));
        img.setFitHeight(32); img.setFitWidth(32); img.setPreserveRatio(true);
        Label label = new Label(avion.getImmatriculation() + " (" + avion.getModele() + ")");
        label.getStyleClass().add("mini-label");
        card.getChildren().addAll(img, label);
        return card;
    }
    private Node createSelectedPiloteCard(Pilote p) {
        HBox card = new HBox(8);
        card.getStyleClass().add("selected-mini-card");
        ImageView img = new ImageView(resolveImage(p.getImage(), "/user-avatar.webp"));
        img.setFitHeight(32); img.setFitWidth(32); img.setPreserveRatio(true);
        Label label = new Label(p.getNom() + " " + p.getPrenom());
        label.getStyleClass().add("mini-label");
        card.getChildren().addAll(img, label);
        return card;
    }
    private Node createSelectedPersonnelCard(Personnel p) {
        HBox card = new HBox(8);
        card.getStyleClass().add("selected-mini-card");
        ImageView img = new ImageView(resolveImage(p.getImage(), "/user-avatar.webp"));
        img.setFitHeight(32); img.setFitWidth(32); img.setPreserveRatio(true);
        Label label = new Label(p.getNom() + " " + p.getPrenom() + " (" + p.getType() + ")");
        label.getStyleClass().add("mini-label");
        card.getChildren().addAll(img, label);
        return card;
    }
}

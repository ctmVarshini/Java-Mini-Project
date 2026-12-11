package com.hostel.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hostel.MainApp;
import com.hostel.model.*;
import com.hostel.util.ApiClient;
import com.hostel.util.SessionManager;
import com.hostel.util.TaskRunner;
import com.hostel.util.NotificationCenter;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.util.Duration;
import javafx.stage.FileChooser;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import java.io.ByteArrayOutputStream;
import java.util.Map;
import java.io.File;
import java.nio.file.Files;
import java.util.Base64;

import java.time.LocalDate;
import java.util.List;

public class StudentDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button notificationBellButton;
    @FXML private Label notificationUnreadBadge;
    private NotificationCenter notificationCenter;
    @FXML private TableView<Emergency> emergencyHistoryTable;
    @FXML private TableColumn<Emergency, String> emergencyTypeCol, emergencyDescriptionCol, emergencyLocationCol, emergencyStatusCol, emergencyCreatedCol;
    private Timeline emergencyRefreshTimer;
    @FXML private TextField lfItemNameField, lfLocationField, lfContactField, lfClaimReportIdField;
    @FXML private TextArea lfDescriptionArea, lfClaimDescriptionArea;
    @FXML private ComboBox<String> lfReportTypeCombo, lfCategoryCombo;
    @FXML private DatePicker lfReportDatePicker;
    @FXML private Label lfPhotoLabel;
    @FXML private TableView<LostAndFound> myLostAndFoundTable;
    @FXML private TableColumn<LostAndFound, String> myLfIdCol, myLfItemCol, myLfTypeCol, myLfLocationCol, myLfStatusCol, myLfDateCol;
    private File lostAndFoundPhoto;
    @FXML private Label roomInfoLabel;
    @FXML private ListView<String> roommatesListView;
    @FXML private Label pendingOutpassLabel, openTicketLabel, pendingSwapLabel;

    @FXML private ComboBox<String> swapBlockCombo, swapRoomCombo, swapBedCombo;
    @FXML private TextField swapReasonField;
    @FXML private TableView<RoomSwapRequest> swapTable;
    @FXML private TableColumn<RoomSwapRequest, String> swFromCol, swToCol, swReasonCol, swStatusCol;
    private List<Room> allRooms = List.of();

    @FXML private ComboBox<String> outpassTypeCombo;
    @FXML private TextField outpassDestField, outpassReasonField;
    @FXML private DatePicker outpassFromPicker, outpassToPicker;
    @FXML private TableView<Outpass> outpassTable;
    @FXML private TableColumn<Outpass, String> opTypeCol, opDestCol, opFromCol, opToCol, opReasonCol, opStatusCol;
    @FXML private ImageView outpassQrImage;
    @FXML private Label outpassDetailsLabel;

    @FXML private ComboBox<String> ticketCategoryCombo;
    @FXML private TextField ticketTitleField, ticketDescField;
    @FXML private TableView<Ticket> ticketTable;
    @FXML private TableColumn<Ticket, String> tkCategoryCol, tkTitleCol, tkDescCol, tkStatusCol, tkAssignedCol;

    @FXML
    public void initialize() {
        User user = SessionManager.getCurrentUser();
        welcomeLabel.setText(user.getName() + " (" + user.getUserId() + ") - " + user.getRole());
        notificationCenter = new NotificationCenter(notificationBellButton, notificationUnreadBadge);
        emergencyRefreshTimer = new Timeline(new KeyFrame(Duration.seconds(15), event -> refreshEmergencies()));
        emergencyRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        emergencyRefreshTimer.play();

        outpassTypeCombo.setItems(FXCollections.observableArrayList("NIGHT_OUT", "WEEKEND", "HOME"));
        ticketCategoryCombo.setItems(FXCollections.observableArrayList("PLUMBING", "ELECTRICAL", "WIFI", "CLEANLINESS"));
        lfReportTypeCombo.setItems(FXCollections.observableArrayList("LOST", "FOUND"));
        lfReportTypeCombo.setValue("LOST");
        var itemCategories = FXCollections.observableArrayList("ELECTRONICS", "DOCUMENTS", "CLOTHING", "KEYS", "ACCESSORIES", "ID_CARD", "OTHER");
        lfCategoryCombo.setItems(itemCategories);
        lfReportTypeCombo.setOnAction(event -> lfContactField.setDisable("FOUND".equals(lfReportTypeCombo.getValue())));
        lfContactField.setDisable(false);

        swapBlockCombo.setOnAction(e -> updateRoomChoices());
        swapRoomCombo.setOnAction(e -> updateBedChoices());

        setupTables();
        refreshAll();
    }

    private void setupTables() {
        opTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        opDestCol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        opFromCol.setCellValueFactory(new PropertyValueFactory<>("fromDate"));
        opToCol.setCellValueFactory(new PropertyValueFactory<>("toDate"));
        opReasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        opStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        outpassTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, pass) -> showOutpass(pass));

        tkCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        tkTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        tkDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        tkStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        tkAssignedCol.setCellValueFactory(new PropertyValueFactory<>("assignedTo"));

        swFromCol.setCellValueFactory(new PropertyValueFactory<>("fromLocation"));
        swToCol.setCellValueFactory(new PropertyValueFactory<>("toLocation"));
        swReasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        swStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        emergencyTypeCol.setCellValueFactory(new PropertyValueFactory<>("emergencyType"));
        emergencyDescriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        emergencyLocationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        emergencyStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        emergencyCreatedCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        myLfIdCol.setCellValueFactory(new PropertyValueFactory<>("reportId"));
        myLfItemCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        myLfTypeCol.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        myLfLocationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        myLfStatusCol.setCellValueFactory(new PropertyValueFactory<>("statusSummary"));
        myLfDateCol.setCellValueFactory(new PropertyValueFactory<>("displayCreatedAt"));

    }

    private void showOutpass(Outpass pass) {
        outpassQrImage.setImage(null);
        if (pass == null) { outpassDetailsLabel.setText("Select an outpass to view its details and QR code."); return; }
        User student = pass.getStudent();
        outpassDetailsLabel.setText("Student: " + (student == null ? SessionManager.getCurrentUser().getName() : student.getName())
                + "   USN: " + (student == null ? SessionManager.getCurrentUser().getUserId() : student.getUserId())
                + "\nDeparture: " + pass.getFromDate() + "   Return: " + pass.getToDate()
                + "\nReason: " + pass.getReason() + "\nApproval status: " + pass.getStatus());
        if (!"APPROVED".equals(pass.getStatus())) return;
        TaskRunner.run(() -> ApiClient.get("/outpasses/mine/" + pass.get_id() + "/qr", Map.class), data -> {
            try {
                String token = String.valueOf(data.get("token"));
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                MatrixToImageWriter.writeToStream(new MultiFormatWriter().encode(token, BarcodeFormat.QR_CODE, 240, 240), "PNG", bytes);
                outpassQrImage.setImage(new Image(new java.io.ByteArrayInputStream(bytes.toByteArray())));
                outpassDetailsLabel.setText(outpassDetailsLabel.getText() + "\nQR valid until: " + data.get("expiresAt")
                        + (Boolean.TRUE.equals(data.get("used")) ? "\nThis pass has been used." : ""));
            } catch (Exception e) { TaskRunner.showError("QR Code", "Could not render the outpass QR code."); }
        }, error -> outpassDetailsLabel.setText(outpassDetailsLabel.getText() + "\nQR unavailable: " + error.getMessage()));
    }

    @FXML
    public void refreshAll() {
        TaskRunner.run(() -> ApiClient.get("/users/me", User.class), user -> {
            String roomText = user.getBlock() != null
                    ? String.format("Block %s | Room %s | Bed %s", user.getBlock(), user.getRoomNumber(), user.getBedNumber())
                    : "No room assigned yet.";
            roomInfoLabel.setText(roomText);
            roommatesListView.setItems(FXCollections.observableArrayList(
                    user.getRoommates() == null ? List.of() : user.getRoommates().stream()
                            .map(m -> m.getName() + " (" + m.getUserId() + ") - Bed " + m.getBedNumber())
                            .toList()
            ));
        });
        refreshEmergencies();
        loadMyLostAndFound();

        TaskRunner.run(() -> ApiClient.getList("/outpasses", new TypeReference<List<Outpass>>() {}),
                list -> {
                    outpassTable.setItems(FXCollections.observableArrayList(list));
                    Outpass passToShow = list.stream()
                            .filter(o -> "APPROVED".equals(o.getStatus()))
                            .findFirst()
                            .orElse(list.isEmpty() ? null : list.getFirst());
                    if (passToShow != null) outpassTable.getSelectionModel().select(passToShow);
                    pendingOutpassLabel.setText(String.valueOf(list.stream()
                            .filter(o -> "PENDING".equals(o.getStatus())).count()));
                });

        TaskRunner.run(() -> ApiClient.getList("/tickets", new TypeReference<List<Ticket>>() {}),
                list -> {
                    ticketTable.setItems(FXCollections.observableArrayList(list));
                    openTicketLabel.setText(String.valueOf(list.stream()
                            .filter(t -> !"RESOLVED".equals(t.getStatus()) && !"CLOSED".equals(t.getStatus())).count()));
                });

        TaskRunner.run(() -> ApiClient.getList("/room-swap-requests", new TypeReference<List<RoomSwapRequest>>() {}),
                list -> {
                    swapTable.setItems(FXCollections.observableArrayList(list));
                    pendingSwapLabel.setText(String.valueOf(list.stream()
                            .filter(r -> "PENDING".equals(r.getStatus())).count()));
                });

        TaskRunner.run(() -> ApiClient.getList("/rooms", new TypeReference<List<Room>>() {}),
                list -> {
                    allRooms = list;
                    swapBlockCombo.setItems(FXCollections.observableArrayList(
                            list.stream().map(Room::getBlock).distinct().sorted().toList()));
            updateRoomChoices();
                });

    }

    private void refreshEmergencies() {
        TaskRunner.run(() -> ApiClient.getList("/emergencies", new TypeReference<List<Emergency>>() {}),
                list -> emergencyHistoryTable.setItems(FXCollections.observableArrayList(list)));
    }

    @FXML
    private void loadMyLostAndFound() {
        TaskRunner.run(() -> ApiClient.getList("/lost-and-found?mine=true", new TypeReference<List<LostAndFound>>() {}),
                reports -> myLostAndFoundTable.setItems(FXCollections.observableArrayList(reports)));
    }

    @FXML
    private void chooseLostAndFoundPhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose Item Photograph");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images (JPEG, PNG, WebP)", "*.jpg", "*.jpeg", "*.png", "*.webp"));
        lostAndFoundPhoto = chooser.showOpenDialog(lfItemNameField.getScene().getWindow());
        lfPhotoLabel.setText(lostAndFoundPhoto == null ? "No photograph selected" : lostAndFoundPhoto.getName());
    }

    @FXML
    private void submitLostAndFoundReport() {
        String itemName = lfItemNameField.getText().trim();
        String type = lfReportTypeCombo.getValue();
        String category = lfCategoryCombo.getValue();
        String description = lfDescriptionArea.getText().trim();
        String location = lfLocationField.getText().trim();
        String contact = lfContactField.getText().trim();
        LocalDate reportDate = lfReportDatePicker.getValue();
        if (type == null || category == null || itemName.isEmpty() || description.isEmpty() || location.isEmpty() || reportDate == null) {
            TaskRunner.showError("Validation", "Complete the type, category, item name, description, location, and date fields.");
            return;
        }
        if (itemName.length() > 120 || description.length() > 1000 || location.length() > 200 || contact.length() > 160) {
            TaskRunner.showError("Validation", "Item name, description, location, or contact information exceeds its allowed length.");
            return;
        }
        if (reportDate.isAfter(LocalDate.now())) {
            TaskRunner.showError("Validation", "Date lost or found cannot be in the future.");
            return;
        }
        if ("LOST".equals(type) && contact.isEmpty()) {
            TaskRunner.showError("Validation", "Contact information is required for a lost item report.");
            return;
        }
        File photo = lostAndFoundPhoto;
        TaskRunner.run(() -> {
            String imageUrl = "";
            if (photo != null) {
                long size = Files.size(photo.toPath());
                if (size > 4L * 1024 * 1024) throw new IllegalArgumentException("Photograph must be smaller than 4 MB.");
                String lower = photo.getName().toLowerCase();
                String contentType = lower.endsWith(".png") ? "image/png" : lower.endsWith(".webp") ? "image/webp" : "image/jpeg";
                String encoded = Base64.getEncoder().encodeToString(Files.readAllBytes(photo.toPath()));
                Map<?, ?> upload = ApiClient.post("/lost-and-found/upload", Map.of("contentType", contentType, "contentBase64", encoded), Map.class);
                imageUrl = String.valueOf(upload.get("imageUrl"));
            }
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("itemName", itemName);
            data.put("category", category);
            data.put("description", description);
            data.put("reportType", type);
            data.put("location", location);
            data.put("reportDate", reportDate.toString());
            data.put("contactInfo", contact);
            data.put("imageUrl", imageUrl);
            return ApiClient.post("/lost-and-found", data, LostAndFound.class);
        }, report -> {
            TaskRunner.showInfo("Report submitted", "Your report is pending hostel staff review. Report ID: " + report.get_id());
            lfItemNameField.clear(); lfDescriptionArea.clear(); lfLocationField.clear(); lfContactField.clear();
            lfReportDatePicker.setValue(null); lfCategoryCombo.setValue(null); lostAndFoundPhoto = null;
            lfPhotoLabel.setText("No photograph selected");
            loadMyLostAndFound();
            if (notificationCenter != null) notificationCenter.refreshCount();
        });
    }

    @FXML private void viewSelectedMyLostAndFound() { showLostAndFoundDetails(myLostAndFoundTable.getSelectionModel().getSelectedItem()); }

    private void showLostAndFoundDetails(LostAndFound selected) {
        if (selected == null) { TaskRunner.showError("Selection", "Select an item report first."); return; }
        TaskRunner.run(() -> ApiClient.get("/lost-and-found/" + selected.get_id(), LostAndFound.class), report -> {
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Lost & Found Details");
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            Label details = new Label("Report: " + report.getReportIdShort()
                    + "\nItem: " + report.getItemName() + " (" + report.getReportType() + ")"
                    + "\nCategory: " + report.getCategory()
                    + "\nDescription: " + report.getDescription()
                    + "\nLocation: " + report.getLocation()
                    + "\nDate lost/found: " + report.getReportDate()
                    + "\nStatus: " + report.getStatusSummary()
                    + (report.getContactInfo() == null || report.getContactInfo().isBlank() ? "" : "\nContact: " + report.getContactInfo()));
            details.setWrapText(true);
            VBox content = new VBox(10, details);
            if (report.getImageUrl() != null && !report.getImageUrl().isBlank()) {
                ImageView photo = new ImageView(new Image("http://localhost:5000" + report.getImageUrl(), true));
                photo.setFitWidth(360); photo.setFitHeight(240); photo.setPreserveRatio(true);
                content.getChildren().add(photo);
            }
            content.setPadding(new Insets(10));
            dialog.getDialogPane().setContent(content);
            dialog.showAndWait();
        });
    }

    @FXML
    private void submitLostAndFoundClaim() {
        String reportId = lfClaimReportIdField.getText().trim();
        String claim = lfClaimDescriptionArea.getText().trim();
        if (reportId.isEmpty() || claim.isEmpty() || claim.length() > 500) {
            TaskRunner.showError("Validation", "Enter the found item report ID and ownership details (maximum 500 characters).");
            return;
        }
        TaskRunner.run(() -> ApiClient.post("/lost-and-found/" + reportId + "/claim",
                Map.of("claimDescription", claim), Map.class), result -> {
                TaskRunner.showInfo("Claim submitted", String.valueOf(result.get("message")));
                lfClaimReportIdField.clear(); lfClaimDescriptionArea.clear();
                loadMyLostAndFound();
                if (notificationCenter != null) notificationCenter.refreshCount();
        });
    }

    @FXML
    private void openEmergencyDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Student SOS");
        dialog.setHeaderText("In-app hostel emergency alert");
        ButtonType submit = new ButtonType("Send SOS", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(submit, ButtonType.CANCEL);

        ComboBox<String> category = new ComboBox<>(FXCollections.observableArrayList(
                "Medical Emergency", "Fire Emergency", "Security Emergency", "Other Emergency"));
        category.getSelectionModel().selectFirst();
        TextArea description = new TextArea();
        description.setPromptText("Briefly describe what happened");
        description.setWrapText(true);
        description.setPrefRowCount(4);
        TextField location = new TextField();
        location.setPromptText("Location or landmark (optional)");
        Label note = new Label("This alerts hostel wardens and administrators inside the app. It does not contact external emergency services.");
        note.setWrapText(true);
        VBox form = new VBox(9, new Label("Emergency category"), category, new Label("Description"), description,
                new Label("Location (optional)"), location, note);
        form.setPadding(new Insets(8));
        dialog.getDialogPane().setContent(form);
        dialog.showAndWait().filter(submit::equals).ifPresent(choice -> {
            if (description.getText().isBlank()) {
                TaskRunner.showError("Validation", "Enter a short description of the emergency.");
                return;
            }
            String type = switch (category.getValue()) {
                case "Medical Emergency" -> "MEDICAL";
                case "Fire Emergency" -> "FIRE";
                case "Security Emergency" -> "SECURITY";
                default -> "OTHER";
            };
            TaskRunner.run(() -> ApiClient.post("/emergencies", Map.of(
                    "emergencyType", type,
                    "description", description.getText().trim(),
                    "location", location.getText().trim()), Emergency.class),
                    emergency -> {
                        TaskRunner.showInfo("SOS submitted", "Your " + emergency.getEmergencyType().toLowerCase()
                                + " alert was sent to hostel staff. Current status: " + emergency.getStatus() + ".");
                        refreshEmergencies();
                        if (notificationCenter != null) notificationCenter.refreshCount();
                    });
        });
    }

    private void updateRoomChoices() {
        String block = swapBlockCombo.getValue();
        swapRoomCombo.getItems().clear();
        swapBedCombo.getItems().clear();
        swapRoomCombo.getSelectionModel().clearSelection();
        swapBedCombo.getSelectionModel().clearSelection();
        if (block == null) return;
        swapRoomCombo.setItems(FXCollections.observableArrayList(
                allRooms.stream().filter(r -> block.equals(r.getBlock()))
                        .map(Room::getRoomNumber).distinct().sorted().toList()));
    }

    private void updateBedChoices() {
        String block = swapBlockCombo.getValue();
        String room = swapRoomCombo.getValue();
        swapBedCombo.getItems().clear();
        swapBedCombo.getSelectionModel().clearSelection();
        if (block == null || room == null) return;
        swapBedCombo.setItems(FXCollections.observableArrayList(
                allRooms.stream().filter(r -> block.equals(r.getBlock()) && room.equals(r.getRoomNumber()))
                        .flatMap(r -> r.getBeds().stream()).filter(b -> !b.isOccupied())
                        .map(Bed::getBedNumber).sorted().toList()));
    }

    @FXML
    private void handleRoomSwap() {
        String block = swapBlockCombo.getValue();
        String room = swapRoomCombo.getValue();
        String bed = swapBedCombo.getValue();
        String reason = swapReasonField.getText().trim();
        if (block == null || room == null || bed == null || reason.isEmpty()) {
            TaskRunner.showError("Validation", "Select target block, room, bed, and enter a reason.");
            return;
        }
        TaskRunner.run(() -> ApiClient.post("/room-swap-requests", Map.of(
                "targetBlock", block, "targetRoomNumber", room,
                "targetBedNumber", bed, "reason", reason), RoomSwapRequest.class),
                res -> {
                    TaskRunner.showInfo("Success", "Room swap request submitted.");
                    swapReasonField.clear();
                    refreshAll();
                });
    }

    @FXML
    private void handleCreateOutpass() {
        String type = outpassTypeCombo.getValue();
        String destination = outpassDestField.getText().trim();
        LocalDate from = outpassFromPicker.getValue();
        LocalDate to = outpassToPicker.getValue();
        String reason = outpassReasonField.getText().trim();
        if (type == null || destination.isEmpty() || from == null || to == null || reason.isEmpty()) {
            TaskRunner.showError("Validation", "Fill in every outpass field and select both dates.");
            return;
        }
        if (from.isBefore(LocalDate.now()) || to.isBefore(from)) {
            TaskRunner.showError("Validation", "From date cannot be in the past and return date cannot precede it.");
            return;
        }
        TaskRunner.run(() -> ApiClient.post("/outpasses", Map.of(
                "type", type, "destination", destination, "fromDate", from.toString(),
                "toDate", to.toString(), "reason", reason), Outpass.class),
                res -> {
                    TaskRunner.showInfo("Success", "Outpass request submitted.");
                    outpassDestField.clear();
                    outpassFromPicker.setValue(null);
                    outpassToPicker.setValue(null);
                    outpassReasonField.clear();
                    refreshAll();
                });
    }

    @FXML
    private void handleCreateTicket() {
        String category = ticketCategoryCombo.getValue();
        String title = ticketTitleField.getText().trim();
        String description = ticketDescField.getText().trim();
        if (category == null || title.isEmpty() || description.isEmpty()) {
            TaskRunner.showError("Validation", "Category, title, and description are required.");
            return;
        }
        TaskRunner.run(() -> ApiClient.post("/tickets", Map.of(
                "category", category, "title", title, "description", description), Ticket.class),
                res -> {
                    TaskRunner.showInfo("Success", "Maintenance ticket created.");
                    ticketTitleField.clear();
                    ticketDescField.clear();
                    refreshAll();
                });
    }

    @FXML
    private void handleLogout() throws Exception {
        if (notificationCenter != null) notificationCenter.stop();
        if (emergencyRefreshTimer != null) emergencyRefreshTimer.stop();
        SessionManager.clear();
        MainApp.setScene("/com/hostel/fxml/login.fxml", 480, 520);
    }
}

package com.hostel.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hostel.MainApp;
import com.hostel.model.*;
import com.hostel.util.ApiClient;
import com.hostel.util.SessionManager;
import com.hostel.util.TaskRunner;
import com.hostel.util.NotificationCenter;
import javafx.collections.FXCollections;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.chart.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class WardenDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private TabPane dashboardTabPane;
    @FXML private Tab adminAnnouncementsTab;
    @FXML private TextField announcementTitleField;
    @FXML private TextArea announcementMessageArea;
    @FXML private TableView<Notification> announcementTable;
    @FXML private TableColumn<Notification, String> announcementTitleCol, announcementMessageCol, announcementCreatedCol;
    @FXML private TableColumn<Notification, Integer> announcementRecipientsCol, announcementUnreadCol;
    @FXML private TableView<Emergency> emergencyTable;
    @FXML private TableColumn<Emergency, String> emergencyStudentCol, emergencyUsnCol, emergencyRoomCol;
    @FXML private TableColumn<Emergency, String> emergencyTypeCol, emergencyDescriptionCol, emergencyLocationCol;
    @FXML private TableColumn<Emergency, String> emergencyTimeCol, emergencyStatusCol;
    @FXML private TableView<LostAndFound> lostAndFoundTable;
    @FXML private TableColumn<LostAndFound, String> lostFoundIdCol, lostFoundItemCol, lostFoundTypeCol, lostFoundCategoryCol;
    @FXML private TableColumn<LostAndFound, String> lostFoundReporterCol, lostFoundLocationCol, lostFoundDateCol, lostFoundStatusCol, lostFoundActionsCol;
    @FXML private Button notificationBellButton;
    @FXML private Label notificationUnreadBadge;
    private NotificationCenter notificationCenter;
    @FXML private Label statStudents, statRooms, statOccupiedBeds, statAvailableBeds;
    @FXML private Label statPendingOutpasses, statApprovedOutpasses, statOpenComplaints, statResolvedComplaints;
    @FXML private Label statCheckIns, statCheckOuts, statEmergencies, statLostFound, dashboardUpdatedAt;
    @FXML private PieChart bedOccupancyChart;
    @FXML private BarChart<String, Number> monthlyComplaintsChart, monthlyOutpassesChart, complaintStatusChart;
    @FXML private CategoryAxis complaintsMonthAxis, outpassesMonthAxis, complaintStatusAxis;
    @FXML private NumberAxis complaintsCountAxis, outpassesCountAxis, complaintStatusCountAxis;
    private Timeline dashboardRefreshTimer;
    @FXML private Button adminRemoveAllocationButton, adminEditSwapButton, adminDeleteSwapButton;
    @FXML private Button adminEditOutpassButton, adminDeleteOutpassButton;
    @FXML private Button adminEditAttendanceButton, adminDeleteAttendanceButton;
    @FXML private Button adminEditRollCallButton, adminDeleteRollCallButton;
    @FXML private Button adminEditTicketButton, adminDeleteTicketButton;
    @FXML private Button adminEditVisitorButton, adminDeleteVisitorButton;
    @FXML private Button adminEditAssetButton, adminDeleteAssetButton;
    private boolean isAdmin;

    @FXML private TextField allocStudentIdField, allocBlockField, allocRoomField, allocBedField;
    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> rmBlockCol, rmNumberCol, rmOccCol, rmBedsCol;
    @FXML private TableColumn<Room, Integer> rmFloorCol;

    @FXML private TableView<RoomSwapRequest> swapTable;
    @FXML private TableColumn<RoomSwapRequest, String> swStudentCol, swFromCol, swToCol, swReasonCol, swStatusCol;

    @FXML private TableView<Outpass> outpassTable;
    @FXML private TableColumn<Outpass, String> opStudentCol, opTypeCol, opDestCol, opFromCol, opToCol, opReasonCol, opStatusCol;

    @FXML private TextField attStudentIdField, attGateField;
    @FXML private TextField qrScanField;
    @FXML private Label qrVerificationMessage;
    @FXML private ComboBox<String> attActionCombo;
    @FXML private CheckBox attLateCheck;
    @FXML private TableView<AttendanceLog> attendanceTable;
    @FXML private TableColumn<AttendanceLog, String> attStudentCol, attActionCol, attGateCol, attTimeCol, attLateCol;

    @FXML private ComboBox<String> tkFilterStatusCombo, tkUpdateStatusCombo;
    @FXML private TextField tkAssignField;
    @FXML private TableView<Ticket> ticketTable;
    @FXML private TableColumn<Ticket, String> tkStudentCol, tkCategoryCol, tkTitleCol, tkDescCol, tkStatusCol, tkAssignedCol;

    @FXML private Label lateAlertBanner;
    @FXML private TableView<Outpass> lateAlertTable;
    @FXML private TableColumn<Outpass, String> laStudentCol, laDestCol, laToCol, laStatusCol;

    @FXML private TextField rcStudentIdField;
    @FXML private ComboBox<String> rcStatusCombo;
    @FXML private TableView<RollCall> rollCallTable;
    @FXML private TableColumn<RollCall, String> rcStudentCol, rcDateCol, rcStatusCol;

    @FXML private TextField visNameField, visPhoneField, visStudentIdField, visPurposeField;
    @FXML private TableView<Visitor> visitorTable;
    @FXML private TableColumn<Visitor, String> visNameCol, visPhoneCol, visStudentCol, visPurposeCol, visEntryCol, visExitCol;

    @FXML private TextField astNameField, astBlockField, astRoomField, astQtyField;
    @FXML private ComboBox<String> astTypeCombo, astCondCombo;
    @FXML private TableView<Asset> assetTable;
    @FXML private TableColumn<Asset, String> astNameCol, astTypeCol, astLocCol, astCondCol;
    @FXML private TableColumn<Asset, Integer> astQtyCol;

    @FXML
    public void initialize() {
        User u = SessionManager.getCurrentUser();
        welcomeLabel.setText(u.getName() + " (" + u.getUserId() + ") - " + u.getRole());
        notificationCenter = new NotificationCenter(notificationBellButton, notificationUnreadBadge);
        isAdmin = "ADMIN".equals(u.getRole());
        if (!isAdmin) dashboardTabPane.getTabs().remove(adminAnnouncementsTab);
        else loadAnnouncements();
        configureAdminControls();

        attActionCombo.setItems(FXCollections.observableArrayList("EXIT", "ENTRY"));
        tkFilterStatusCombo.setItems(FXCollections.observableArrayList("ALL", "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"));
        tkFilterStatusCombo.setValue("ALL");
        tkUpdateStatusCombo.setItems(FXCollections.observableArrayList("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"));
        rcStatusCombo.setItems(FXCollections.observableArrayList("PRESENT", "ABSENT", "ON_OUTPASS"));
        astTypeCombo.setItems(FXCollections.observableArrayList("BED", "FAN", "AC", "STUDY_TABLE", "CHAIR", "CUPBOARD", "OTHER"));
        astCondCombo.setItems(FXCollections.observableArrayList("GOOD", "NEEDS_REPAIR", "DAMAGED"));

        setupTables();
        refreshAll();
        dashboardRefreshTimer = new Timeline(new KeyFrame(Duration.seconds(30), event -> {
            refreshDashboard();
            refreshEmergencies();
        }));
        dashboardRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        dashboardRefreshTimer.play();
    }

    private void configureAdminControls() {
        List<Button> controls = List.of(
                adminRemoveAllocationButton, adminEditSwapButton, adminDeleteSwapButton,
                adminEditOutpassButton, adminDeleteOutpassButton,
                adminEditAttendanceButton, adminDeleteAttendanceButton,
                adminEditRollCallButton, adminDeleteRollCallButton,
                adminEditTicketButton, adminDeleteTicketButton,
                adminEditVisitorButton, adminDeleteVisitorButton,
                adminEditAssetButton, adminDeleteAssetButton
        );
        controls.forEach(button -> {
            button.setVisible(isAdmin);
            button.setManaged(isAdmin);
        });
    }

    private void setupTables() {
        rmBlockCol.setCellValueFactory(new PropertyValueFactory<>("block"));
        rmNumberCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        rmFloorCol.setCellValueFactory(new PropertyValueFactory<>("floor"));
        rmOccCol.setCellValueFactory(new PropertyValueFactory<>("occupancySummary"));
        rmBedsCol.setCellValueFactory(new PropertyValueFactory<>("bedsDetail"));

        swStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        swFromCol.setCellValueFactory(new PropertyValueFactory<>("fromLocation"));
        swToCol.setCellValueFactory(new PropertyValueFactory<>("toLocation"));
        swReasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        swStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        opStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        opTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        opDestCol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        opFromCol.setCellValueFactory(new PropertyValueFactory<>("fromDate"));
        opToCol.setCellValueFactory(new PropertyValueFactory<>("toDate"));
        opReasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        opStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        attStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        attActionCol.setCellValueFactory(new PropertyValueFactory<>("action"));
        attGateCol.setCellValueFactory(new PropertyValueFactory<>("gate"));
        attTimeCol.setCellValueFactory(new PropertyValueFactory<>("displayTimestamp"));
        attLateCol.setCellValueFactory(new PropertyValueFactory<>("lateStatus"));

        tkStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        tkCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        tkTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        tkDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        tkStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        tkAssignedCol.setCellValueFactory(new PropertyValueFactory<>("assignedTo"));

        laStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        laDestCol.setCellValueFactory(new PropertyValueFactory<>("destination"));
        laToCol.setCellValueFactory(new PropertyValueFactory<>("toDate"));
        laStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        rcStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        rcDateCol.setCellValueFactory(new PropertyValueFactory<>("date"));
        rcStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        visNameCol.setCellValueFactory(new PropertyValueFactory<>("visitorName"));
        visPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        visStudentCol.setCellValueFactory(new PropertyValueFactory<>("visitingStudentId"));
        visPurposeCol.setCellValueFactory(new PropertyValueFactory<>("purpose"));
        visEntryCol.setCellValueFactory(new PropertyValueFactory<>("entryTime"));
        visExitCol.setCellValueFactory(new PropertyValueFactory<>("exitTime"));

        astNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        astTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        astLocCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        astQtyCol.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        astCondCol.setCellValueFactory(new PropertyValueFactory<>("condition"));
        announcementTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        announcementMessageCol.setCellValueFactory(new PropertyValueFactory<>("message"));
        announcementCreatedCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        announcementRecipientsCol.setCellValueFactory(new PropertyValueFactory<>("recipients"));
        announcementUnreadCol.setCellValueFactory(new PropertyValueFactory<>("unreadRecipients"));

        emergencyStudentCol.setCellValueFactory(new PropertyValueFactory<>("studentName"));
        emergencyUsnCol.setCellValueFactory(new PropertyValueFactory<>("studentUsn"));
        emergencyRoomCol.setCellValueFactory(new PropertyValueFactory<>("studentRoom"));
        emergencyTypeCol.setCellValueFactory(new PropertyValueFactory<>("emergencyType"));
        emergencyDescriptionCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        emergencyLocationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        emergencyTimeCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        emergencyStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        emergencyTable.setRowFactory(table -> new TableRow<>() {
            @Override protected void updateItem(Emergency item, boolean empty) {
                super.updateItem(item, empty);
                setStyle(!empty && item != null && ("ACTIVE".equals(item.getStatus()) || "ACKNOWLEDGED".equals(item.getStatus()))
                        ? "-fx-background-color: #fee2e2; -fx-font-weight: bold;" : "");
            }
        });
        lostFoundIdCol.setCellValueFactory(new PropertyValueFactory<>("reportIdShort"));
        lostFoundItemCol.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        lostFoundTypeCol.setCellValueFactory(new PropertyValueFactory<>("reportType"));
        lostFoundCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        lostFoundReporterCol.setCellValueFactory(new PropertyValueFactory<>("reportedByName"));
        lostFoundLocationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
        lostFoundDateCol.setCellValueFactory(new PropertyValueFactory<>("displayCreatedAt"));
        lostFoundStatusCol.setCellValueFactory(new PropertyValueFactory<>("statusSummary"));
        lostFoundActionsCol.setCellFactory(column -> new TableCell<>() {
            private final Button viewButton = new Button("View");
            { viewButton.setOnAction(event -> showLostAndFoundDetails(getTableRow().getItem())); }
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : viewButton);
            }
        });
    }

    @FXML
    private void loadAnnouncements() {
        if (!isAdmin || announcementTable == null) return;
        TaskRunner.run(() -> ApiClient.getList("/notifications/broadcasts", new TypeReference<List<Notification>>() {}),
                list -> announcementTable.setItems(FXCollections.observableArrayList(list)));
    }

    @FXML
    private void publishAnnouncement() {
        String title = announcementTitleField.getText() == null ? "" : announcementTitleField.getText().trim();
        String message = announcementMessageArea.getText() == null ? "" : announcementMessageArea.getText().trim();
        if (title.isEmpty() || message.isEmpty()) {
            TaskRunner.showError("Validation", "Enter both an announcement title and message.");
            return;
        }
        TaskRunner.run(() -> ApiClient.post("/notifications/broadcasts", Map.of("title", title, "message", message), Map.class), result -> {
            announcementTitleField.clear();
            announcementMessageArea.clear();
            TaskRunner.showInfo("Announcement sent", "Sent to " + result.get("recipients") + " students.");
            loadAnnouncements();
            if (notificationCenter != null) notificationCenter.refreshCount();
        });
    }

    @FXML
    private void editSelectedAnnouncement() {
        Notification selected = announcementTable.getSelectionModel().getSelectedItem();
        if (selected == null) { TaskRunner.showError("Selection", "Select an announcement to edit."); return; }
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Announcement");
        ButtonType save = new ButtonType("Save Changes", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        TextField title = new TextField(selected.getTitle());
        TextArea message = new TextArea(selected.getMessage());
        message.setPrefRowCount(5);
        VBox fields = new VBox(8, new Label("Title"), title, new Label("Message"), message);
        fields.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(fields);
        dialog.showAndWait().filter(save::equals).ifPresent(choice -> {
            if (title.getText().isBlank() || message.getText().isBlank()) {
                TaskRunner.showError("Validation", "Title and message cannot be empty.");
                return;
            }
            TaskRunner.run(() -> ApiClient.patch("/notifications/broadcasts/" + selected.getBroadcastId(),
                    Map.of("title", title.getText().trim(), "message", message.getText().trim()), Map.class),
                    result -> { TaskRunner.showInfo("Updated", String.valueOf(result.get("message"))); loadAnnouncements(); });
        });
    }

    @FXML
    private void deleteSelectedAnnouncement() {
        Notification selected = announcementTable.getSelectionModel().getSelectedItem();
        deleteSelected("announcement", selected, item -> "/notifications/broadcasts/" + item.getBroadcastId());
    }

    @FXML
    public void refreshAll() {
        TaskRunner.run(() -> ApiClient.getList("/rooms", new TypeReference<List<Room>>() {}),
                list -> roomTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/room-swap-requests", new TypeReference<List<RoomSwapRequest>>() {}),
                list -> swapTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/outpasses", new TypeReference<List<Outpass>>() {}),
                list -> outpassTable.setItems(FXCollections.observableArrayList(list)));

        refreshEmergencies();

        TaskRunner.run(() -> ApiClient.getList("/attendance/logs", new TypeReference<List<AttendanceLog>>() {}),
                list -> attendanceTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/outpasses/late-alerts", new TypeReference<List<Outpass>>() {}),
                list -> {
                    lateAlertTable.setItems(FXCollections.observableArrayList(list));
                    lateAlertBanner.setText("Late Return Alerts (" + list.size() + " overdue)");
                });

        TaskRunner.run(() -> ApiClient.getList("/attendance/roll-call", new TypeReference<List<RollCall>>() {}),
                list -> rollCallTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/visitors", new TypeReference<List<Visitor>>() {}),
                list -> visitorTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/assets", new TypeReference<List<Asset>>() {}),
                list -> assetTable.setItems(FXCollections.observableArrayList(list)));

        loadTickets();
        refreshDashboard();
    }

    private void refreshEmergencies() {
        TaskRunner.run(() -> ApiClient.getList("/emergencies", new TypeReference<List<Emergency>>() {}),
                list -> emergencyTable.setItems(FXCollections.observableArrayList(list)));
        loadLostAndFoundReports();
    }

    private void loadLostAndFoundReports() {
        TaskRunner.run(() -> ApiClient.getList("/lost-and-found", new TypeReference<List<LostAndFound>>() {}),
                list -> lostAndFoundTable.setItems(FXCollections.observableArrayList(list)));
    }

    @FXML private void approveLostAndFoundReport() { updateLostAndFound("decision", "APPROVED"); }
    @FXML private void rejectLostAndFoundReport() { updateLostAndFound("decision", "REJECTED"); }
    @FXML private void approveLostAndFoundClaim() { updateLostAndFound("claim-decision", "APPROVED"); }
    @FXML private void rejectLostAndFoundClaim() { updateLostAndFound("claim-decision", "REJECTED"); }

    private void updateLostAndFound(String operation, String decision) {
        LostAndFound selected = lostAndFoundTable.getSelectionModel().getSelectedItem();
        if (selected == null) { TaskRunner.showError("Selection", "Select a lost and found report first."); return; }
        TaskRunner.run(() -> ApiClient.patch("/lost-and-found/" + selected.get_id() + "/" + operation,
                Map.of("decision", decision), LostAndFound.class),
                report -> { TaskRunner.showInfo("Report updated", report.getItemName() + " is now " + report.getStatusSummary() + "."); refreshAll(); });
    }

    @FXML
    private void markLostAndFoundReturned() {
        LostAndFound selected = lostAndFoundTable.getSelectionModel().getSelectedItem();
        if (selected == null) { TaskRunner.showError("Selection", "Select a report first."); return; }
        TaskRunner.run(() -> ApiClient.patch("/lost-and-found/" + selected.get_id() + "/return", Map.of(), LostAndFound.class),
                report -> { TaskRunner.showInfo("Marked returned", report.getItemName() + " was marked returned."); refreshAll(); });
    }

    @FXML
    private void deleteLostAndFoundReport() {
        LostAndFound selected = lostAndFoundTable.getSelectionModel().getSelectedItem();
        deleteSelected("lost and found report", selected, item -> "/lost-and-found/" + item.get_id());
    }

    private void showLostAndFoundDetails(LostAndFound report) {
        if (report == null) return;
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Lost & Found Report Details");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        String claimedBy = report.getClaimedBy() == null ? "None" : report.getClaimedBy().getName() + " (" + report.getClaimedBy().getUserId() + ")";
        Label details = new Label("Report ID: " + report.get_id()
                + "\nItem: " + report.getItemName() + " (" + report.getReportType() + ")"
                + "\nCategory: " + report.getCategory()
                + "\nDescription: " + report.getDescription()
                + "\nLocation: " + report.getLocation()
                + "\nDate lost/found: " + report.getReportDate()
                + "\nReported by: " + report.getReportedByName()
                + "\nContact: " + report.getContactInfo()
                + "\nReport status: " + report.getStatus()
                + "\nClaim status: " + report.getClaimStatus()
                + "\nClaimed by: " + claimedBy
                + (report.getClaimDescription() == null || report.getClaimDescription().isBlank() ? "" : "\nClaim details: " + report.getClaimDescription()));
        details.setWrapText(true);
        VBox content = new VBox(10, details);
        if (report.getImageUrl() != null && !report.getImageUrl().isBlank()) {
            ImageView photo = new ImageView(new Image("http://localhost:5000" + report.getImageUrl(), true));
            photo.setFitWidth(420); photo.setFitHeight(280); photo.setPreserveRatio(true);
            content.getChildren().add(photo);
        }
        content.setPadding(new Insets(10));
        dialog.getDialogPane().setContent(content);
        dialog.showAndWait();
    }

    @FXML private void acknowledgeSelectedEmergency() { updateEmergencyStatus("ACKNOWLEDGED"); }
    @FXML private void resolveSelectedEmergency() { updateEmergencyStatus("RESOLVED"); }

    private void updateEmergencyStatus(String status) {
        Emergency selected = emergencyTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Select an emergency request first.");
            return;
        }
        TaskRunner.run(() -> ApiClient.patch("/emergencies/" + selected.get_id() + "/status",
                Map.of("status", status), Emergency.class),
                result -> {
                    TaskRunner.showInfo("Emergency updated", "Request status is now " + result.getStatus() + ".");
                    refreshAll();
                    if (notificationCenter != null) notificationCenter.refreshCount();
                });
    }

    @FXML
    private void refreshDashboard() {
        TaskRunner.run(() -> ApiClient.get("/dashboard/stats", Map.class), this::renderDashboard,
                error -> dashboardUpdatedAt.setText("Update failed: " + error.getMessage()));
    }

    private void renderDashboard(Map<?, ?> stats) {
        statStudents.setText(value(stats, "students"));
        statRooms.setText(value(stats, "rooms"));
        statOccupiedBeds.setText(value(stats, "occupiedBeds"));
        statAvailableBeds.setText(value(stats, "availableBeds"));
        statPendingOutpasses.setText(value(stats, "pendingOutpasses"));
        statApprovedOutpasses.setText(value(stats, "approvedOutpasses"));
        statOpenComplaints.setText(value(stats, "openComplaints"));
        statResolvedComplaints.setText(value(stats, "resolvedComplaints"));
        statCheckIns.setText(value(stats, "checkInsToday"));
        statCheckOuts.setText(value(stats, "checkOutsToday"));
        statEmergencies.setText(Boolean.TRUE.equals(stats.get("emergencyFeatureAvailable"))
                ? value(stats, "activeEmergencyRequests") : "Not configured");
        statLostFound.setText(Boolean.TRUE.equals(stats.get("lostAndFoundFeatureAvailable"))
                ? value(stats, "lostAndFound") : "Not implemented");

        Map<?, ?> charts = (Map<?, ?>) stats.get("charts");
        if (charts != null) {
            List<PieChart.Data> beds = new java.util.ArrayList<>();
            for (Object item : list(charts.get("bedOccupancy"))) {
                Map<?, ?> row = (Map<?, ?>) item;
                beds.add(new PieChart.Data(String.valueOf(row.get("name")), number(row.get("value"))));
            }
            bedOccupancyChart.setData(FXCollections.observableArrayList(beds));
            fillMonthlyChart(monthlyComplaintsChart, complaintsMonthAxis, complaintsCountAxis, list(charts.get("monthlyComplaints")), "Complaints");
            fillMonthlyChart(monthlyOutpassesChart, outpassesMonthAxis, outpassesCountAxis, list(charts.get("monthlyOutpasses")), "Outpasses");
            fillStatusChart(list(charts.get("complaintStatuses")));
        }
        dashboardUpdatedAt.setText("Updated " + String.valueOf(stats.get("generatedAt")) + " · refreshes every 30 seconds");
    }

    private void fillMonthlyChart(BarChart<String, Number> chart, CategoryAxis axis, NumberAxis countAxis, List<?> rows, String seriesName) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName(seriesName);
        for (Object item : rows) {
            Map<?, ?> row = (Map<?, ?>) item;
            series.getData().add(new XYChart.Data<>(String.valueOf(row.get("month")), number(row.get("count"))));
        }
        chart.setData(FXCollections.observableArrayList(series));
        countAxis.setForceZeroInRange(true);
        axis.setTickLabelRotation(-35);
    }

    private void fillStatusChart(List<?> rows) {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Complaints");
        for (Object item : rows) {
            Map<?, ?> row = (Map<?, ?>) item;
            series.getData().add(new XYChart.Data<>(String.valueOf(row.get("status")), number(row.get("count"))));
        }
        complaintStatusChart.setData(FXCollections.observableArrayList(series));
        complaintStatusCountAxis.setForceZeroInRange(true);
    }

    private static List<?> list(Object value) { return value instanceof List<?> items ? items : List.of(); }
    private static int number(Object value) { return value instanceof Number n ? n.intValue() : 0; }
    private static String value(Map<?, ?> values, String key) { return values.containsKey(key) ? String.valueOf(values.get(key)) : "0"; }

    @FXML
    public void loadTickets() {
        String status = tkFilterStatusCombo.getValue();
        String path = (status == null || "ALL".equals(status)) ? "/tickets" : "/tickets?status=" + status;
        TaskRunner.run(() -> ApiClient.getList(path, new TypeReference<List<Ticket>>() {}),
                list -> ticketTable.setItems(FXCollections.observableArrayList(list)));
    }

    @FXML
    private void handleAllocateBed() {
        String sid = allocStudentIdField.getText().trim();
        String block = allocBlockField.getText().trim();
        String room = allocRoomField.getText().trim();
        String bed = allocBedField.getText().trim();
        if (sid.isEmpty() || block.isEmpty() || room.isEmpty() || bed.isEmpty()) {
            TaskRunner.showError("Validation", "All allocation fields are required.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.post("/allocations", Map.of(
                    "studentId", sid, "block", block, "roomNumber", room, "bedNumber", bed
            ), Map.class),
            res -> {
                TaskRunner.showInfo("Allocated", String.valueOf(res.get("message")));
                refreshAll();
            }
        );
    }

    @FXML
    private void handleRemoveAllocation() {
        String sid = allocStudentIdField.getText().trim();
        if (sid.isEmpty()) {
            TaskRunner.showError("Validation", "Enter the student ID whose allocation should be removed.");
            return;
        }
        if (!confirm("Remove Allocation", "Remove the current allocation for " + sid + "?")) return;
        TaskRunner.run(() -> ApiClient.delete("/allocations/" + sid, Map.class),
                res -> {
                    TaskRunner.showInfo("Removed", String.valueOf(res.get("message")));
                    refreshAll();
                });
    }

    @FXML private void handleApproveSwap() { decideSwap("APPROVED"); }
    @FXML private void handleRejectSwap() { decideSwap("REJECTED"); }

    private void decideSwap(String decision) {
        RoomSwapRequest selected = swapTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Please select a room swap request.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.patch("/room-swap-requests/" + selected.get_id() + "/decision",
                    Map.of("decision", decision), RoomSwapRequest.class),
            res -> {
                TaskRunner.showInfo("Updated", "Room swap " + decision);
                refreshAll();
            }
        );
    }

    @FXML
    private void handleEditSwap() {
        RoomSwapRequest selected = swapTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Select a room swap request.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getReason());
        dialog.setTitle("Edit Room Swap");
        dialog.setHeaderText("Update the request reason");
        dialog.setContentText("Reason:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(reason -> {
            if (reason.trim().isEmpty()) {
                TaskRunner.showError("Validation", "Reason cannot be empty.");
                return;
            }
            TaskRunner.run(() -> ApiClient.patch("/room-swap-requests/" + selected.get_id(),
                    Map.of("reason", reason.trim()), RoomSwapRequest.class),
                    res -> {
                        TaskRunner.showInfo("Updated", "Room swap request updated.");
                        refreshAll();
                    });
        });
    }

    @FXML
    private void handleDeleteSwap() {
        deleteSelected("room swap request", swapTable.getSelectionModel().getSelectedItem(),
                selected -> "/room-swap-requests/" + selected.get_id());
    }

    @FXML private void handleApproveOutpass() { decideOutpass("APPROVED"); }
    @FXML private void handleRejectOutpass() { decideOutpass("REJECTED"); }

    private void decideOutpass(String decision) {
        Outpass selected = outpassTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Please select a pending outpass.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.patch("/outpasses/" + selected.get_id() + "/decision",
                    Map.of("decision", decision), Outpass.class),
            res -> {
                TaskRunner.showInfo("Updated", "Outpass " + decision);
                refreshAll();
            }
        );
    }

    @FXML
    private void handleEditOutpass() {
        Outpass selected = outpassTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Select an outpass.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getDestination());
        dialog.setTitle("Edit Outpass");
        dialog.setHeaderText("Update the destination");
        dialog.setContentText("Destination:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(destination -> {
            if (destination.trim().isEmpty()) {
                TaskRunner.showError("Validation", "Destination cannot be empty.");
                return;
            }
            TaskRunner.run(() -> ApiClient.patch("/outpasses/" + selected.get_id(),
                    Map.of("destination", destination.trim()), Outpass.class),
                    res -> {
                        TaskRunner.showInfo("Updated", "Outpass updated.");
                        refreshAll();
                    });
        });
    }

    @FXML
    private void handleDeleteOutpass() {
        deleteSelected("outpass", outpassTable.getSelectionModel().getSelectedItem(),
                selected -> "/outpasses/" + selected.get_id());
    }

    @FXML
    private void handleRecordAttendance() {
        String sid = attStudentIdField.getText().trim();
        String action = attActionCombo.getValue();
        String gate = attGateField.getText().trim();
        boolean late = attLateCheck.isSelected();
        if (sid.isEmpty() || action == null) {
            TaskRunner.showError("Validation", "Student ID and Action are required.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.post("/attendance/scan", Map.of(
                    "studentId", sid, "action", action,
                    "gate", gate.isEmpty() ? "Main Gate" : gate,
                    "isLateReturn", late
            ), AttendanceLog.class),
            res -> {
                TaskRunner.showInfo("Recorded", "Attendance log recorded.");
                attStudentIdField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleVerifyOutpassQr() {
        String token = qrScanField.getText() == null ? "" : qrScanField.getText().trim();
        if (token.isEmpty()) {
            qrVerificationMessage.setText("Scan or enter an outpass QR token.");
            return;
        }
        String gate = attGateField.getText() == null || attGateField.getText().isBlank() ? "Main Gate" : attGateField.getText().trim();
        TaskRunner.run(() -> ApiClient.post("/outpasses/verify-qr", Map.of("token", token, "gate", gate), Map.class), result -> {
            boolean success = Boolean.TRUE.equals(result.get("success"));
            qrVerificationMessage.setText(String.valueOf(result.get("message")));
            qrVerificationMessage.setStyle(success ? "-fx-text-fill: #15803d; -fx-font-weight: bold;" : "-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            qrScanField.clear();
            if (success) refreshAll();
            qrScanField.requestFocus();
        }, error -> {
            qrVerificationMessage.setText("Verification failed: " + error.getMessage());
            qrVerificationMessage.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            qrScanField.clear();
            qrScanField.requestFocus();
        });
    }

    @FXML
    private void handleEditAttendance() {
        AttendanceLog selected = attendanceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Select an attendance log.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getGate());
        dialog.setTitle("Edit Attendance Log");
        dialog.setHeaderText("Update the gate");
        dialog.setContentText("Gate:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(gate -> {
            if (gate.trim().isEmpty()) {
                TaskRunner.showError("Validation", "Gate cannot be empty.");
                return;
            }
            TaskRunner.run(() -> ApiClient.patch("/attendance/logs/" + selected.get_id(),
                    Map.of("gate", gate.trim()), AttendanceLog.class),
                    res -> {
                        TaskRunner.showInfo("Updated", "Attendance log updated.");
                        refreshAll();
                    });
        });
    }

    @FXML
    private void handleDeleteAttendance() {
        deleteSelected("attendance log", attendanceTable.getSelectionModel().getSelectedItem(),
                selected -> "/attendance/logs/" + selected.get_id());
    }

    @FXML
    private void handleUpdateTicket() {
        Ticket selected = ticketTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Please select a ticket.");
            return;
        }
        String status = tkUpdateStatusCombo.getValue();
        String assigned = tkAssignField.getText().trim();
        if (status == null && assigned.isEmpty()) {
            TaskRunner.showError("Validation", "Select a new status or enter an assignee.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.patch("/tickets/" + selected.get_id() + "/status", Map.of(
                    "status", status != null ? status : selected.getStatus(),
                    "assignedTo", assigned.isEmpty() ? selected.getAssignedTo() : assigned
            ), Ticket.class),
            res -> {
                TaskRunner.showInfo("Updated", "Ticket updated.");
                loadTickets();
            }
        );
    }

    @FXML
    private void handleMarkRollCall() {
        String sid = rcStudentIdField.getText().trim();
        String status = rcStatusCombo.getValue();
        if (sid.isEmpty() || status == null) {
            TaskRunner.showError("Validation", "Student ID and Roll Call Status are required.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.post("/attendance/roll-call", Map.of("studentId", sid, "status", status), RollCall.class),
            res -> {
                TaskRunner.showInfo("Recorded", "Roll call marked.");
                rcStudentIdField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleEditRollCall() {
        RollCall selected = rollCallTable.getSelectionModel().getSelectedItem();
        String status = rcStatusCombo.getValue();
        if (selected == null || status == null) {
            TaskRunner.showError("Selection", "Select a roll call record and a new status.");
            return;
        }
        TaskRunner.run(() -> ApiClient.patch("/attendance/roll-call/" + selected.get_id(),
                Map.of("status", status), RollCall.class),
                res -> {
                    TaskRunner.showInfo("Updated", "Roll call record updated.");
                    refreshAll();
                });
    }

    @FXML
    private void handleDeleteRollCall() {
        deleteSelected("roll call record", rollCallTable.getSelectionModel().getSelectedItem(),
                selected -> "/attendance/roll-call/" + selected.get_id());
    }

    @FXML
    private void handleRecordVisitor() {
        String name = visNameField.getText().trim();
        String phone = visPhoneField.getText().trim();
        String sid = visStudentIdField.getText().trim();
        String purpose = visPurposeField.getText().trim();
        if (name.isEmpty() || phone.isEmpty() || sid.isEmpty() || purpose.isEmpty()) {
            TaskRunner.showError("Validation", "All visitor fields are required.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.post("/visitors", Map.of(
                    "visitorName", name, "phone", phone, "visitingStudentId", sid, "purpose", purpose
            ), Visitor.class),
            res -> {
                TaskRunner.showInfo("Recorded", "Visitor entry recorded.");
                visNameField.clear(); visPhoneField.clear(); visStudentIdField.clear(); visPurposeField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleEditVisitor() {
        Visitor selected = visitorTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Select a visitor.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog(selected.getPurpose());
        dialog.setTitle("Edit Visitor");
        dialog.setHeaderText("Update the visit purpose");
        dialog.setContentText("Purpose:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(purpose -> {
            if (purpose.trim().isEmpty()) {
                TaskRunner.showError("Validation", "Purpose cannot be empty.");
                return;
            }
            TaskRunner.run(() -> ApiClient.patch("/visitors/" + selected.get_id(),
                    Map.of("purpose", purpose.trim()), Visitor.class),
                    res -> {
                        TaskRunner.showInfo("Updated", "Visitor record updated.");
                        refreshAll();
                    });
        });
    }

    @FXML
    private void handleDeleteVisitor() {
        deleteSelected("visitor record", visitorTable.getSelectionModel().getSelectedItem(),
                selected -> "/visitors/" + selected.get_id());
    }

    @FXML
    private void handleCheckoutVisitor() {
        Visitor selected = visitorTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            TaskRunner.showError("Selection", "Please select a visitor.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.patch("/visitors/" + selected.get_id() + "/checkout", Map.of(), Visitor.class),
            res -> {
                TaskRunner.showInfo("Checked Out", "Visitor exit recorded.");
                refreshAll();
            }
        );
    }

    @FXML
    private void handleAddAsset() {
        String name = astNameField.getText().trim();
        String type = astTypeCombo.getValue();
        String block = astBlockField.getText().trim();
        String room = astRoomField.getText().trim();
        String qtyText = astQtyField.getText().trim();
        if (name.isEmpty() || type == null || block.isEmpty() || room.isEmpty()) {
            TaskRunner.showError("Validation", "Name, Type, Block, and Room are required.");
            return;
        }
        int qty = qtyText.isEmpty() ? 1 : Integer.parseInt(qtyText);
        TaskRunner.run(
            () -> ApiClient.post("/assets", Map.of(
                    "name", name, "type", type, "block", block, "roomNumber", room, "quantity", qty
            ), Asset.class),
            res -> {
                TaskRunner.showInfo("Added", "Asset added to room.");
                astNameField.clear(); astBlockField.clear(); astRoomField.clear(); astQtyField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleUpdateAsset() {
        Asset selected = assetTable.getSelectionModel().getSelectedItem();
        String cond = astCondCombo.getValue();
        if (selected == null || cond == null) {
            TaskRunner.showError("Selection", "Select an asset and a new condition.");
            return;
        }

        TaskRunner.run(
            () -> ApiClient.patch("/assets/" + selected.get_id(), Map.of("condition", cond), Asset.class),
            res -> {
                TaskRunner.showInfo("Updated", "Asset condition updated.");
                refreshAll();
            }
        );
    }

    @FXML
    private void handleDeleteAsset() {
        deleteSelected("asset", assetTable.getSelectionModel().getSelectedItem(),
                selected -> "/assets/" + selected.get_id());
    }

    @FXML
    private void handleDeleteTicket() {
        deleteSelected("ticket", ticketTable.getSelectionModel().getSelectedItem(),
                selected -> "/tickets/" + selected.get_id());
    }

    private <T> void deleteSelected(String label, T selected, java.util.function.Function<T, String> pathFor) {
        if (selected == null) {
            TaskRunner.showError("Selection", "Please select a " + label + ".");
            return;
        }
        if (!confirm("Delete " + label, "Delete the selected " + label + "?")) return;
        TaskRunner.run(() -> ApiClient.delete(pathFor.apply(selected), Map.class),
                res -> {
                    TaskRunner.showInfo("Deleted", String.valueOf(res.get("message")));
                    refreshAll();
                });
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    @FXML
    private void handleLogout() throws Exception {
        if (notificationCenter != null) notificationCenter.stop();
        if (dashboardRefreshTimer != null) dashboardRefreshTimer.stop();
        SessionManager.clear();
        MainApp.setScene("/com/hostel/fxml/login.fxml", 480, 520);
    }
}

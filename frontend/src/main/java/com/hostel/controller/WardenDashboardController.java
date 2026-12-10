package com.hostel.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hostel.MainApp;
import com.hostel.model.*;
import com.hostel.util.ApiClient;
import com.hostel.util.SessionManager;
import com.hostel.util.TaskRunner;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;
import java.util.Map;

public class WardenDashboardController {

    @FXML private Label welcomeLabel;

    @FXML private TextField allocStudentIdField, allocBlockField, allocRoomField, allocBedField;
    @FXML private TableView<Room> roomTable;
    @FXML private TableColumn<Room, String> rmBlockCol, rmNumberCol, rmOccCol, rmBedsCol;
    @FXML private TableColumn<Room, Integer> rmFloorCol;

    @FXML private TableView<RoomSwapRequest> swapTable;
    @FXML private TableColumn<RoomSwapRequest, String> swStudentCol, swFromCol, swToCol, swReasonCol, swStatusCol;

    @FXML private TableView<Outpass> outpassTable;
    @FXML private TableColumn<Outpass, String> opStudentCol, opTypeCol, opDestCol, opFromCol, opToCol, opReasonCol, opStatusCol;

    @FXML private TextField attStudentIdField, attGateField;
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

        attActionCombo.setItems(FXCollections.observableArrayList("EXIT", "ENTRY"));
        tkFilterStatusCombo.setItems(FXCollections.observableArrayList("ALL", "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"));
        tkFilterStatusCombo.setValue("ALL");
        tkUpdateStatusCombo.setItems(FXCollections.observableArrayList("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"));
        rcStatusCombo.setItems(FXCollections.observableArrayList("PRESENT", "ABSENT", "ON_OUTPASS"));
        astTypeCombo.setItems(FXCollections.observableArrayList("BED", "FAN", "AC", "STUDY_TABLE", "CHAIR", "CUPBOARD", "OTHER"));
        astCondCombo.setItems(FXCollections.observableArrayList("GOOD", "NEEDS_REPAIR", "DAMAGED"));

        setupTables();
        refreshAll();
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
        attTimeCol.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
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
    }

    @FXML
    public void refreshAll() {
        TaskRunner.run(() -> ApiClient.getList("/rooms", new TypeReference<List<Room>>() {}),
                list -> roomTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/room-swap-requests", new TypeReference<List<RoomSwapRequest>>() {}),
                list -> swapTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/outpasses?status=PENDING", new TypeReference<List<Outpass>>() {}),
                list -> outpassTable.setItems(FXCollections.observableArrayList(list)));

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
    }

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
    private void handleLogout() throws Exception {
        SessionManager.clear();
        MainApp.setScene("/com/hostel/fxml/login.fxml", 480, 520);
    }
}

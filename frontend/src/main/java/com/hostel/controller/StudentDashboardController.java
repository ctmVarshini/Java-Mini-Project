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

public class StudentDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label roomInfoLabel;
    @FXML private ListView<String> roommatesListView;

    @FXML private TextField swapBlockField, swapRoomField, swapBedField, swapReasonField;

    @FXML private ComboBox<String> outpassTypeCombo;
    @FXML private TextField outpassDestField, outpassFromField, outpassToField, outpassReasonField;
    @FXML private TableView<Outpass> outpassTable;
    @FXML private TableColumn<Outpass, String> opTypeCol, opDestCol, opFromCol, opToCol, opReasonCol, opStatusCol;

    @FXML private ComboBox<String> ticketCategoryCombo;
    @FXML private TextField ticketTitleField, ticketDescField;
    @FXML private TableView<Ticket> ticketTable;
    @FXML private TableColumn<Ticket, String> tkCategoryCol, tkTitleCol, tkDescCol, tkStatusCol, tkAssignedCol;

    @FXML private TextField optOutDateField, optOutReasonField;
    @FXML private ComboBox<String> optOutMealCombo;
    @FXML private TableView<MessMenu> messMenuTable;
    @FXML private TableColumn<MessMenu, String> mmDayCol, mmBreakfastCol, mmLunchCol, mmSnacksCol, mmDinnerCol;

    @FXML
    public void initialize() {
        User u = SessionManager.getCurrentUser();
        welcomeLabel.setText(u.getName() + " (" + u.getUserId() + ") - " + u.getRole());

        outpassTypeCombo.setItems(FXCollections.observableArrayList("NIGHT_OUT", "WEEKEND", "HOME"));
        ticketCategoryCombo.setItems(FXCollections.observableArrayList("PLUMBING", "ELECTRICAL", "WIFI", "CLEANLINESS"));
        optOutMealCombo.setItems(FXCollections.observableArrayList("BREAKFAST", "LUNCH", "DINNER", "ALL"));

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

        tkCategoryCol.setCellValueFactory(new PropertyValueFactory<>("category"));
        tkTitleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        tkDescCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        tkStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        tkAssignedCol.setCellValueFactory(new PropertyValueFactory<>("assignedTo"));

        mmDayCol.setCellValueFactory(new PropertyValueFactory<>("dayOfWeek"));
        mmBreakfastCol.setCellValueFactory(new PropertyValueFactory<>("breakfast"));
        mmLunchCol.setCellValueFactory(new PropertyValueFactory<>("lunch"));
        mmSnacksCol.setCellValueFactory(new PropertyValueFactory<>("snacks"));
        mmDinnerCol.setCellValueFactory(new PropertyValueFactory<>("dinner"));
    }

    @FXML
    public void refreshAll() {
        TaskRunner.run(() -> ApiClient.get("/users/me", User.class), user -> {
            String roomText = (user.getBlock() != null)
                    ? String.format("Block %s | Room %s | Bed %s", user.getBlock(), user.getRoomNumber(), user.getBedNumber())
                    : "No room assigned yet.";
            roomInfoLabel.setText(roomText);
            if (user.getRoommates() != null) {
                List<String> mates = user.getRoommates().stream()
                        .map(m -> m.getName() + " (" + m.getUserId() + ") - Bed " + m.getBedNumber())
                        .toList();
                roommatesListView.setItems(FXCollections.observableArrayList(mates));
            }
        });

        TaskRunner.run(() -> ApiClient.getList("/outpasses", new TypeReference<List<Outpass>>() {}),
                list -> outpassTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/tickets", new TypeReference<List<Ticket>>() {}),
                list -> ticketTable.setItems(FXCollections.observableArrayList(list)));

        TaskRunner.run(() -> ApiClient.getList("/mess/menu", new TypeReference<List<MessMenu>>() {}),
                list -> messMenuTable.setItems(FXCollections.observableArrayList(list)));
    }

    @FXML
    private void handleRoomSwap() {
        String block = swapBlockField.getText().trim();
        String room = swapRoomField.getText().trim();
        String bed = swapBedField.getText().trim();
        String reason = swapReasonField.getText().trim();
        if (block.isEmpty() || room.isEmpty() || bed.isEmpty() || reason.isEmpty()) {
            TaskRunner.showError("Validation", "All room swap fields are required.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.post("/room-swap-requests", Map.of(
                    "targetBlock", block, "targetRoomNumber", room, "targetBedNumber", bed, "reason", reason
            ), RoomSwapRequest.class),
            res -> {
                TaskRunner.showInfo("Success", "Room swap request submitted!");
                swapBlockField.clear(); swapRoomField.clear(); swapBedField.clear(); swapReasonField.clear();
            }
        );
    }

    @FXML
    private void handleCreateOutpass() {
        String type = outpassTypeCombo.getValue();
        String dest = outpassDestField.getText().trim();
        String from = outpassFromField.getText().trim();
        String to = outpassToField.getText().trim();
        String reason = outpassReasonField.getText().trim();
        if (type == null || dest.isEmpty() || from.isEmpty() || to.isEmpty() || reason.isEmpty()) {
            TaskRunner.showError("Validation", "Please fill in all outpass fields.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.post("/outpasses", Map.of(
                    "type", type, "destination", dest, "fromDate", from, "toDate", to, "reason", reason
            ), Outpass.class),
            res -> {
                TaskRunner.showInfo("Success", "Outpass request submitted.");
                outpassDestField.clear(); outpassFromField.clear(); outpassToField.clear(); outpassReasonField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleCreateTicket() {
        String cat = ticketCategoryCombo.getValue();
        String title = ticketTitleField.getText().trim();
        String desc = ticketDescField.getText().trim();
        if (cat == null || desc.isEmpty()) {
            TaskRunner.showError("Validation", "Category and description are required.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.post("/tickets", Map.of("category", cat, "title", title, "description", desc), Ticket.class),
            res -> {
                TaskRunner.showInfo("Success", "Maintenance ticket created.");
                ticketTitleField.clear(); ticketDescField.clear();
                refreshAll();
            }
        );
    }

    @FXML
    private void handleMessOptOut() {
        String date = optOutDateField.getText().trim();
        String meal = optOutMealCombo.getValue();
        String reason = optOutReasonField.getText().trim();
        if (date.isEmpty() || meal == null) {
            TaskRunner.showError("Validation", "Date and Meal Type are required.");
            return;
        }
        TaskRunner.run(
            () -> ApiClient.post("/mess/opt-outs", Map.of("date", date, "mealType", meal, "reason", reason), Map.class),
            res -> {
                TaskRunner.showInfo("Success", "Mess opt-out recorded.");
                optOutDateField.clear(); optOutReasonField.clear();
            }
        );
    }

    @FXML
    private void handleLogout() throws Exception {
        SessionManager.clear();
        MainApp.setScene("/com/hostel/fxml/login.fxml", 480, 520);
    }
}

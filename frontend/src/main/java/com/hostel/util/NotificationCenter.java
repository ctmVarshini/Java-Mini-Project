package com.hostel.util;

import com.fasterxml.jackson.core.type.TypeReference;
import com.hostel.model.Notification;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.List;
import java.util.Map;

public class NotificationCenter {
    private final Button bellButton;
    private final Label unreadBadge;
    private final Timeline polling;

    public NotificationCenter(Button bellButton, Label unreadBadge) {
        this.bellButton = bellButton;
        this.unreadBadge = unreadBadge;
        bellButton.setOnAction(event -> openHistory());
        polling = new Timeline(new KeyFrame(Duration.seconds(20), event -> refreshCount()));
        polling.setCycleCount(Timeline.INDEFINITE);
        polling.play();
        refreshCount();
    }

    public void stop() { polling.stop(); }

    public void refreshCount() {
        TaskRunner.run(() -> ApiClient.get("/notifications/unread-count", Map.class), result -> {
            Object raw = result.get("unreadCount");
            int count = raw instanceof Number n ? n.intValue() : 0;
            unreadBadge.setText(count > 99 ? "99+" : String.valueOf(count));
            unreadBadge.setVisible(count > 0);
            unreadBadge.setManaged(count > 0);
            bellButton.setAccessibleText(count == 1 ? "Notifications, 1 unread" : "Notifications, " + count + " unread");
        }, error -> { /* Polling retries automatically; history remains available when the API returns. */ });
    }

    private void openHistory() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Notifications");
        dialog.setHeaderText("Latest notifications");
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        ListView<Notification> history = new ListView<>();
        history.setPrefSize(520, 360);
        history.setCellFactory(view -> new ListCell<>() {
            @Override protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); }
                else {
                    setText(item.toString());
                    setWrapText(true);
                    setStyle(item.isRead() ? "-fx-padding: 10;" : "-fx-padding: 10; -fx-font-weight: bold; -fx-background-color: #eff6ff;");
                }
            }
        });
        Label status = new Label("Loading notifications...");
        Button markSelected = new Button("Mark Selected Read");
        Button markAll = new Button("Mark All as Read");
        HBox actions = new HBox(8, markSelected, markAll);
        VBox content = new VBox(10, status, history, actions);
        content.setPadding(new Insets(8));
        VBox.setVgrow(history, Priority.ALWAYS);
        dialog.getDialogPane().setContent(content);

        Runnable loadHistory = () -> TaskRunner.run(
                () -> ApiClient.getList("/notifications", new TypeReference<List<Notification>>() {}),
                items -> {
                    history.setItems(FXCollections.observableArrayList(items));
                    status.setText(items.isEmpty() ? "No notifications yet." : items.size() + " latest notifications");
                    refreshCount();
                }, error -> status.setText("Could not load notifications: " + error.getMessage()));
        loadHistory.run();

        markSelected.setOnAction(event -> {
            Notification selected = history.getSelectionModel().getSelectedItem();
            if (selected == null) { status.setText("Select a notification first."); return; }
            TaskRunner.run(() -> ApiClient.patch("/notifications/" + selected.get_id() + "/read", Map.of(), Notification.class),
                    ignored -> loadHistory.run(), error -> status.setText("Could not update notification: " + error.getMessage()));
        });
        markAll.setOnAction(event -> TaskRunner.run(() -> ApiClient.patch("/notifications/read-all", Map.of(), Map.class),
                ignored -> loadHistory.run(), error -> status.setText("Could not update notifications: " + error.getMessage())));
        dialog.showAndWait();
    }
}

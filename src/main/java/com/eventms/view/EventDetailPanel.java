package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Event;
import com.eventms.model.Registration;
import com.eventms.util.Session;
import com.eventms.util.StyleUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.ArrayList;

/**
 * EventDetailPanel — shows details of a single event.
 * Participants can register; Admin can view registrations and manage attendance.
 */
public class EventDetailPanel {

    private final int eventId;
    private final Runnable onBack;
    private final Runnable onEdit;
    private final EventController controller = new EventController();

    public EventDetailPanel(int eventId, Runnable onBack, Runnable onEdit) {
        this.eventId = eventId;
        this.onBack = onBack;
        this.onEdit = onEdit;
    }

    public Node getContent() {
        Event event = controller.getAllEvents().stream()
            .filter(e -> e.getEventId() == eventId)
            .findFirst().orElse(null);

        if (event == null) {
            Label err = new Label("Event not found.");
            return err;
        }

        ScrollPane scroll = new ScrollPane(buildContent(event));
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: " + StyleUtil.COLOR_BG + ";");
        return scroll;
    }

    private VBox buildContent(Event event) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(32));
        root.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        // Back button
        Button backBtn = new Button("← Back to Events");
        backBtn.setStyle(StyleUtil.BTN_SECONDARY);
        backBtn.setOnAction(e -> onBack.run());

        // Event header card
        VBox headerCard = new VBox(10);
        headerCard.setStyle(StyleUtil.CARD);

        HBox topRow = new HBox(16);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(6);
        Label name = new Label(event.getEventName());
        name.setFont(Font.font("System", FontWeight.BOLD, 26));
        name.setTextFill(Color.web(StyleUtil.COLOR_TEXT));

        Label typeBadge = new Label("  " + event.getEventType() + "  ");
        typeBadge.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; " +
            "-fx-background-radius: 20; -fx-padding: 4 10; -fx-font-size: 12;");

        Label statusBadge = new Label("  " + event.getStatus() + "  ");
        String statusColor = switch (event.getStatus()) {
            case "UPCOMING"  -> "-fx-background-color: #DCFCE7; -fx-text-fill: #15803D;";
            case "ONGOING"   -> "-fx-background-color: #FEF9C3; -fx-text-fill: #A16207;";
            case "CANCELLED" -> "-fx-background-color: #FEE2E2; -fx-text-fill: #B91C1C;";
            default          -> "-fx-background-color: #F1F5F9; -fx-text-fill: #475569;";
        };
        statusBadge.setStyle(statusColor + "-fx-background-radius: 20; -fx-padding: 4 10; -fx-font-size: 12;");

        HBox badges = new HBox(8, typeBadge, statusBadge);

        Label desc = new Label(event.getDescription() != null ? event.getDescription() : "No description.");
        desc.setFont(Font.font(14));
        desc.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        desc.setWrapText(true);

        info.getChildren().addAll(name, badges, desc);
        HBox.setHgrow(info, Priority.ALWAYS);
        topRow.getChildren().add(info);

        // Detail grid
        GridPane grid = new GridPane();
        grid.setHgap(32);
        grid.setVgap(10);
        int registeredCount = controller.getRegistrationsByEvent(eventId).size();

        addDetail(grid, 0, "📆 Date", event.getEventDate().toString());
        addDetail(grid, 1, "📍 Venue", event.getVenue());
        addDetail(grid, 2, "💰 Price", "NPR " + String.format("%.0f", event.getPrice()));
        addDetail(grid, 3, "👥 Capacity", registeredCount + " / " + event.getCapacity() + " registered");

        headerCard.getChildren().addAll(topRow, new Separator(), grid);

        // Action button
        HBox actionRow = new HBox(12);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        if (!Session.isAdmin()) {
            boolean alreadyRegistered = controller.getMyRegistrations().stream()
                .anyMatch(r -> r.getEventId() == eventId);

            if (alreadyRegistered) {
                Label registered = new Label("✅ You are registered for this event.");
                registered.setStyle("-fx-text-fill: " + StyleUtil.COLOR_SUCCESS + "; -fx-font-weight: bold; -fx-font-size: 14;");
                actionRow.getChildren().add(registered);
            } else if ("UPCOMING".equals(event.getStatus())) {
                Button registerBtn = new Button("Register for this Event");
                registerBtn.setStyle(StyleUtil.BTN_SUCCESS);
                registerBtn.setFont(Font.font("System", FontWeight.BOLD, 14));

                Label msgLabel = new Label();
                msgLabel.setFont(Font.font(13));

                registerBtn.setOnAction(e -> {
                    String error = controller.registerForEvent(eventId);
                    if (error != null) {
                        msgLabel.setTextFill(Color.web(StyleUtil.COLOR_DANGER));
                        msgLabel.setText("⚠ " + error);
                    } else {
                        msgLabel.setTextFill(Color.web(StyleUtil.COLOR_SUCCESS));
                        msgLabel.setText("✅ Successfully registered!");
                        registerBtn.setDisable(true);
                    }
                });
                actionRow.getChildren().addAll(registerBtn, msgLabel);
            }
        } else {
            // Admin: edit / delete
            Button editBtn = new Button("✏ Edit Event");
            editBtn.setStyle(StyleUtil.BTN_PRIMARY);
            editBtn.setOnAction(e -> {
                if (onEdit != null) onEdit.run();
            });

            Button deleteBtn = new Button("🗑 Delete Event");
            deleteBtn.setStyle(StyleUtil.BTN_DANGER);
            deleteBtn.setOnAction(e -> {
                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                    "Delete \"" + event.getEventName() + "\"? This cannot be undone.", ButtonType.YES, ButtonType.NO);
                confirm.setHeaderText("Confirm Deletion");
                confirm.showAndWait().ifPresent(bt -> {
                    if (bt == ButtonType.YES) {
                        controller.deleteEvent(eventId);
                        onBack.run();
                    }
                });
            });
            actionRow.getChildren().addAll(editBtn, deleteBtn);
        }

        // Registrations table (admin only)
        root.getChildren().addAll(backBtn, headerCard, actionRow);

        if (Session.isAdmin()) {
            root.getChildren().add(buildRegistrationsTable());
        }

        return root;
    }

    private Node buildRegistrationsTable() {
        VBox card = new VBox(12);
        card.setStyle(StyleUtil.CARD);

        Label title = new Label("📋 Registered Participants");
        title.setFont(Font.font("System", FontWeight.BOLD, 16));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));

        ArrayList<Registration> regs = controller.getRegistrationsByEvent(eventId);

        if (regs.isEmpty()) {
            Label none = new Label("No participants registered yet.");
            none.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            card.getChildren().addAll(title, none);
            return card;
        }

        TableView<Registration> table = new TableView<>();
        table.setStyle("-fx-background-color: #F8FAFC;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(280);

        TableColumn<Registration, String> nameCol = new TableColumn<>("Participant");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("participantName"));

        TableColumn<Registration, String> dateCol = new TableColumn<>("Registered On");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRegistrationDate().toString()));

        TableColumn<Registration, String> paymentCol = new TableColumn<>("Payment");
        paymentCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        paymentCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-text-fill: " + ("PAID".equals(item) ? StyleUtil.COLOR_SUCCESS : StyleUtil.COLOR_WARNING) + "; -fx-font-weight: bold;");
            }
        });

        TableColumn<Registration, String> attendedCol = new TableColumn<>("Attended");
        attendedCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "❌ No"));

        TableColumn<Registration, Void> actCol = new TableColumn<>("Actions");
        actCol.setCellFactory(col -> new TableCell<>() {
            final Button attendBtn = new Button("Toggle Attend");
            final Button payBtn = new Button("Mark Paid");
            final HBox box = new HBox(6, attendBtn, payBtn);
            {
                attendBtn.setStyle(StyleUtil.BTN_SECONDARY + "-fx-font-size:11px; -fx-padding:4 8;");
                payBtn.setStyle(StyleUtil.BTN_SUCCESS + "-fx-font-size:11px; -fx-padding:4 8;");
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                Registration reg = getTableView().getItems().get(getIndex());
                attendBtn.setOnAction(e -> {
                    controller.markAttendance(reg.getRegistrationId(), !reg.isAttended());
                    table.setItems(FXCollections.observableArrayList(controller.getRegistrationsByEvent(eventId)));
                });
                payBtn.setOnAction(e -> {
                    controller.updatePayment(reg.getRegistrationId(), "PAID");
                    table.setItems(FXCollections.observableArrayList(controller.getRegistrationsByEvent(eventId)));
                });
                setGraphic(box);
            }
        });

        table.getColumns().addAll(nameCol, dateCol, paymentCol, attendedCol, actCol);
        table.setItems(FXCollections.observableArrayList(regs));

        card.getChildren().addAll(title, table);
        return card;
    }

    private void addDetail(GridPane grid, int col, String label, String value) {
        VBox box = new VBox(2);
        Label l = new Label(label);
        l.setFont(Font.font(12));
        l.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        Label v = new Label(value);
        v.setFont(Font.font("System", FontWeight.BOLD, 14));
        v.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        box.getChildren().addAll(l, v);
        grid.add(box, col, 0);
    }
}

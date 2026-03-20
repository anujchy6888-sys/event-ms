package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Registration;
import com.eventms.util.StyleUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * RegistrationsPanel — Admin view of all registrations with attendance management.
 */
public class RegistrationsPanel {

    private final EventController controller = new EventController();

    public Node getContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        Label title = new Label("📋 All Registrations");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("Manage participant registrations, payments, and attendance.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        // Search
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search by participant or event name...");
        searchField.setStyle(StyleUtil.INPUT);
        searchField.setPrefWidth(340);

        TableView<Registration> table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Registration, String> idCol = new TableColumn<>("#");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getRegistrationId())));
        idCol.setMaxWidth(50);

        TableColumn<Registration, String> participantCol = new TableColumn<>("Participant");
        participantCol.setCellValueFactory(new PropertyValueFactory<>("participantName"));

        TableColumn<Registration, String> eventCol = new TableColumn<>("Event");
        eventCol.setCellValueFactory(new PropertyValueFactory<>("eventName"));

        TableColumn<Registration, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRegistrationDate().toString()));

        TableColumn<Registration, String> paymentCol = new TableColumn<>("Payment");
        paymentCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        paymentCol.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle("-fx-font-weight: bold; -fx-text-fill: " +
                    ("PAID".equals(item) ? StyleUtil.COLOR_SUCCESS : StyleUtil.COLOR_WARNING) + ";");
            }
        });

        TableColumn<Registration, String> attendCol = new TableColumn<>("Attended");
        attendCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "❌ No"));

        TableColumn<Registration, Void> actCol = new TableColumn<>("Actions");
        actCol.setMinWidth(200);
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
                    refresh(table, searchField.getText());
                });
                payBtn.setOnAction(e -> {
                    controller.updatePayment(reg.getRegistrationId(), "PAID");
                    refresh(table, searchField.getText());
                });
                setGraphic(box);
            }
        });

        table.getColumns().addAll(idCol, participantCol, eventCol, dateCol, paymentCol, attendCol, actCol);
        refresh(table, "");

        searchField.textProperty().addListener((o, ov, nv) -> refresh(table, nv));

        content.getChildren().addAll(title, sub, searchField, table);
        return content;
    }

    private void refresh(TableView<Registration> table, String keyword) {
        String kw = keyword == null ? "" : keyword.toLowerCase().trim();
        var filtered = controller.getAllRegistrations().stream()
            .filter(r -> kw.isEmpty()
                || (r.getParticipantName() != null && r.getParticipantName().toLowerCase().contains(kw))
                || (r.getEventName() != null && r.getEventName().toLowerCase().contains(kw)))
            .toList();
        table.setItems(FXCollections.observableArrayList(filtered));
    }
}

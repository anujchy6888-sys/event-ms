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

import java.util.List;

/**
 * MyRegistrationsPanel — shows a participant's own event registrations.
 */
public class MyRegistrationsPanel {

    private final EventController controller = new EventController();

    public Node getContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        Label title = new Label("📝 My Registrations");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("Events you have registered for.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        List<Registration> regs = controller.getMyRegistrations();

        if (regs.isEmpty()) {
            VBox emptyCard = new VBox(12);
            emptyCard.setStyle(StyleUtil.CARD);
            Label none = new Label("😕 You have not registered for any events yet.");
            none.setFont(Font.font(15));
            none.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            Label hint = new Label("Go to Events to browse and register.");
            hint.setFont(Font.font(13));
            hint.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            emptyCard.getChildren().addAll(none, hint);
            content.getChildren().addAll(title, sub, emptyCard);
            return content;
        }

        TableView<Registration> table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Registration, String> eventCol = new TableColumn<>("Event Name");
        eventCol.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        eventCol.setMinWidth(200);

        TableColumn<Registration, String> dateCol = new TableColumn<>("Registered On");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRegistrationDate().toString()));

        TableColumn<Registration, String> paymentCol = new TableColumn<>("Payment Status");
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

        TableColumn<Registration, String> attendedCol = new TableColumn<>("Attended");
        attendedCol.setCellValueFactory(c ->
            new SimpleStringProperty(c.getValue().isAttended() ? "✅ Yes" : "—"));

        table.getColumns().addAll(eventCol, dateCol, paymentCol, attendedCol);
        table.setItems(FXCollections.observableArrayList(regs));

        // Summary strip
        long paid = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
        long attended = regs.stream().filter(Registration::isAttended).count();
        HBox summaryRow = new HBox(20);
        summaryRow.getChildren().addAll(
            summaryChip("Total Registered", String.valueOf(regs.size()), StyleUtil.COLOR_PRIMARY),
            summaryChip("Paid", String.valueOf(paid), StyleUtil.COLOR_SUCCESS),
            summaryChip("Attended", String.valueOf(attended), "#7C3AED")
        );

        content.getChildren().addAll(title, sub, summaryRow, table);
        return content;
    }

    private Node summaryChip(String label, String value, String color) {
        VBox chip = new VBox(2);
        chip.setStyle("-fx-background-color: " + color + "; -fx-background-radius: 10; -fx-padding: 12 20;");
        Label val = new Label(value);
        val.setFont(Font.font("System", FontWeight.BOLD, 22));
        val.setTextFill(Color.WHITE);
        Label lbl = new Label(label);
        lbl.setFont(Font.font(12));
        lbl.setTextFill(Color.web("rgba(255,255,255,0.85)"));
        chip.getChildren().addAll(val, lbl);
        return chip;
    }
}

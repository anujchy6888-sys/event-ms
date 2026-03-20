package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.util.StyleUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalDate;

/**
 * CreateEventPanel — Admin form to create new events.
 */
public class CreateEventPanel {

    private final Runnable onSuccess;
    private final EventController controller = new EventController();

    public CreateEventPanel(Runnable onSuccess) {
        this.onSuccess = onSuccess;
    }

    public Node getContent() {
        ScrollPane scroll = new ScrollPane(buildForm());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: " + StyleUtil.COLOR_BG + ";");
        return scroll;
    }

    private VBox buildForm() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        // Header
        Label title = new Label("➕ Create New Event");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("Fill in the details below to add a new event.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        // Form card
        VBox card = new VBox(16);
        card.setStyle(StyleUtil.CARD);
        card.setMaxWidth(680);

        // Fields
        TextField nameField = field("Event Name *");
        TextArea descField = new TextArea();
        descField.setPromptText("Description (optional)");
        descField.setStyle(StyleUtil.INPUT);
        descField.setPrefRowCount(3);
        descField.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Conference", "Workshop", "Seminar", "Cultural Program", "Webinar", "Other");
        typeBox.setPromptText("Select Event Type *");
        typeBox.setStyle(StyleUtil.INPUT);
        typeBox.setMaxWidth(Double.MAX_VALUE);

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Event Date *");
        datePicker.setStyle(StyleUtil.INPUT);
        datePicker.setMaxWidth(Double.MAX_VALUE);
        datePicker.setValue(LocalDate.now().plusDays(7));

        TextField venueField = field("Venue");

        // Capacity & price side by side
        HBox row2 = new HBox(16);
        TextField capacityField = field("Capacity (default 100)");
        TextField priceField = field("Price in NPR (default 0)");
        HBox.setHgrow(capacityField, Priority.ALWAYS);
        HBox.setHgrow(priceField, Priority.ALWAYS);
        row2.getChildren().addAll(capacityField, priceField);

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(StyleUtil.COLOR_DANGER));
        errorLabel.setWrapText(true);

        Button submitBtn = new Button("Create Event");
        submitBtn.setStyle(StyleUtil.BTN_SUCCESS);
        submitBtn.setFont(Font.font("System", FontWeight.BOLD, 14));

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setStyle(StyleUtil.BTN_SECONDARY);

        HBox btnRow = new HBox(12, submitBtn, cancelBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(
            formLabel("Event Name *"), nameField,
            formLabel("Event Type *"), typeBox,
            formLabel("Description"), descField,
            formLabel("Event Date *"), datePicker,
            formLabel("Venue"), venueField,
            row2,
            errorLabel, btnRow
        );

        content.getChildren().addAll(title, sub, card);

        // ── Actions ────────────────────────────────────────────────────────────
        submitBtn.setOnAction(e -> {
            errorLabel.setText("");
            String name = nameField.getText();
            String type = typeBox.getValue();
            String desc = descField.getText();
            LocalDate date = datePicker.getValue();
            String venue = venueField.getText();

            int capacity = 100;
            double price = 0;
            try { capacity = Integer.parseInt(capacityField.getText().trim()); } catch (Exception ignored) {}
            try { price = Double.parseDouble(priceField.getText().trim()); } catch (Exception ignored) {}

            if (type == null || type.isBlank()) {
                errorLabel.setText("⚠ Please select an event type.");
                return;
            }

            String error = controller.createEvent(name, type, desc, date, venue, capacity, price);
            if (error != null) {
                errorLabel.setText("⚠ " + error);
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Event Created!");
                alert.setContentText("\"" + name + "\" has been added successfully.");
                alert.showAndWait();
                onSuccess.run();
            }
        });

        cancelBtn.setOnAction(e -> onSuccess.run());

        return content;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(StyleUtil.INPUT);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private Label formLabel(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 13));
        l.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        return l;
    }
}

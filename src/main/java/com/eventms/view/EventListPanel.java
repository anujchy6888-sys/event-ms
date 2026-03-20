package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.model.Event;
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

import java.util.function.IntConsumer;

/**
 * EventListPanel — shows all events in a searchable table.
 */
public class EventListPanel {

    private final EventController controller = new EventController();
    private final IntConsumer onSelectEvent; // callback to open detail

    public EventListPanel(IntConsumer onSelectEvent) {
        this.onSelectEvent = onSelectEvent;
    }

    public Node getContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        // Header
        HBox header = new HBox();
        header.setAlignment(Pos.CENTER_LEFT);
        VBox titleBox = new VBox(4);
        Label title = new Label("📅 All Events");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("Browse and manage all events.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        titleBox.getChildren().addAll(title, sub);
        header.getChildren().add(titleBox);

        // Search bar
        HBox searchBar = new HBox(10);
        searchBar.setAlignment(Pos.CENTER_LEFT);
        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search by event name or type...");
        searchField.setStyle(StyleUtil.INPUT);
        searchField.setPrefWidth(320);

        ComboBox<String> filterStatus = new ComboBox<>();
        filterStatus.getItems().addAll("All", "UPCOMING", "ONGOING", "COMPLETED", "CANCELLED");
        filterStatus.setValue("All");
        filterStatus.setStyle(StyleUtil.INPUT);

        searchBar.getChildren().addAll(searchField, filterStatus);

        // Table
        TableView<Event> table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Event, String> nameCol = new TableColumn<>("Event Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("eventName"));
        nameCol.setMinWidth(180);

        TableColumn<Event, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("eventType"));

        TableColumn<Event, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEventDate().toString()));

        TableColumn<Event, String> venueCol = new TableColumn<>("Venue");
        venueCol.setCellValueFactory(new PropertyValueFactory<>("venue"));

        TableColumn<Event, String> priceCol = new TableColumn<>("Price (NPR)");
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(
            String.format("%.0f", c.getValue().getPrice())));

        TableColumn<Event, String> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(c -> new SimpleStringProperty(
            String.valueOf(c.getValue().getCapacity())));

        TableColumn<Event, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                String color = switch (item) {
                    case "UPCOMING"  -> StyleUtil.COLOR_PRIMARY;
                    case "ONGOING"   -> StyleUtil.COLOR_SUCCESS;
                    case "COMPLETED" -> StyleUtil.COLOR_MUTED;
                    case "CANCELLED" -> StyleUtil.COLOR_DANGER;
                    default          -> StyleUtil.COLOR_TEXT;
                };
                setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
            }
        });

        TableColumn<Event, Void> actionCol = new TableColumn<>("Action");
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button btn = new Button("View Details");
            { btn.setStyle(StyleUtil.BTN_PRIMARY + "-fx-font-size:12px; -fx-padding: 5 12;"); }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                btn.setOnAction(e -> {
                    Event ev = getTableView().getItems().get(getIndex());
                    onSelectEvent.accept(ev.getEventId());
                });
                setGraphic(btn);
            }
        });

        table.getColumns().addAll(nameCol, typeCol, dateCol, venueCol, priceCol, capCol, statusCol, actionCol);

        var allEvents = FXCollections.observableArrayList(controller.getAllEvents());
        table.setItems(allEvents);

        // Filter logic
        Runnable applyFilter = () -> {
            String keyword = searchField.getText().toLowerCase().trim();
            String status = filterStatus.getValue();
            var filtered = controller.getAllEvents().stream()
                .filter(e -> keyword.isEmpty()
                    || e.getEventName().toLowerCase().contains(keyword)
                    || e.getEventType().toLowerCase().contains(keyword))
                .filter(e -> "All".equals(status) || status.equals(e.getStatus()))
                .toList();
            table.setItems(FXCollections.observableArrayList(filtered));
        };

        searchField.textProperty().addListener((o, ov, nv) -> applyFilter.run());
        filterStatus.valueProperty().addListener((o, ov, nv) -> applyFilter.run());

        content.getChildren().addAll(header, searchBar, table);
        return content;
    }
}

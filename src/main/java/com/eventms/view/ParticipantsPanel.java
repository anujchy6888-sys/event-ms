package com.eventms.view;

import com.eventms.controller.UserController;
import com.eventms.model.Participant;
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
 * ParticipantsPanel — Admin view of all participants.
 */
public class ParticipantsPanel {

    private final UserController controller = new UserController();

    public Node getContent() {
        VBox content = new VBox(20);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        Label title = new Label("👥 All Participants");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("List of all registered participants in the system.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        TextField searchField = new TextField();
        searchField.setPromptText("🔍  Search participants...");
        searchField.setStyle(StyleUtil.INPUT);
        searchField.setPrefWidth(300);

        TableView<Participant> table = new TableView<>();
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Participant, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getUserId())));
        idCol.setMaxWidth(60);

        TableColumn<Participant, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        TableColumn<Participant, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<Participant, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

        TableColumn<Participant, String> cityCol = new TableColumn<>("City");
        cityCol.setCellValueFactory(new PropertyValueFactory<>("city"));

        table.getColumns().addAll(idCol, usernameCol, emailCol, phoneCol, cityCol);

        var all = controller.getAllParticipants();
        table.setItems(FXCollections.observableArrayList(all));

        searchField.textProperty().addListener((o, ov, nv) -> {
            String kw = nv.toLowerCase().trim();
            if (kw.isEmpty()) {
                table.setItems(FXCollections.observableArrayList(all));
            } else {
                table.setItems(FXCollections.observableArrayList(
                    all.stream().filter(p ->
                        p.getUsername().toLowerCase().contains(kw)
                        || (p.getEmail() != null && p.getEmail().toLowerCase().contains(kw))
                        || (p.getCity() != null && p.getCity().toLowerCase().contains(kw))
                    ).toList()
                ));
            }
        });

        Label countLabel = new Label("Total: " + all.size() + " participants");
        countLabel.setFont(Font.font(13));
        countLabel.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        content.getChildren().addAll(title, sub, searchField, countLabel, table);
        return content;
    }
}

package com.eventms.view;

import com.eventms.controller.UserController;
import com.eventms.util.StyleUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * RegisterView — MVC View for participant registration.
 */
public class RegisterView {

    private final Stage stage;
    private final UserController controller = new UserController();

    public RegisterView(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        VBox card = new VBox(18);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(40, 60, 40, 60));
        card.setMaxWidth(480);
        card.setStyle(StyleUtil.CARD);

        Label title = new Label("Create Account");
        title.setFont(Font.font("System", FontWeight.BOLD, 26));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));

        Label sub = new Label("Register as a participant to join events.");
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        sub.setFont(Font.font(13));

        // Fields
        TextField usernameField = styledField("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password (min 6 chars)");
        passwordField.setStyle(StyleUtil.INPUT);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        PasswordField confirmField = new PasswordField();
        confirmField.setPromptText("Confirm Password");
        confirmField.setStyle(StyleUtil.INPUT);
        confirmField.setMaxWidth(Double.MAX_VALUE);

        TextField emailField = styledField("Email");
        TextField phoneField = styledField("Phone Number");
        TextField cityField = styledField("City");

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(StyleUtil.COLOR_DANGER));
        errorLabel.setWrapText(true);

        Button registerBtn = new Button("Register");
        registerBtn.setStyle(StyleUtil.BTN_SUCCESS);
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setFont(Font.font("System", FontWeight.BOLD, 14));

        Button backBtn = new Button("← Back to Login");
        backBtn.setStyle(StyleUtil.BTN_SECONDARY);
        backBtn.setMaxWidth(Double.MAX_VALUE);

        card.getChildren().addAll(
            title, sub,
            label("Username"), usernameField,
            label("Password"), passwordField,
            label("Confirm Password"), confirmField,
            label("Email"), emailField,
            label("Phone"), phoneField,
            label("City"), cityField,
            errorLabel, registerBtn, backBtn
        );

        ScrollPane scroll = new ScrollPane(card);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        StackPane center = new StackPane(scroll);
        center.setPadding(new Insets(30));
        center.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");
        root.setCenter(center);

        // ── Actions ───────────────────────────────────────────────
        registerBtn.setOnAction(e -> {
            errorLabel.setText("");
            String error = controller.register(
                usernameField.getText(), passwordField.getText(), confirmField.getText(),
                emailField.getText(), phoneField.getText(), cityField.getText()
            );
            if (error != null) {
                errorLabel.setText("⚠ " + error);
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText("Account Created!");
                alert.setContentText("You can now log in with your credentials.");
                alert.showAndWait();
                stage.setScene(new LoginView(stage).getScene());
                stage.setTitle("EventMS — Login");
            }
        });

        backBtn.setOnAction(e -> {
            stage.setScene(new LoginView(stage).getScene());
            stage.setTitle("EventMS — Login");
        });

        return new Scene(root, 900, 650);
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(StyleUtil.INPUT);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private Label label(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 13));
        return l;
    }
}

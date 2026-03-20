package com.eventms.view;

import com.eventms.controller.LoginController;
import com.eventms.util.Session;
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
 * LoginView — MVC View layer for the login screen.
 */
public class LoginView {

    private final Stage stage;
    private final LoginController controller = new LoginController();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public Scene getScene() {
        // ── Root layout ──────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + StyleUtil.COLOR_SIDEBAR + ";");

        // ── Left branding panel ───────────────────────────────────
        VBox brandPanel = new VBox(16);
        brandPanel.setAlignment(Pos.CENTER);
        brandPanel.setPadding(new Insets(60, 40, 60, 40));
        brandPanel.setStyle("-fx-background-color: " + StyleUtil.COLOR_SIDEBAR + ";");
        brandPanel.setPrefWidth(360);

        Label icon = new Label("🗓");
        icon.setFont(Font.font(72));

        Label appName = new Label("EventMS");
        appName.setFont(Font.font("System", FontWeight.BOLD, 36));
        appName.setTextFill(Color.WHITE);

        Label tagline = new Label("Online Event Management System");
        tagline.setFont(Font.font(14));
        tagline.setTextFill(Color.web("#93C5FD"));
        tagline.setWrapText(true);
        tagline.setAlignment(Pos.CENTER);

        Label desc = new Label("University of Bedfordshire\nBSc (Hons) Software Engineering\nPrinciples of Programming and Data Structures");
        desc.setFont(Font.font(12));
        desc.setTextFill(Color.web("#BFDBFE"));
        desc.setAlignment(Pos.CENTER);
        desc.setWrapText(true);

        brandPanel.getChildren().addAll(icon, appName, tagline, new Separator(), desc);
        root.setLeft(brandPanel);

        // ── Right login card ──────────────────────────────────────
        VBox loginCard = new VBox(20);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(new Insets(60, 60, 60, 60));
        loginCard.setStyle("-fx-background-color: white;");

        Label title = new Label("Sign In");
        title.setFont(Font.font("System", FontWeight.BOLD, 28));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));

        Label subtitle = new Label("Enter your credentials to continue");
        subtitle.setFont(Font.font(14));
        subtitle.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        // Form fields
        VBox form = new VBox(14);
        form.setMaxWidth(360);

        Label userLabel = new Label("Username");
        userLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter username");
        usernameField.setStyle(StyleUtil.INPUT);
        usernameField.setMaxWidth(Double.MAX_VALUE);

        Label passLabel = new Label("Password");
        passLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setStyle(StyleUtil.INPUT);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        Label errorLabel = new Label();
        errorLabel.setTextFill(Color.web(StyleUtil.COLOR_DANGER));
        errorLabel.setFont(Font.font(13));
        errorLabel.setWrapText(true);

        Button loginBtn = new Button("Sign In →");
        loginBtn.setStyle(StyleUtil.BTN_PRIMARY);
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setFont(Font.font("System", FontWeight.BOLD, 15));

        Separator sep = new Separator();

        Label registerPrompt = new Label("Don't have an account?");
        registerPrompt.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        Button registerBtn = new Button("Create Account");
        registerBtn.setStyle(StyleUtil.BTN_SECONDARY);
        registerBtn.setMaxWidth(Double.MAX_VALUE);

        // Hint box
        VBox hintBox = new VBox(4);
        hintBox.setStyle("-fx-background-color: #EFF6FF; -fx-background-radius: 8; -fx-padding: 12;");
        Label hintTitle = new Label("Demo Credentials");
        hintTitle.setFont(Font.font("System", FontWeight.BOLD, 12));
        hintTitle.setTextFill(Color.web(StyleUtil.COLOR_PRIMARY));
        Label hintAdmin = new Label("Admin:  admin / admin123");
        hintAdmin.setFont(Font.font(12));
        Label hintUser = new Label("User:     ram / ram123");
        hintUser.setFont(Font.font(12));
        hintBox.getChildren().addAll(hintTitle, hintAdmin, hintUser);

        form.getChildren().addAll(
            userLabel, usernameField,
            passLabel, passwordField,
            errorLabel, loginBtn,
            sep, registerPrompt, registerBtn,
            hintBox
        );

        loginCard.getChildren().addAll(title, subtitle, form);
        root.setCenter(loginCard);

        // ── Actions ───────────────────────────────────────────────
        Runnable doLogin = () -> {
            errorLabel.setText("");
            String error = controller.login(usernameField.getText(), passwordField.getText());
            if (error != null) {
                errorLabel.setText("⚠ " + error);
            } else {
                // Navigate to dashboard
                DashboardView dashboard = new DashboardView(stage, Session.getCurrentUser());
                stage.setScene(dashboard.getScene());
                stage.setTitle("EventMS — " + Session.getCurrentUser().getDashboardTitle());
            }
        };

        loginBtn.setOnAction(e -> doLogin.run());
        passwordField.setOnAction(e -> doLogin.run());

        registerBtn.setOnAction(e -> {
            RegisterView registerView = new RegisterView(stage);
            stage.setScene(registerView.getScene());
        });

        return new Scene(root, 900, 600);
    }
}

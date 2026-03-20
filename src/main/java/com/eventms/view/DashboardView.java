package com.eventms.view;

import com.eventms.model.User;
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
 * DashboardView — main application shell with sidebar.
 * Implements MVC View — renders the appropriate panel per navigation item.
 */
public class DashboardView {

    private final Stage stage;
    private final User user;
    private BorderPane root;
    private VBox sidebarMenu;

    public DashboardView(Stage stage, User user) {
        this.stage = stage;
        this.user = user;
    }

    public Scene getScene() {
        root = new BorderPane();
        root.setLeft(buildSidebar());
        showHomePanel(); // default view
        return new Scene(root, 1100, 700);
    }

    // ── Sidebar ────────────────────────────────────────────────────────────────

    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(230);
        sidebar.setStyle("-fx-background-color: " + StyleUtil.COLOR_SIDEBAR + ";");

        // App logo area
        VBox logo = new VBox(4);
        logo.setPadding(new Insets(24, 20, 24, 20));
        logo.setStyle("-fx-background-color: rgba(0,0,0,0.2);");
        Label appIcon = new Label("🗓 EventMS");
        appIcon.setFont(Font.font("System", FontWeight.BOLD, 20));
        appIcon.setTextFill(Color.WHITE);
        Label roleLabel = new Label(user.getRole());
        roleLabel.setFont(Font.font(11));
        roleLabel.setTextFill(Color.web("#93C5FD"));
        logo.getChildren().addAll(appIcon, roleLabel);

        // User info
        VBox userInfo = new VBox(2);
        userInfo.setPadding(new Insets(14, 20, 14, 20));
        userInfo.setStyle("-fx-background-color: rgba(255,255,255,0.07);");
        Label userIcon = new Label("👤 " + user.getUsername());
        userIcon.setFont(Font.font("System", FontWeight.BOLD, 13));
        userIcon.setTextFill(Color.WHITE);
        Label emailLabel = new Label(user.getEmail() != null ? user.getEmail() : "");
        emailLabel.setFont(Font.font(11));
        emailLabel.setTextFill(Color.web("#93C5FD"));
        userInfo.getChildren().addAll(userIcon, emailLabel);

        // Menu items
        sidebarMenu = new VBox(2);
        sidebarMenu.setPadding(new Insets(10, 8, 10, 8));

        addMenuButton("🏠  Home", () -> showHomePanel());
        addMenuButton("📅  Events", () -> showEventsPanel());

        if (Session.isAdmin()) {
            addMenuButton("➕  Create Event", () -> showCreateEventPanel());
            addMenuButton("📋  All Registrations", () -> showRegistrationsPanel());
            addMenuButton("👥  Participants", () -> showParticipantsPanel());
        } else {
            addMenuButton("📝  My Registrations", () -> showMyRegistrationsPanel());
        }

        addMenuButton("📊  Reports", () -> showReportsPanel());

        // Spacer
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Logout button
        Button logoutBtn = new Button("🚪  Logout");
        logoutBtn.setStyle(
            "-fx-background-color: rgba(220,38,38,0.2);" +
            "-fx-text-fill: #FCA5A5;" +
            "-fx-font-size: 13px;" +
            "-fx-padding: 10 20;" +
            "-fx-alignment: CENTER_LEFT;" +
            "-fx-cursor: hand;" +
            "-fx-background-radius: 8;" +
            "-fx-max-width: Infinity;"
        );
        logoutBtn.setMaxWidth(Double.MAX_VALUE);
        logoutBtn.setOnAction(e -> {
            Session.clearSession();
            stage.setScene(new LoginView(stage).getScene());
            stage.setTitle("EventMS — Login");
        });

        VBox logoutBox = new VBox(logoutBtn);
        logoutBox.setPadding(new Insets(8));

        sidebar.getChildren().addAll(logo, userInfo, sidebarMenu, spacer, logoutBox);
        return sidebar;
    }

    private void addMenuButton(String text, Runnable action) {
        Button btn = new Button(text);
        btn.setStyle(StyleUtil.SIDEBAR_BTN);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setOnAction(e -> {
            // Reset all buttons
            sidebarMenu.getChildren().forEach(node -> {
                if (node instanceof Button b) b.setStyle(StyleUtil.SIDEBAR_BTN);
            });
            btn.setStyle(StyleUtil.SIDEBAR_BTN_ACTIVE);
            action.run();
        });
        sidebarMenu.getChildren().add(btn);
    }

    // ── Panel switcher ──────────────────────────────────────────────────────────

    private void setContent(javafx.scene.Node node) {
        root.setCenter(node);
    }

    private void showHomePanel() {
        setContent(new HomePanel(user).getContent());
    }

    private void showEventsPanel() {
        setContent(new EventListPanel(this::showEventDetail).getContent());
    }

    private void showEventDetail(int eventId) {
        if (Session.isAdmin()) {
            setContent(new EventDetailPanel(eventId, this::showEventsPanel, this::showCreateEventPanel).getContent());
        } else {
            setContent(new EventDetailPanel(eventId, this::showEventsPanel, null).getContent());
        }
    }

    private void showCreateEventPanel() {
        setContent(new CreateEventPanel(this::showEventsPanel).getContent());
    }

    private void showRegistrationsPanel() {
        setContent(new RegistrationsPanel().getContent());
    }

    private void showMyRegistrationsPanel() {
        setContent(new MyRegistrationsPanel().getContent());
    }

    private void showParticipantsPanel() {
        setContent(new ParticipantsPanel().getContent());
    }

    private void showReportsPanel() {
        setContent(new ReportsPanel().getContent());
    }
}

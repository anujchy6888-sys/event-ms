package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.controller.UserController;
import com.eventms.model.User;
import com.eventms.util.Session;
import com.eventms.util.StyleUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * HomePanel — Dashboard home screen showing stats.
 */
public class HomePanel {

    private final User user;
    private final EventController eventController = new EventController();
    private final UserController userController = new UserController();

    public HomePanel(User user) {
        this.user = user;
    }

    public Node getContent() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scroll;
    }

    private VBox buildContent() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        // Header
        VBox header = new VBox(4);
        Label welcome = new Label(user.getDashboardTitle());
        welcome.setFont(Font.font("System", FontWeight.BOLD, 26));
        welcome.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label("Here's an overview of your event management system.");
        sub.setFont(Font.font(14));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        header.getChildren().addAll(welcome, sub);

        // Stats row
        int totalEvents = eventController.getTotalEvents();
        int upcomingEvents = eventController.getUpcomingEvents().size();
        int totalRegs = eventController.getTotalRegistrations();
        int totalParticipants = userController.getAllParticipants().size();

        HBox statsRow = new HBox(16);
        statsRow.getChildren().addAll(
            statCard("📅", "Total Events", String.valueOf(totalEvents), "#2563EB"),
            statCard("🔔", "Upcoming", String.valueOf(upcomingEvents), "#7C3AED"),
            statCard("📝", "Registrations", String.valueOf(totalRegs), "#059669"),
            statCard("👥", "Participants", String.valueOf(totalParticipants), "#D97706")
        );
        for (Node card : statsRow.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        // Quick info card
        VBox infoCard = new VBox(12);
        infoCard.setStyle(StyleUtil.CARD);
        Label infoTitle = new Label("📌 Quick Start Guide");
        infoTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        infoTitle.setTextFill(Color.web(StyleUtil.COLOR_TEXT));

        if (Session.isAdmin()) {
            addInfo(infoCard, infoTitle,
                "• Go to Events to view and manage all events.",
                "• Use Create Event to add new events.",
                "• View All Registrations to manage participants and attendance.",
                "• Check Reports for event analytics."
            );
        } else {
            addInfo(infoCard, infoTitle,
                "• Go to Events to browse and register for available events.",
                "• Check My Registrations to see events you've joined.",
                "• View Reports for a summary of your activity."
            );
        }

        // Recent events section
        VBox recentCard = new VBox(12);
        recentCard.setStyle(StyleUtil.CARD);
        Label recentTitle = new Label("🗓 Upcoming Events");
        recentTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        recentTitle.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        recentCard.getChildren().add(recentTitle);

        eventController.getUpcomingEvents().stream().limit(4).forEach(e -> {
            HBox row = new HBox(16);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 12;");

            VBox info = new VBox(2);
            Label name = new Label(e.getEventName());
            name.setFont(Font.font("System", FontWeight.BOLD, 14));
            Label detail = new Label(e.getEventDate() + "  •  " + e.getVenue() + "  •  " + e.getEventType());
            detail.setFont(Font.font(12));
            detail.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            info.getChildren().addAll(name, detail);

            Label price = new Label("NPR " + String.format("%.0f", e.getPrice()));
            price.setFont(Font.font("System", FontWeight.BOLD, 14));
            price.setTextFill(Color.web(StyleUtil.COLOR_PRIMARY));

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            HBox.setHgrow(info, Priority.ALWAYS);

            row.getChildren().addAll(info, spacer, price);
            recentCard.getChildren().add(row);
        });

        if (eventController.getUpcomingEvents().isEmpty()) {
            Label none = new Label("No upcoming events.");
            none.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            recentCard.getChildren().add(none);
        }

        content.getChildren().addAll(header, statsRow, infoCard, recentCard);
        return content;
    }

    private Node statCard(String icon, String label, String value, String color) {
        VBox card = new VBox(8);
        card.setStyle(StyleUtil.statCard(color));
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font(28));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 32));
        valueLabel.setTextFill(Color.WHITE);

        Label nameLabel = new Label(label);
        nameLabel.setFont(Font.font(13));
        nameLabel.setTextFill(Color.web("rgba(255,255,255,0.85)"));

        card.getChildren().addAll(iconLabel, valueLabel, nameLabel);
        return card;
    }

    private void addInfo(VBox card, Label title, String... lines) {
        card.getChildren().add(title);
        for (String line : lines) {
            Label l = new Label(line);
            l.setFont(Font.font(13));
            l.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
            card.getChildren().add(l);
        }
    }
}

package com.eventms.view;

import com.eventms.controller.EventController;
import com.eventms.controller.UserController;
import com.eventms.model.Event;
import com.eventms.model.Registration;
import com.eventms.util.Session;
import com.eventms.util.StyleUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * ReportsPanel — analytics and summary report.
 * Admin sees full system report; Participant sees personal summary.
 */
public class ReportsPanel {

    private final EventController eventController = new EventController();
    private final UserController userController = new UserController();

    public Node getContent() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: " + StyleUtil.COLOR_BG + ";");
        return scroll;
    }

    private VBox buildContent() {
        VBox content = new VBox(24);
        content.setPadding(new Insets(32));
        content.setStyle("-fx-background-color: " + StyleUtil.COLOR_BG + ";");

        Label title = new Label("📊 Reports & Analytics");
        title.setFont(Font.font("System", FontWeight.BOLD, 24));
        title.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        Label sub = new Label(Session.isAdmin() ? "System-wide event and registration analytics." : "Your personal event summary.");
        sub.setFont(Font.font(13));
        sub.setTextFill(Color.web(StyleUtil.COLOR_MUTED));

        content.getChildren().addAll(title, sub);

        if (Session.isAdmin()) {
            buildAdminReport(content);
        } else {
            buildParticipantReport(content);
        }

        return content;
    }

    private void buildAdminReport(VBox content) {
        List<Event> allEvents = eventController.getAllEvents();
        int totalEvents = allEvents.size();
        long upcoming = allEvents.stream().filter(e -> "UPCOMING".equals(e.getStatus())).count();
        long completed = allEvents.stream().filter(e -> "COMPLETED".equals(e.getStatus())).count();
        long cancelled = allEvents.stream().filter(e -> "CANCELLED".equals(e.getStatus())).count();
        int totalRegs = eventController.getTotalRegistrations();
        int totalParts = userController.getAllParticipants().size();

        // Summary stat cards
        HBox row1 = new HBox(16);
        row1.getChildren().addAll(
            statCard("📅 Total Events",     String.valueOf(totalEvents), "#2563EB"),
            statCard("🔔 Upcoming",         String.valueOf(upcoming),    "#7C3AED"),
            statCard("✅ Completed",        String.valueOf(completed),   "#059669"),
            statCard("❌ Cancelled",        String.valueOf(cancelled),   "#DC2626")
        );
        HBox row2 = new HBox(16);
        row2.getChildren().addAll(
            statCard("📝 Registrations", String.valueOf(totalRegs),  "#0891B2"),
            statCard("👥 Participants",  String.valueOf(totalParts), "#D97706")
        );
        for (Node n : row1.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        for (Node n : row2.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);

        content.getChildren().addAll(row1, row2);

        // Per-event breakdown table
        VBox tableCard = new VBox(12);
        tableCard.setStyle(StyleUtil.CARD);
        Label tableTitle = new Label("Event-by-Event Breakdown");
        tableTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        tableTitle.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        tableCard.getChildren().add(tableTitle);

        for (Event e : allEvents) {
            List<Registration> regs = eventController.getRegistrationsByEvent(e.getEventId());
            long paid = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
            long attended = regs.stream().filter(Registration::isAttended).count();
            double revenue = paid * e.getPrice();
            double fillRate = e.getCapacity() > 0 ? (regs.size() * 100.0 / e.getCapacity()) : 0;

            VBox row = new VBox(6);
            row.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 14;");

            HBox nameRow = new HBox(10);
            nameRow.setAlignment(Pos.CENTER_LEFT);
            Label eName = new Label(e.getEventName());
            eName.setFont(Font.font("System", FontWeight.BOLD, 14));
            eName.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
            Label eType = new Label(e.getEventType());
            eType.setStyle("-fx-background-color: #DBEAFE; -fx-text-fill: #1D4ED8; -fx-background-radius: 12; -fx-padding: 2 8; -fx-font-size: 11;");
            Label eStatus = new Label(e.getStatus());
            eStatus.setFont(Font.font(12));
            eStatus.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            Region sp = new Region();
            HBox.setHgrow(sp, Priority.ALWAYS);
            nameRow.getChildren().addAll(eName, eType, sp, eStatus);

            HBox statsRow = new HBox(30);
            statsRow.getChildren().addAll(
                miniStat("Registrations", String.valueOf(regs.size()) + " / " + e.getCapacity()),
                miniStat("Fill Rate", String.format("%.0f%%", fillRate)),
                miniStat("Paid", String.valueOf(paid)),
                miniStat("Attended", String.valueOf(attended)),
                miniStat("Revenue", "NPR " + String.format("%.0f", revenue))
            );

            // Fill rate progress bar
            ProgressBar bar = new ProgressBar(Math.min(fillRate / 100.0, 1.0));
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.setPrefHeight(8);
            bar.setStyle("-fx-accent: " + (fillRate >= 80 ? StyleUtil.COLOR_SUCCESS : StyleUtil.COLOR_PRIMARY) + ";");

            row.getChildren().addAll(nameRow, statsRow, bar);
            tableCard.getChildren().add(row);
        }

        content.getChildren().add(tableCard);
    }

    private void buildParticipantReport(VBox content) {
        List<Registration> regs = eventController.getMyRegistrations();
        long paid = regs.stream().filter(r -> "PAID".equals(r.getPaymentStatus())).count();
        long pending = regs.stream().filter(r -> "PENDING".equals(r.getPaymentStatus())).count();
        long attended = regs.stream().filter(Registration::isAttended).count();

        HBox row = new HBox(16);
        row.getChildren().addAll(
            statCard("📝 Registered",  String.valueOf(regs.size()), "#2563EB"),
            statCard("✅ Paid",        String.valueOf(paid),         "#059669"),
            statCard("⏳ Pending",     String.valueOf(pending),      "#D97706"),
            statCard("🏟 Attended",    String.valueOf(attended),     "#7C3AED")
        );
        for (Node n : row.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        content.getChildren().add(row);

        VBox listCard = new VBox(10);
        listCard.setStyle(StyleUtil.CARD);
        Label listTitle = new Label("Your Events");
        listTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        listTitle.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        listCard.getChildren().add(listTitle);

        if (regs.isEmpty()) {
            Label none = new Label("No events registered yet.");
            none.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
            listCard.getChildren().add(none);
        }

        for (Registration r : regs) {
            HBox itemRow = new HBox(16);
            itemRow.setAlignment(Pos.CENTER_LEFT);
            itemRow.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 8; -fx-padding: 12;");

            Label evName = new Label(r.getEventName());
            evName.setFont(Font.font("System", FontWeight.BOLD, 14));
            HBox.setHgrow(evName, Priority.ALWAYS);

            Label payBadge = new Label(r.getPaymentStatus());
            payBadge.setStyle("-fx-background-color: " +
                ("PAID".equals(r.getPaymentStatus()) ? "#DCFCE7; -fx-text-fill: #15803D" : "#FEF9C3; -fx-text-fill: #A16207") +
                "; -fx-background-radius: 12; -fx-padding: 3 10; -fx-font-size: 12;");

            Label attBadge = new Label(r.isAttended() ? "✅ Attended" : "—");
            attBadge.setFont(Font.font(12));
            attBadge.setTextFill(r.isAttended() ? Color.web(StyleUtil.COLOR_SUCCESS) : Color.web(StyleUtil.COLOR_MUTED));

            itemRow.getChildren().addAll(evName, payBadge, attBadge);
            listCard.getChildren().add(itemRow);
        }

        content.getChildren().add(listCard);
    }

    private Node statCard(String label, String value, String color) {
        VBox card = new VBox(6);
        card.setStyle(StyleUtil.statCard(color));
        Label val = new Label(value);
        val.setFont(Font.font("System", FontWeight.BOLD, 30));
        val.setTextFill(Color.WHITE);
        Label lbl = new Label(label);
        lbl.setFont(Font.font(13));
        lbl.setTextFill(Color.web("rgba(255,255,255,0.85)"));
        card.getChildren().addAll(val, lbl);
        return card;
    }

    private Node miniStat(String label, String value) {
        VBox box = new VBox(2);
        Label l = new Label(label);
        l.setFont(Font.font(11));
        l.setTextFill(Color.web(StyleUtil.COLOR_MUTED));
        Label v = new Label(value);
        v.setFont(Font.font("System", FontWeight.BOLD, 14));
        v.setTextFill(Color.web(StyleUtil.COLOR_TEXT));
        box.getChildren().addAll(l, v);
        return box;
    }
}

package com.eventms.view;

import com.eventms.database.DatabaseManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;

/**
 * MainApp — JavaFX Application entry point.
 * Initializes DB and shows the Login screen.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize database (creates tables + seeds data)
        DatabaseManager.getInstance();

        primaryStage.setTitle("EventMS — Login");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setResizable(true);

        LoginView loginView = new LoginView(primaryStage);
        primaryStage.setScene(loginView.getScene());
        primaryStage.show();

        // Close DB on exit
        primaryStage.setOnCloseRequest(e -> {
            DatabaseManager.getInstance().closeConnection();
            Platform.exit();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}

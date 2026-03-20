module com.eventms {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.eventms.view       to javafx.fxml;
    opens com.eventms.model      to javafx.base;
    opens com.eventms.controller to javafx.fxml;

    exports com.eventms.view;
    exports com.eventms.model;
    exports com.eventms.controller;
    exports com.eventms.database;
    exports com.eventms.util;
}

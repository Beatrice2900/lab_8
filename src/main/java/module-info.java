/**
 * Module of the social network application (JavaFX GUI over a layered architecture).
 */
module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports ui;
    exports app;

    opens controller to javafx.fxml;
    opens domain.entities to javafx.base;
}
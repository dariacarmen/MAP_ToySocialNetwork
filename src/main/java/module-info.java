module socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    // FXMLLoader umple campurile @FXML din controllere
    opens socialnetwork.controller to javafx.fxml;
    // PropertyValueFactory citeste getterii din entitati (getId, getFirstName ...)
    opens socialnetwork.domain to javafx.base;

    exports socialnetwork;
}
module com.example.gestionstock {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;
    requires org.controlsfx.controls;
    requires jbcrypt;
    requires java.desktop;

    exports com.example.gestionstock;
    exports com.example.gestionstock.model; // Optional, but good practice

    opens com.example.gestionstock to javafx.fxml, javafx.graphics;
    opens com.example.gestionstock.controllers to javafx.fxml;

    // THIS IS THE KEY FIX:
    opens com.example.gestionstock.model to javafx.base, javafx.fxml;
}
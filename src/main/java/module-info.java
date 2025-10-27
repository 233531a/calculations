module com.example.calculations {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires mysql.connector.j;

    opens com.example.calculations.window to javafx.fxml;

    opens com.example.calculations to javafx.fxml;

    opens com.example.calculations.models to javafx.base, javafx.fxml;

    exports com.example.calculations;
    exports com.example.calculations.models;
}

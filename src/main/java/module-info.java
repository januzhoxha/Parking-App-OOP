module com.example.parkingapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.parkingapp to javafx.fxml;
    exports com.example.parkingapp;
}
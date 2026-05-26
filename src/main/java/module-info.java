module com.example.kejalink {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;



    opens com.example.kejalink to javafx.fxml;
    exports com.example.kejalink;
    exports com.example.kejalink.utils;
    opens com.example.kejalink.utils to javafx.fxml;
}
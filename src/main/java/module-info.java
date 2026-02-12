module com.code.campusroutevisualizer {
    requires javafx.controls;
    requires javafx.fxml;
    requires org.apache.poi.ooxml;


    opens com.code.campusroutevisualizer to javafx.fxml;
    exports com.code.campusroutevisualizer;
}
module com.hurricanerelief {
    requires javafx.controls;
    requires javafx.fxml;
    requires json.simple;

    opens com.hurricanerelief to javafx.fxml;
    exports com.hurricanerelief;

    opens com.model to javafx.fxml;
    exports com.model;
}

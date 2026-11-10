module com.hurricanerelief {
    requires javafx.controls;
    requires javafx.fxml;
    requires json.simple;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires javafx.web;

    opens com.hurricanerelief to javafx.fxml;
    exports com.hurricanerelief;

    opens com.controllers to javafx.fxml;
    opens com.model to javafx.fxml;
    exports com.model;
}

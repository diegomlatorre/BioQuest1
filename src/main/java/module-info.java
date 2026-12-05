module org.example.bioquest {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    opens org.example.bioquest to javafx.fxml;
    opens org.example.bioquest.controller to javafx.fxml;

    exports org.example.bioquest;
    exports org.example.bioquest.controller;
    exports org.example.bioquest.util;
    exports modelo;
    exports logica;
}

module org.example.geometryproject {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    exports org.example.geometryproject;
    exports org.example.geometryproject.controller;
    exports org.example.geometryproject.core;
    exports org.example.geometryproject.utilities;
    exports org.example.geometryproject.main;

    opens org.example.geometryproject to javafx.fxml, javafx.graphics;
    opens org.example.geometryproject.controller to javafx.fxml, javafx.graphics;
    opens org.example.geometryproject.core to javafx.fxml, javafx.graphics;
    opens org.example.geometryproject.utilities to javafx.fxml, javafx.graphics;
    opens org.example.geometryproject.main to javafx.fxml, javafx.graphics;

    opens css;
    opens fxml;
    opens music;
    opens textures;
}

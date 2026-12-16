module distribuidora.envases {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports app;
    opens app to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.base;
}
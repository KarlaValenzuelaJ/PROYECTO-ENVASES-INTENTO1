module distribuidora.envases {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports App;
    opens App to javafx.fxml;
    opens controller to javafx.fxml;
    opens model to javafx.base;
}
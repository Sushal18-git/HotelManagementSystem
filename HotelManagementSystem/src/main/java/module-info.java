module com.hotel {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;

    opens com.hotel to javafx.fxml, javafx.graphics;
    opens com.hotel.model to javafx.base, javafx.fxml;
    opens com.hotel.controller to javafx.fxml;
    opens com.hotel.dao to javafx.fxml;
    opens com.hotel.util to javafx.fxml;

    exports com.hotel;
    exports com.hotel.model;
    exports com.hotel.controller;
    exports com.hotel.dao;
    exports com.hotel.util;
}

module com.example.prolab {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.google.gson;

    opens com.example.prolab to javafx.fxml;
    exports com.example.prolab;
    exports com.example.prolab.service;
    exports com.example.prolab.model;
    exports com.example.prolab.utils;
}
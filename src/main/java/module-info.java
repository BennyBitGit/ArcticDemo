/**
 * Module description for the ArcticByte application.
 * "requires" lists the libraries we use, "opens" lets JavaFX look inside our packages.
 */
module arctic.warrior {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.microsoft.sqlserver.jdbc;

    // JavaFX must be able to start App
    exports se.lu.ics;

    // FXMLLoader must be able to fill in the @FXML fields of the controllers
    opens se.lu.ics.controllers to javafx.fxml;

    // PropertyValueFactory must be able to call the getters of the models
    opens se.lu.ics.models to javafx.base;
}

module com.hrms {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.xerial.sqlitejdbc;

    opens com.hrms.controller to javafx.fxml;
    opens com.hrms.model to javafx.base;
    exports com.hrms;
}

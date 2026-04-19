module com.example.module6assignment {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.module6assignment to javafx.fxml;
    exports com.example.module6assignment;
}
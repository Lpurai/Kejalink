package com.example.kejalink;
import javafx.application.Application;
import javafx.stage.Stage;
public class KejaLinkApplication extends Application {
    @Override
    public void start(Stage stage) {
        ViewSwitcher.setStage(stage);
        ViewSwitcher.switchTo("/com/example/kejalink/landlord/register.fxml");
    }
}

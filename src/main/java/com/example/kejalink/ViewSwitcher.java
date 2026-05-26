package com.example.kejalink;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.net.URL;

public class ViewSwitcher {
    private static Stage primaryStage;

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }
    public static void switchTo(String fxmlPath) {
        try {
            URL fxmlLocation = ViewSwitcher.class.getResource(fxmlPath);

            if (fxmlLocation == null) {
                System.out.println("⚠️ ERROR: Could not find FXML file at: " + fxmlPath);
                return;
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            System.out.println("Error switching scenes: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
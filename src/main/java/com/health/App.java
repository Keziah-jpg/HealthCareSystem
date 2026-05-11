package com.health;

import com.health.service.ReminderService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    private static Stage primaryStage;
    private static final ReminderService reminderService = new ReminderService();

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("HealthCare Management System");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        showLogin();
        stage.show();
        reminderService.start();
    }

    public static void showLogin() throws Exception {
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("login.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(
            App.class.getResource("styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setWidth(950);
        primaryStage.setHeight(620);
        primaryStage.setMaximized(false);
        primaryStage.centerOnScreen();
    }

    public static void showRegister() throws Exception {
        FXMLLoader loader = new FXMLLoader(
            App.class.getResource("register.fxml"));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(
            App.class.getResource("styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setWidth(950);
        primaryStage.setHeight(720);
        primaryStage.centerOnScreen();
    }

    public static void showDashboard(String role) throws Exception {
        String fxml = switch (role) {
            case "ADMIN"   -> "admin.fxml";
            case "DOCTOR"  -> "doctor.fxml";
            case "PATIENT" -> "patient.fxml";
            default -> throw new Exception("Unknown role");
        };
        FXMLLoader loader = new FXMLLoader(App.class.getResource(fxml));
        Scene scene = new Scene(loader.load());
        scene.getStylesheets().add(
            App.class.getResource("styles.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
    }

    public static Stage getPrimaryStage() { return primaryStage; }

    @Override
    public void stop() {
        reminderService.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

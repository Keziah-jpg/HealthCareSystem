package com.health.controller;

import com.health.App;
import com.health.dao.PatientDAO;
import com.health.model.Patient;
import com.health.service.PatientService;
import com.health.service.UserService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class RegisterController {

    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private DatePicker dobPicker;
    @FXML private ComboBox<String> genderCombo;
    @FXML private TextField phoneField;
    @FXML private Label statusLabel;

    private final UserService userService = new UserService();
    private final PatientService patientService = new PatientService();
    private final PatientDAO patientDAO = new PatientDAO();

    @FXML
    public void initialize() {
        genderCombo.setItems(FXCollections.observableArrayList(
            "Male", "Female", "Other"
        ));
    }

    @FXML
    public void handleRegister() {
        statusLabel.setText("");
        statusLabel.getStyleClass().removeAll("msg-error", "msg-success");

        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String gender   = genderCombo.getValue();
        String phone    = phoneField.getText().trim();

        try {
            // Validate
            if (fullName.isEmpty() || username.isEmpty() ||
                password.isEmpty() || phone.isEmpty()) {
                throw new Exception("Please fill in all fields.");
            }
            if (dobPicker.getValue() == null)
                throw new Exception("Please select your date of birth.");
            if (gender == null)
                throw new Exception("Please select your gender.");

            // Step 1: create user account
            userService.registerPatient(username, password);

            // Step 2: get generated user id
            int userId = userService.getUserIdByUsername(username);

            // Step 3: save patient profile
            Patient patient = new Patient();
            patient.setUserId(userId);
            patient.setFullName(fullName);
            patient.setDateOfBirth(dobPicker.getValue());
            patient.setGender(gender);
            patient.setPhone(phone);
            patient.setAddress("");

            patientService.registerPatient(patient);

            // Success
            statusLabel.getStyleClass().add("msg-success");
            statusLabel.setText("Account created! Redirecting to login...");

            // Short delay then go to login
            new Thread(() -> {
                try {
                    Thread.sleep(1500);
                    javafx.application.Platform.runLater(() -> {
                        try { App.showLogin(); }
                        catch (Exception e) { e.printStackTrace(); }
                    });
                } catch (InterruptedException ignored) {}
            }).start();

        } catch (Exception e) {
            statusLabel.getStyleClass().add("msg-error");
            statusLabel.setText(e.getMessage());
        }
    }

    @FXML
    public void goToLogin() {
        try {
            App.showLogin();
        } catch (Exception e) {
            statusLabel.setText("Could not load login page.");
        }
    }
}
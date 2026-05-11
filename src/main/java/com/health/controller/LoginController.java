package com.health.controller;

import com.health.App;
import com.health.dao.DoctorDAO;
import com.health.dao.PatientDAO;
import com.health.model.User;
import com.health.service.UserService;
import com.health.session.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private final UserService userService = new UserService();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    @FXML
    public void handleLogin() {
        errorLabel.setText("");
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            User user = userService.login(username, password);
            SessionManager session = SessionManager.getInstance();
            session.setCurrentUser(user);

            // Load role-specific profile into session
            if ("PATIENT".equals(user.getRole())) {
                session.setCurrentPatient(patientDAO.findByUserId(user.getId()));
            } else if ("DOCTOR".equals(user.getRole())) {
                session.setCurrentDoctor(doctorDAO.findByUserId(user.getId()));
            }

            App.showDashboard(user.getRole());

        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
        }
    }

    @FXML
    public void goToRegister() {
        try {
            App.showRegister();
        } catch (Exception e) {
            errorLabel.setText("Could not load registration page.");
        }
    }
}

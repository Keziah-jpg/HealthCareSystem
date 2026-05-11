package com.health.controller;

import com.health.App;
import com.health.model.Appointment;
import com.health.model.Doctor;
import com.health.model.HealthRecord;
import com.health.model.Patient;
import com.health.service.*;
import com.health.session.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalTime;
import java.util.List;

public class AdminController {

    @FXML private Label sidebarUsername;
    @FXML private VBox contentArea;

    private final UserService userService = new UserService();
    private final DoctorService doctorService = new DoctorService();
    private final PatientService patientService = new PatientService();
    private final AppointmentService appointmentService = new AppointmentService();
    private final HealthRecordService healthRecordService = new HealthRecordService();

    @FXML
    public void initialize() {
        sidebarUsername.setText(
            SessionManager.getInstance().getCurrentUser().getUsername());
        showHome();
    }

    // ── HOME ──
    @FXML
    public void showHome() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(24);

        Label title = new Label("Admin Dashboard 🛡");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");
        Label subtitle = new Label("System overview and quick actions");
        subtitle.setStyle("-fx-font-size:13px; -fx-text-fill:#64748B;");

        // Stats row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        try {
            List<Patient> patients = patientService.getAllPatients();
            List<Doctor> doctors = doctorService.getAllDoctors();
            List<Appointment> appointments = appointmentService.getAllAppointments();
            long scheduled = appointments.stream()
                    .filter(a -> "SCHEDULED".equals(a.getStatus())).count();

            statsRow.getChildren().addAll(
                createStatCard("👥", String.valueOf(patients.size()), "Patients",
                    "-fx-background-color:linear-gradient(to bottom right,#2563EB,#1D4ED8);"),
                createStatCard("🩺", String.valueOf(doctors.size()), "Doctors",
                    "-fx-background-color:linear-gradient(to bottom right,#10B981,#059669);"),
                createStatCard("📅", String.valueOf(scheduled), "Scheduled",
                    "-fx-background-color:linear-gradient(to bottom right,#8B5CF6,#7C3AED);"),
                createStatCard("📊", String.valueOf(appointments.size()), "Total Appts",
                    "-fx-background-color:linear-gradient(to bottom right,#F59E0B,#D97706);")
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Quick actions
        Label actionsTitle = new Label("Quick Actions");
        actionsTitle.setStyle("-fx-font-size:16px; -fx-font-weight:bold; " +
                "-fx-text-fill:#1E293B;");

        HBox actions = new HBox(12);

        Button regDocBtn = new Button("➕  Register Doctor");
        regDocBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-pref-height:42px; -fx-cursor:hand; -fx-font-weight:bold;");
        regDocBtn.setOnAction(e -> showRegisterDoctor());

        Button patientsBtn = new Button("👥  View Patients");
        patientsBtn.setStyle("-fx-background-color:#F1F5F9; -fx-text-fill:#475569; " +
                "-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-pref-height:42px; -fx-cursor:hand; -fx-font-weight:bold;");
        patientsBtn.setOnAction(e -> showAllPatients());

        Button apptsBtn = new Button("📅  View Appointments");
        apptsBtn.setStyle("-fx-background-color:#F1F5F9; -fx-text-fill:#475569; " +
                "-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-pref-height:42px; -fx-cursor:hand; -fx-font-weight:bold;");
        apptsBtn.setOnAction(e -> showAllAppointments());

        actions.getChildren().addAll(regDocBtn, patientsBtn, apptsBtn);
        contentArea.getChildren().addAll(title, subtitle, statsRow,
                actionsTitle, actions);
    }

    // ── REGISTER DOCTOR ──
    @FXML
    public void showRegisterDoctor() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("Register New Doctor");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        VBox card = new VBox(14);
        card.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); " +
                "-fx-padding:28;");
        card.setMaxWidth(560);

        // Account details section
        Label accountTitle = new Label("Login Credentials");
        accountTitle.setStyle("-fx-font-size:14px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");

        HBox credRow = new HBox(12);
        VBox userBox = new VBox(6);
        Label userLabel = new Label("Username");
        userLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        TextField usernameField = createField("e.g. dr.johnson");
        userBox.getChildren().addAll(userLabel, usernameField);

        VBox passBox = new VBox(6);
        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Min 6 characters");
        passwordField.setStyle("-fx-background-color:#F8FAFC; -fx-border-color:#E2E8F0; " +
                "-fx-border-width:1.5; -fx-border-radius:8; -fx-background-radius:8; " +
                "-fx-pref-height:44px; -fx-padding:0 14; -fx-font-size:14px;");
        passwordField.setPrefWidth(240);
        passBox.getChildren().addAll(passLabel, passwordField);

        credRow.getChildren().addAll(userBox, passBox);

        // Profile details
        Label profileTitle = new Label("Doctor Profile");
        profileTitle.setStyle("-fx-font-size:14px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");

        HBox nameRow = new HBox(12);
        VBox nameBox = new VBox(6);
        Label nameLabel = new Label("Full Name");
        nameLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        TextField fullNameField = createField("e.g. Dr. Sarah Johnson");
        nameBox.getChildren().addAll(nameLabel, fullNameField);

        VBox phoneBox = new VBox(6);
        Label phoneLabel = new Label("Phone");
        phoneLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        TextField phoneField = createField("e.g. +237 6XX XXX XXX");
        phoneBox.getChildren().addAll(phoneLabel, phoneField);

        nameRow.getChildren().addAll(nameBox, phoneBox);

        // Specialization
        Label specLabel = new Label("Specialization");
        specLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        ComboBox<String> specCombo = new ComboBox<>();
        specCombo.setItems(FXCollections.observableArrayList(
            "General Medicine", "Cardiology", "Dermatology",
            "Neurology", "Orthopedics", "Pediatrics",
            "Gynecology", "Ophthalmology", "Psychiatry",
            "Radiology", "Surgery", "Urology"
        ));
        specCombo.setPromptText("Select specialization");
        specCombo.setMaxWidth(510);
        specCombo.setStyle("-fx-pref-height:44px;");

        // Available days
        Label daysLabel = new Label("Available Days");
        daysLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        TextField daysField = createField("e.g. Mon,Tue,Wed,Thu,Fri");

        // Working hours row
        HBox hoursRow = new HBox(12);

        VBox startBox = new VBox(6);
        Label startLabel = new Label("Start Time");
        startLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        ComboBox<String> startCombo = new ComboBox<>();
        startCombo.setItems(FXCollections.observableArrayList(
            "07:00","07:30","08:00","08:30","09:00","09:30","10:00"));
        startCombo.setPromptText("Start time");
        startCombo.setStyle("-fx-pref-height:44px;");
        startCombo.setPrefWidth(240);
        startBox.getChildren().addAll(startLabel, startCombo);

        VBox endBox = new VBox(6);
        Label endLabel = new Label("End Time");
        endLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; " +
                "-fx-text-fill:#374151;");
        ComboBox<String> endCombo = new ComboBox<>();
        endCombo.setItems(FXCollections.observableArrayList(
            "14:00","15:00","16:00","17:00","18:00","19:00","20:00"));
        endCombo.setPromptText("End time");
        endCombo.setStyle("-fx-pref-height:44px;");
        endCombo.setPrefWidth(240);
        endBox.getChildren().addAll(endLabel, endCombo);

        hoursRow.getChildren().addAll(startBox, endBox);

        // Status
        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(510);

        // Register button
        Button registerBtn = new Button("Register Doctor");
        registerBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:14px; -fx-font-weight:bold; -fx-background-radius:8; " +
                "-fx-pref-height:46px; -fx-cursor:hand;");
        registerBtn.setMaxWidth(510);

        registerBtn.setOnAction(e -> {
            statusLabel.setText("");
            try {
                String username = usernameField.getText().trim();
                String password = passwordField.getText();
                String fullName = fullNameField.getText().trim();
                String phone    = phoneField.getText().trim();
                String spec     = specCombo.getValue();
                String days     = daysField.getText().trim();
                String start    = startCombo.getValue();
                String end      = endCombo.getValue();

                if (username.isEmpty() || password.isEmpty() ||
                    fullName.isEmpty() || phone.isEmpty())
                    throw new Exception("Please fill all fields.");
                if (spec == null)
                    throw new Exception("Please select a specialization.");
                if (days.isEmpty())
                    throw new Exception("Please enter available days.");
                if (start == null || end == null)
                    throw new Exception("Please select working hours.");

                // Create user account
                userService.registerDoctor(username, password);
                int userId = userService.getUserIdByUsername(username);

                // Create doctor profile
                Doctor doctor = new Doctor();
                doctor.setUserId(userId);
                doctor.setFullName(fullName);
                doctor.setPhone(phone);
                doctor.setSpecialization(spec);
                doctor.setAvailableDays(days);
                doctor.setAvailableTimeStart(LocalTime.parse(start));
                doctor.setAvailableTimeEnd(LocalTime.parse(end));

                doctorService.registerDoctor(doctor);

                statusLabel.setStyle("-fx-text-fill:#10B981; -fx-font-size:13px;");
                statusLabel.setText("✔ Dr. " + fullName + " registered successfully!");

                // Clear form
                usernameField.clear();
                passwordField.clear();
                fullNameField.clear();
                phoneField.clear();
                specCombo.setValue(null);
                daysField.clear();
                startCombo.setValue(null);
                endCombo.setValue(null);

            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill:#EF4444; -fx-font-size:13px;");
                statusLabel.setText("✖ " + ex.getMessage());
            }
        });

        card.getChildren().addAll(
            accountTitle, credRow,
            new Separator(),
            profileTitle, nameRow,
            specLabel, specCombo,
            daysLabel, daysField,
            hoursRow, statusLabel, registerBtn
        );

        contentArea.getChildren().addAll(title, card);
    }

    // ── ALL PATIENTS ──
    @FXML
    public void showAllPatients() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("All Patients");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<Patient> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Patient, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameCol.setPrefWidth(200);

        TableColumn<Patient, String> dobCol = new TableColumn<>("Date of Birth");
        dobCol.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        dobCol.setPrefWidth(140);

        TableColumn<Patient, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));
        genderCol.setPrefWidth(100);

        TableColumn<Patient, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(160);

        TableColumn<Patient, String> addressCol = new TableColumn<>("Address");
        addressCol.setCellValueFactory(new PropertyValueFactory<>("address"));
        addressCol.setPrefWidth(200);

        table.getColumns().addAll(nameCol, dobCol, genderCol, phoneCol, addressCol);

        try {
            List<Patient> list = patientService.getAllPatients();
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── ALL DOCTORS ──
    @FXML
    public void showAllDoctors() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("All Doctors");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<Doctor> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Doctor, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        nameCol.setPrefWidth(200);

        TableColumn<Doctor, String> specCol = new TableColumn<>("Specialization");
        specCol.setCellValueFactory(new PropertyValueFactory<>("specialization"));
        specCol.setPrefWidth(180);

        TableColumn<Doctor, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneCol.setPrefWidth(160);

        TableColumn<Doctor, String> daysCol = new TableColumn<>("Available Days");
        daysCol.setCellValueFactory(new PropertyValueFactory<>("availableDays"));
        daysCol.setPrefWidth(160);

        TableColumn<Doctor, String> startCol = new TableColumn<>("Start Time");
        startCol.setCellValueFactory(new PropertyValueFactory<>("availableTimeStart"));
        startCol.setPrefWidth(110);

        TableColumn<Doctor, String> endCol = new TableColumn<>("End Time");
        endCol.setCellValueFactory(new PropertyValueFactory<>("availableTimeEnd"));
        endCol.setPrefWidth(110);

        table.getColumns().addAll(nameCol, specCol, phoneCol,
                daysCol, startCol, endCol);

        try {
            List<Doctor> list = doctorService.getAllDoctors();
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── ALL APPOINTMENTS ──
    @FXML
    public void showAllAppointments() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("All Appointments");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<Appointment> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        dateCol.setPrefWidth(120);

        TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));
        timeCol.setPrefWidth(100);

        TableColumn<Appointment, String> patientCol = new TableColumn<>("Patient");
        patientCol.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        patientCol.setPrefWidth(180);

        TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        doctorCol.setPrefWidth(180);

        TableColumn<Appointment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(180);

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);

        TableColumn<Appointment, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(120);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button cancelBtn = new Button("Cancel");
            {
                cancelBtn.setStyle("-fx-background-color:#EF4444; " +
                        "-fx-text-fill:white; -fx-background-radius:6; " +
                        "-fx-font-size:12px; -fx-cursor:hand;");
                cancelBtn.setOnAction(e -> {
                    Appointment appt = getTableView().getItems().get(getIndex());
                    try {
                        appointmentService.cancelAppointment(appt.getId());
                        showAllAppointments();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) { setGraphic(null); return; }
                Appointment appt = getTableView().getItems().get(getIndex());
                setGraphic("SCHEDULED".equals(appt.getStatus()) ? cancelBtn : null);
            }
        });

        table.getColumns().addAll(dateCol, timeCol, patientCol,
                doctorCol, reasonCol, statusCol, actionCol);

        try {
            List<Appointment> list = appointmentService.getAllAppointments();
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── ALL HEALTH RECORDS ──
    @FXML
    public void showAllHealthRecords() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("All Health Records");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<HealthRecord> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<HealthRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        dateCol.setPrefWidth(120);

        TableColumn<HealthRecord, String> patientCol = new TableColumn<>("Patient");
        patientCol.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        patientCol.setPrefWidth(180);

        TableColumn<HealthRecord, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        doctorCol.setPrefWidth(180);

        TableColumn<HealthRecord, String> diagnosisCol = new TableColumn<>("Diagnosis");
        diagnosisCol.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        diagnosisCol.setPrefWidth(200);

        TableColumn<HealthRecord, String> prescriptionCol = new TableColumn<>("Prescription");
        prescriptionCol.setCellValueFactory(new PropertyValueFactory<>("prescription"));
        prescriptionCol.setPrefWidth(180);

        table.getColumns().addAll(dateCol, patientCol, doctorCol,
                diagnosisCol, prescriptionCol);

        try {
            List<HealthRecord> list = healthRecordService.getAllRecords();
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── LOGOUT ──
    @FXML
    public void handleLogout() {
        SessionManager.getInstance().logout();
        try { App.showLogin(); }
        catch (Exception e) { e.printStackTrace(); }
    }

    // ── HELPERS ──
    private VBox createStatCard(String icon, String number,
                                String label, String style) {
        VBox card = new VBox(6);
        card.setStyle(style + " -fx-background-radius:12; -fx-padding:20; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.15),10,0,0,4);");
        card.setPrefWidth(170);
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size:26px;");
        Label numberLabel = new Label(number);
        numberLabel.setStyle("-fx-font-size:30px; -fx-font-weight:bold; " +
                "-fx-text-fill:white;");
        Label textLabel = new Label(label);
        textLabel.setStyle("-fx-font-size:12px; " +
                "-fx-text-fill:rgba(255,255,255,0.85);");

        card.getChildren().addAll(iconLabel, numberLabel, textLabel);
        return card;
    }

    private TextField createField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle("-fx-background-color:#F8FAFC; -fx-border-color:#E2E8F0; " +
                "-fx-border-width:1.5; -fx-border-radius:8; -fx-background-radius:8; " +
                "-fx-pref-height:44px; -fx-padding:0 14; -fx-font-size:14px;");
        field.setPrefWidth(240);
        return field;
    }
}

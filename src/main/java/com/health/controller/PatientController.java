package com.health.controller;

import com.health.App;
import com.health.model.Appointment;
import com.health.model.Doctor;
import com.health.model.HealthRecord;
import com.health.model.Patient;
import com.health.service.AppointmentService;
import com.health.service.DoctorService;
import com.health.service.HealthRecordService;
import com.health.service.PatientService;
import com.health.session.SessionManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.time.LocalTime;
import java.util.List;

public class PatientController {

    @FXML private Label sidebarUsername;
    @FXML private VBox contentArea;

    private final AppointmentService appointmentService = new AppointmentService();
    private final DoctorService doctorService = new DoctorService();
    private final HealthRecordService healthRecordService = new HealthRecordService();
    private final PatientService patientService = new PatientService();

    private Patient currentPatient;

    @FXML
    public void initialize() {
        currentPatient = SessionManager.getInstance().getCurrentPatient();
        sidebarUsername.setText(currentPatient.getFullName());
        showHome();
    }

    // ── HOME ──
    @FXML
    public void showHome() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(24);

        // Page title
        Label title = new Label("Welcome, " + currentPatient.getFullName() + " 👋");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");
        Label subtitle = new Label("Here's an overview of your health activity");
        subtitle.setStyle("-fx-font-size:13px; -fx-text-fill:#64748B;");

        // Stats row
        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        try {
            List<Appointment> appointments = appointmentService
                    .getAppointmentsByPatient(currentPatient.getId());
            List<HealthRecord> records = healthRecordService
                    .getRecordsByPatient(currentPatient.getId());

            long scheduled = appointments.stream()
                    .filter(a -> "SCHEDULED".equals(a.getStatus())).count();
            long completed = appointments.stream()
                    .filter(a -> "COMPLETED".equals(a.getStatus())).count();

            statsRow.getChildren().addAll(
                createStatCard("📅", String.valueOf(scheduled),
                        "Upcoming", "-fx-background-color: linear-gradient(to bottom right,#2563EB,#1D4ED8);"),
                createStatCard("✅", String.valueOf(completed),
                        "Completed", "-fx-background-color: linear-gradient(to bottom right,#10B981,#059669);"),
                createStatCard("📋", String.valueOf(records.size()),
                        "Health Records", "-fx-background-color: linear-gradient(to bottom right,#8B5CF6,#7C3AED);")
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Quick actions
        Label actionsTitle = new Label("Quick Actions");
        actionsTitle.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        HBox actions = new HBox(12);
        Button bookBtn = new Button("📅  Book New Appointment");
        bookBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:13px; -fx-background-radius:8; -fx-pref-height:42px; " +
                "-fx-cursor:hand; -fx-font-weight:bold;");
        bookBtn.setOnAction(e -> showBookAppointment());

        Button recordsBtn = new Button("📋  View Health Records");
        recordsBtn.setStyle("-fx-background-color:#F1F5F9; -fx-text-fill:#475569; " +
                "-fx-font-size:13px; -fx-background-radius:8; -fx-pref-height:42px; " +
                "-fx-cursor:hand; -fx-font-weight:bold;");
        recordsBtn.setOnAction(e -> showHealthRecords());

        actions.getChildren().addAll(bookBtn, recordsBtn);
        contentArea.getChildren().addAll(title, subtitle, statsRow, actionsTitle, actions);
    }

    // ── BOOK APPOINTMENT ──
    @FXML
    public void showBookAppointment() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("Book an Appointment");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        // Form card
        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); -fx-padding:24;");
        card.setMaxWidth(550);

        // Doctor selector
        Label docLabel = new Label("Select Doctor");
        docLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        ComboBox<String> doctorCombo = new ComboBox<>();
        doctorCombo.setPromptText("Choose a doctor");
        doctorCombo.setMaxWidth(500);
        doctorCombo.setStyle("-fx-pref-height:44px; -fx-font-size:13px;");

        List<Doctor> doctors;
        try {
            doctors = doctorService.getAllDoctors();
            for (Doctor d : doctors) {
                doctorCombo.getItems().add(d.getId() + " - Dr. " +
                        d.getFullName() + " (" + d.getSpecialization() + ")");
            }
        } catch (Exception e) {
            doctors = List.of();
        }
        final List<Doctor> finalDoctors = doctors;

        // Date
        Label dateLabel = new Label("Appointment Date");
        dateLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        DatePicker datePicker = new DatePicker();
        datePicker.setMaxWidth(500);
        datePicker.setStyle("-fx-pref-height:44px;");

        // Time
        Label timeLabel = new Label("Appointment Time");
        timeLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        ComboBox<String> timeCombo = new ComboBox<>();
        timeCombo.setItems(FXCollections.observableArrayList(
                "08:00","08:30","09:00","09:30","10:00","10:30",
                "11:00","11:30","13:00","13:30","14:00","14:30",
                "15:00","15:30","16:00","16:30"
        ));
        timeCombo.setPromptText("Select time slot");
        timeCombo.setMaxWidth(500);
        timeCombo.setStyle("-fx-pref-height:44px;");

        // Reason
        Label reasonLabel = new Label("Reason for Visit");
        reasonLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        TextArea reasonField = new TextArea();
        reasonField.setPromptText("Describe your symptoms or reason for the visit...");
        reasonField.setPrefRowCount(3);
        reasonField.setMaxWidth(500);
        reasonField.setStyle("-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-border-radius:8; -fx-border-color:#E2E8F0;");

        // Status label
        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(500);

        // Book button
        Button bookBtn = new Button("Confirm Booking");
        bookBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:14px; -fx-font-weight:bold; -fx-background-radius:8; " +
                "-fx-pref-height:46px; -fx-cursor:hand;");
        bookBtn.setMaxWidth(500);

        bookBtn.setOnAction(e -> {
            statusLabel.setText("");
            try {
                if (doctorCombo.getValue() == null)
                    throw new Exception("Please select a doctor.");
                if (datePicker.getValue() == null)
                    throw new Exception("Please select a date.");
                if (timeCombo.getValue() == null)
                    throw new Exception("Please select a time slot.");
                if (reasonField.getText().trim().isEmpty())
                    throw new Exception("Please provide a reason for the visit.");

                int doctorId = Integer.parseInt(
                        doctorCombo.getValue().split(" - ")[0]);

                Appointment appt = new Appointment();
                appt.setPatientId(currentPatient.getId());
                appt.setDoctorId(doctorId);
                appt.setAppointmentDate(datePicker.getValue());
                appt.setAppointmentTime(LocalTime.parse(timeCombo.getValue()));
                appt.setReason(reasonField.getText().trim());

                appointmentService.bookAppointment(appt);
                statusLabel.setStyle("-fx-text-fill:#10B981; -fx-font-size:13px;");
                statusLabel.setText("✔ Appointment booked successfully!");

                doctorCombo.setValue(null);
                datePicker.setValue(null);
                timeCombo.setValue(null);
                reasonField.clear();

            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill:#EF4444; -fx-font-size:13px;");
                statusLabel.setText("✖ " + ex.getMessage());
            }
        });

        card.getChildren().addAll(docLabel, doctorCombo, dateLabel, datePicker,
                timeLabel, timeCombo, reasonLabel, reasonField, statusLabel, bookBtn);
        contentArea.getChildren().addAll(title, card);
    }

    // ── MY APPOINTMENTS ──
    @FXML
    public void showMyAppointments() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("My Appointments");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<Appointment> table = new TableView<>();
        table.setStyle("-fx-background-color:white; -fx-background-radius:12;");
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        dateCol.setPrefWidth(120);

        TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));
        timeCol.setPrefWidth(100);

        TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        doctorCol.setPrefWidth(180);

        TableColumn<Appointment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(200);

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);

        TableColumn<Appointment, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(120);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button cancelBtn = new Button("Cancel");
            {
                cancelBtn.setStyle("-fx-background-color:#EF4444; -fx-text-fill:white; " +
                        "-fx-background-radius:6; -fx-font-size:12px; -fx-cursor:hand;");
                cancelBtn.setOnAction(e -> {
                    Appointment appt = getTableView().getItems().get(getIndex());
                    if ("SCHEDULED".equals(appt.getStatus())) {
                        try {
                            appointmentService.cancelAppointment(appt.getId());
                            showMyAppointments();
                        } catch (Exception ex) {
                            ex.printStackTrace();
                        }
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

        table.getColumns().addAll(dateCol, timeCol, doctorCol,
                reasonCol, statusCol, actionCol);

        try {
            List<Appointment> list = appointmentService
                    .getAppointmentsByPatient(currentPatient.getId());
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── HEALTH RECORDS ──
    @FXML
    public void showHealthRecords() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("My Health Records");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<HealthRecord> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<HealthRecord, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        dateCol.setPrefWidth(120);

        TableColumn<HealthRecord, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        doctorCol.setPrefWidth(180);

        TableColumn<HealthRecord, String> diagnosisCol = new TableColumn<>("Diagnosis");
        diagnosisCol.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        diagnosisCol.setPrefWidth(200);

        TableColumn<HealthRecord, String> prescriptionCol = new TableColumn<>("Prescription");
        prescriptionCol.setCellValueFactory(new PropertyValueFactory<>("prescription"));
        prescriptionCol.setPrefWidth(200);

        TableColumn<HealthRecord, String> notesCol = new TableColumn<>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<>("notes"));
        notesCol.setPrefWidth(180);

        table.getColumns().addAll(dateCol, doctorCol,
                diagnosisCol, prescriptionCol, notesCol);

        try {
            List<HealthRecord> records = healthRecordService
                    .getRecordsByPatient(currentPatient.getId());
            table.setItems(FXCollections.observableArrayList(records));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── MY PROFILE ──
    @FXML
    public void showProfile() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("My Profile");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); -fx-padding:28;");
        card.setMaxWidth(500);

        TextField nameField = createProfileField("Full Name", currentPatient.getFullName());
        TextField phoneField = createProfileField("Phone", currentPatient.getPhone());
        TextField addressField = createProfileField("Address",
                currentPatient.getAddress() != null ? currentPatient.getAddress() : "");

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);

        Button saveBtn = new Button("Save Changes");
        saveBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:14px; -fx-font-weight:bold; -fx-background-radius:8; " +
                "-fx-pref-height:44px; -fx-cursor:hand;");
        saveBtn.setMaxWidth(500);

        saveBtn.setOnAction(e -> {
            try {
                currentPatient.setFullName(nameField.getText().trim());
                currentPatient.setPhone(phoneField.getText().trim());
                currentPatient.setAddress(addressField.getText().trim());
                patientService.updatePatient(currentPatient);
                statusLabel.setStyle("-fx-text-fill:#10B981; -fx-font-size:13px;");
                statusLabel.setText("✔ Profile updated successfully!");
                sidebarUsername.setText(currentPatient.getFullName());
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill:#EF4444; -fx-font-size:13px;");
                statusLabel.setText("✖ " + ex.getMessage());
            }
        });

        // Info rows
        card.getChildren().addAll(
                createInfoRow("Username",
                        SessionManager.getInstance().getCurrentUser().getUsername()),
                createInfoRow("Date of Birth",
                        currentPatient.getDateOfBirth().toString()),
                createInfoRow("Gender", currentPatient.getGender()),
                new Separator(),
                new Label("Edit Details") {{
                    setStyle("-fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");
                }},
                nameField, phoneField, addressField, statusLabel, saveBtn
        );

        contentArea.getChildren().addAll(title, card);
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
        card.setPrefWidth(160);
        card.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size:26px;");
        Label numberLabel = new Label(number);
        numberLabel.setStyle("-fx-font-size:30px; -fx-font-weight:bold; -fx-text-fill:white;");
        Label textLabel = new Label(label);
        textLabel.setStyle("-fx-font-size:12px; -fx-text-fill:rgba(255,255,255,0.85);");

        card.getChildren().addAll(iconLabel, numberLabel, textLabel);
        return card;
    }

    private TextField createProfileField(String label, String value) {
        TextField field = new TextField(value);
        field.setPromptText(label);
        field.setStyle("-fx-background-color:#F8FAFC; -fx-border-color:#E2E8F0; " +
                "-fx-border-width:1.5; -fx-border-radius:8; -fx-background-radius:8; " +
                "-fx-pref-height:44px; -fx-padding:0 14; -fx-font-size:14px;");
        field.setMaxWidth(500);
        return field;
    }

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-font-weight:bold; -fx-text-fill:#374151; " +
                "-fx-font-size:13px; -fx-min-width:120;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill:#64748B; -fx-font-size:13px;");
        row.getChildren().addAll(lbl, val);
        return row;
    }
}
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

import java.time.LocalTime;
import java.util.List;

public class DoctorController {

    @FXML private Label sidebarUsername;
    @FXML private VBox contentArea;

    private final AppointmentService appointmentService = new AppointmentService();
    private final HealthRecordService healthRecordService = new HealthRecordService();
    private final PatientService patientService = new PatientService();
    private final DoctorService doctorService = new DoctorService();

    private Doctor currentDoctor;

    @FXML
    public void initialize() {
        currentDoctor = SessionManager.getInstance().getCurrentDoctor();
        sidebarUsername.setText("Dr. " + currentDoctor.getFullName());
        showHome();
    }

    // ── HOME ──
    @FXML
    public void showHome() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(24);

        Label title = new Label("Welcome, Dr. " + currentDoctor.getFullName() + " 👋");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");
        Label subtitle = new Label(currentDoctor.getSpecialization() +
                " — Here's your activity overview");
        subtitle.setStyle("-fx-font-size:13px; -fx-text-fill:#64748B;");

        HBox statsRow = new HBox(16);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        try {
            List<Appointment> appointments = appointmentService
                    .getAppointmentsByDoctor(currentDoctor.getId());
            long scheduled = appointments.stream()
                    .filter(a -> "SCHEDULED".equals(a.getStatus())).count();
            long completed = appointments.stream()
                    .filter(a -> "COMPLETED".equals(a.getStatus())).count();
            long total = appointments.size();

            statsRow.getChildren().addAll(
                createStatCard("🗓", String.valueOf(scheduled), "Upcoming",
                        "-fx-background-color:linear-gradient(to bottom right,#2563EB,#1D4ED8);"),
                createStatCard("✅", String.valueOf(completed), "Completed",
                        "-fx-background-color:linear-gradient(to bottom right,#10B981,#059669);"),
                createStatCard("👥", String.valueOf(total), "Total Appointments",
                        "-fx-background-color:linear-gradient(to bottom right,#8B5CF6,#7C3AED);")
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Schedule info card
        VBox scheduleCard = new VBox(10);
        scheduleCard.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); -fx-padding:24;");
        scheduleCard.setMaxWidth(500);

        Label schedTitle = new Label("My Schedule");
        schedTitle.setStyle("-fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        scheduleCard.getChildren().addAll(
            schedTitle,
            createInfoRow("Specialization", currentDoctor.getSpecialization()),
            createInfoRow("Available Days",
                    currentDoctor.getAvailableDays() != null ?
                    currentDoctor.getAvailableDays() : "Not set"),
            createInfoRow("Working Hours",
                    currentDoctor.getAvailableTimeStart() + " - " +
                    currentDoctor.getAvailableTimeEnd())
        );

        // Quick actions
        Label actionsTitle = new Label("Quick Actions");
        actionsTitle.setStyle("-fx-font-size:16px; -fx-font-weight:bold; " +
                "-fx-text-fill:#1E293B;");

        HBox actions = new HBox(12);
        Button apptBtn = new Button("🗓  View Appointments");
        apptBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:13px; -fx-background-radius:8; -fx-pref-height:42px; " +
                "-fx-cursor:hand; -fx-font-weight:bold;");
        apptBtn.setOnAction(e -> showMyAppointments());

        Button recordBtn = new Button("📋  Add Health Record");
        recordBtn.setStyle("-fx-background-color:#F1F5F9; -fx-text-fill:#475569; " +
                "-fx-font-size:13px; -fx-background-radius:8; -fx-pref-height:42px; " +
                "-fx-cursor:hand; -fx-font-weight:bold;");
        recordBtn.setOnAction(e -> showAddHealthRecord());

        actions.getChildren().addAll(apptBtn, recordBtn);
        contentArea.getChildren().addAll(title, subtitle, statsRow,
                scheduleCard, actionsTitle, actions);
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

        TableColumn<Appointment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(200);

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);

        TableColumn<Appointment, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(130);
        actionCol.setCellFactory(col -> new TableCell<>() {
            final Button completeBtn = new Button("Complete");
            {
                completeBtn.setStyle("-fx-background-color:#10B981; -fx-text-fill:white; " +
                        "-fx-background-radius:6; -fx-font-size:12px; -fx-cursor:hand;");
                completeBtn.setOnAction(e -> {
                    Appointment appt = getTableView().getItems().get(getIndex());
                    try {
                        appointmentService.completeAppointment(appt.getId());
                        showMyAppointments();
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
                setGraphic("SCHEDULED".equals(appt.getStatus()) ? completeBtn : null);
            }
        });

        table.getColumns().addAll(dateCol, timeCol, patientCol,
                reasonCol, statusCol, actionCol);

        try {
            List<Appointment> list = appointmentService
                    .getAppointmentsByDoctor(currentDoctor.getId());
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── ADD HEALTH RECORD ──
    @FXML
    public void showAddHealthRecord() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("Add Health Record");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); -fx-padding:28;");
        card.setMaxWidth(560);

        // Patient selector
        Label patLabel = new Label("Select Patient");
        patLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        ComboBox<String> patientCombo = new ComboBox<>();
        patientCombo.setPromptText("Choose a patient");
        patientCombo.setMaxWidth(510);
        patientCombo.setStyle("-fx-pref-height:44px;");

        List<Patient> patients;
        try {
            patients = patientService.getAllPatients();
            for (Patient p : patients) {
                patientCombo.getItems().add(p.getId() + " - " + p.getFullName());
            }
        } catch (Exception e) {
            patients = List.of();
        }

        // Diagnosis
        Label diagLabel = new Label("Diagnosis");
        diagLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        TextArea diagField = new TextArea();
        diagField.setPromptText("Enter diagnosis...");
        diagField.setPrefRowCount(3);
        diagField.setMaxWidth(510);
        diagField.setStyle("-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-border-radius:8; -fx-border-color:#E2E8F0;");

        // Prescription
        Label presLabel = new Label("Prescription");
        presLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        TextArea presField = new TextArea();
        presField.setPromptText("Enter prescription...");
        presField.setPrefRowCount(3);
        presField.setMaxWidth(510);
        presField.setStyle("-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-border-radius:8; -fx-border-color:#E2E8F0;");

        // Notes
        Label notesLabel = new Label("Additional Notes");
        notesLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        TextArea notesField = new TextArea();
        notesField.setPromptText("Any additional notes...");
        notesField.setPrefRowCount(2);
        notesField.setMaxWidth(510);
        notesField.setStyle("-fx-font-size:13px; -fx-background-radius:8; " +
                "-fx-border-radius:8; -fx-border-color:#E2E8F0;");

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(510);

        Button saveBtn = new Button("Save Health Record");
        saveBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:14px; -fx-font-weight:bold; -fx-background-radius:8; " +
                "-fx-pref-height:46px; -fx-cursor:hand;");
        saveBtn.setMaxWidth(510);

        saveBtn.setOnAction(e -> {
            statusLabel.setText("");
            try {
                if (patientCombo.getValue() == null)
                    throw new Exception("Please select a patient.");
                if (diagField.getText().trim().isEmpty())
                    throw new Exception("Diagnosis is required.");

                int patientId = Integer.parseInt(
                        patientCombo.getValue().split(" - ")[0]);

                HealthRecord record = new HealthRecord();
                record.setPatientId(patientId);
                record.setDoctorId(currentDoctor.getId());
                record.setDiagnosis(diagField.getText().trim());
                record.setPrescription(presField.getText().trim());
                record.setNotes(notesField.getText().trim());

                healthRecordService.addRecord(record);
                statusLabel.setStyle("-fx-text-fill:#10B981; -fx-font-size:13px;");
                statusLabel.setText("✔ Health record saved successfully!");

                patientCombo.setValue(null);
                diagField.clear();
                presField.clear();
                notesField.clear();

            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill:#EF4444; -fx-font-size:13px;");
                statusLabel.setText("✖ " + ex.getMessage());
            }
        });

        card.getChildren().addAll(patLabel, patientCombo, diagLabel, diagField,
                presLabel, presField, notesLabel, notesField, statusLabel, saveBtn);
        contentArea.getChildren().addAll(title, card);
    }

    // ── MY PATIENTS ──
    @FXML
    public void showMyPatients() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("My Patients");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        TableView<Appointment> table = new TableView<>();
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Appointment, String> nameCol = new TableColumn<>("Patient Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        nameCol.setPrefWidth(220);

        TableColumn<Appointment, String> dateCol = new TableColumn<>("Last Visit");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        dateCol.setPrefWidth(140);

        TableColumn<Appointment, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("reason"));
        reasonCol.setPrefWidth(250);

        TableColumn<Appointment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(120);

        table.getColumns().addAll(nameCol, dateCol, reasonCol, statusCol);

        try {
            List<Appointment> list = appointmentService
                    .getAppointmentsByDoctor(currentDoctor.getId());
            table.setItems(FXCollections.observableArrayList(list));
        } catch (Exception e) {
            e.printStackTrace();
        }

        contentArea.getChildren().addAll(title, table);
    }

    // ── MY SCHEDULE ──
    @FXML
    public void showMySchedule() {
        contentArea.getChildren().clear();
        contentArea.setPadding(new Insets(30));
        contentArea.setSpacing(20);

        Label title = new Label("My Schedule");
        title.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        VBox card = new VBox(16);
        card.setStyle("-fx-background-color:white; -fx-background-radius:12; " +
                "-fx-effect:dropshadow(gaussian,rgba(0,0,0,0.08),12,0,0,2); -fx-padding:28;");
        card.setMaxWidth(500);

        Label cardTitle = new Label("Update Availability");
        cardTitle.setStyle("-fx-font-size:15px; -fx-font-weight:bold; -fx-text-fill:#1E293B;");

        // Available days
        Label daysLabel = new Label("Available Days");
        daysLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        TextField daysField = new TextField(
                currentDoctor.getAvailableDays() != null ?
                currentDoctor.getAvailableDays() : "");
        daysField.setPromptText("e.g. Mon,Tue,Wed,Thu,Fri");
        daysField.setStyle("-fx-background-color:#F8FAFC; -fx-border-color:#E2E8F0; " +
                "-fx-border-width:1.5; -fx-border-radius:8; -fx-background-radius:8; " +
                "-fx-pref-height:44px; -fx-padding:0 14; -fx-font-size:14px;");
        daysField.setMaxWidth(450);

        // Start time
        Label startLabel = new Label("Start Time");
        startLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        ComboBox<String> startCombo = new ComboBox<>();
        startCombo.setItems(FXCollections.observableArrayList(
                "07:00","07:30","08:00","08:30","09:00","09:30","10:00"));
        startCombo.setMaxWidth(450);
        startCombo.setStyle("-fx-pref-height:44px;");
        if (currentDoctor.getAvailableTimeStart() != null)
            startCombo.setValue(currentDoctor.getAvailableTimeStart().toString());

        // End time
        Label endLabel = new Label("End Time");
        endLabel.setStyle("-fx-font-size:13px; -fx-font-weight:bold; -fx-text-fill:#374151;");
        ComboBox<String> endCombo = new ComboBox<>();
        endCombo.setItems(FXCollections.observableArrayList(
                "14:00","15:00","16:00","17:00","18:00","19:00","20:00"));
        endCombo.setMaxWidth(450);
        endCombo.setStyle("-fx-pref-height:44px;");
        if (currentDoctor.getAvailableTimeEnd() != null)
            endCombo.setValue(currentDoctor.getAvailableTimeEnd().toString());

        Label statusLabel = new Label();

        Button saveBtn = new Button("Save Schedule");
        saveBtn.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white; " +
                "-fx-font-size:14px; -fx-font-weight:bold; -fx-background-radius:8; " +
                "-fx-pref-height:46px; -fx-cursor:hand;");
        saveBtn.setMaxWidth(450);

        saveBtn.setOnAction(e -> {
            try {
                if (daysField.getText().trim().isEmpty())
                    throw new Exception("Please enter available days.");
                if (startCombo.getValue() == null || endCombo.getValue() == null)
                    throw new Exception("Please select start and end times.");

                currentDoctor.setAvailableDays(daysField.getText().trim());
                currentDoctor.setAvailableTimeStart(
                        LocalTime.parse(startCombo.getValue()));
                currentDoctor.setAvailableTimeEnd(
                        LocalTime.parse(endCombo.getValue()));

                doctorService.updateDoctor(currentDoctor);
                statusLabel.setStyle("-fx-text-fill:#10B981; -fx-font-size:13px;");
                statusLabel.setText("✔ Schedule updated successfully!");
            } catch (Exception ex) {
                statusLabel.setStyle("-fx-text-fill:#EF4444; -fx-font-size:13px;");
                statusLabel.setText("✖ " + ex.getMessage());
            }
        });

        card.getChildren().addAll(cardTitle, daysLabel, daysField,
                startLabel, startCombo, endLabel, endCombo, statusLabel, saveBtn);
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
        card.setPrefWidth(180);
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

    private HBox createInfoRow(String label, String value) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label + ":");
        lbl.setStyle("-fx-font-weight:bold; -fx-text-fill:#374151; " +
                "-fx-font-size:13px; -fx-min-width:140;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill:#64748B; -fx-font-size:13px;");
        row.getChildren().addAll(lbl, val);
        return row;
    }
}

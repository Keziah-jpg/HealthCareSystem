package com.health.service;

import com.health.model.Appointment;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ReminderService {

    private final ScheduledExecutorService scheduler =
        Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "reminder-thread");
            t.setDaemon(true);
            return t;
        });

    private final AppointmentService appointmentService = new AppointmentService();

    public void start() {
        // Runs every 60 seconds
        scheduler.scheduleAtFixedRate(this::checkReminders, 0, 60, TimeUnit.SECONDS);
        System.out.println("[ReminderService] Started on background thread.");
    }

    private void checkReminders() {
        try {
            LocalDate tomorrow = LocalDate.now().plusDays(1);
            List<Appointment> appointments = appointmentService.getAppointmentsForDate(tomorrow);

            if (!appointments.isEmpty()) {
                // Must update JavaFX UI from the JavaFX thread
                Platform.runLater(() -> {
                    Alert alert = new Alert(AlertType.INFORMATION);
                    alert.setTitle("Appointment Reminder");
                    alert.setHeaderText("You have " + appointments.size() +
                        " appointment(s) scheduled for tomorrow.");
                    alert.setContentText("Check your dashboard for details.");
                    alert.show();
                });
            }
        } catch (Exception e) {
            System.err.println("[ReminderService] Error: " + e.getMessage());
        }
    }

    public void stop() {
        scheduler.shutdownNow();
        System.out.println("[ReminderService] Stopped.");
    }
}

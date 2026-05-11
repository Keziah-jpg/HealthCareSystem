package com.health.service;

import com.health.dao.AppointmentDAO;
import com.health.model.Appointment;
import java.time.LocalDate;
import java.util.List;

public class AppointmentService {

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    public void bookAppointment(Appointment appt) throws Exception {
        if (appt.getAppointmentDate() == null)
            throw new Exception("Please select a date.");
        if (appt.getAppointmentTime() == null)
            throw new Exception("Please select a time.");
        if (appt.getAppointmentDate().isBefore(LocalDate.now()))
            throw new Exception("Cannot book appointments in the past.");
        if (appt.getReason() == null || appt.getReason().trim().isEmpty())
            throw new Exception("Please provide a reason for the visit.");
        if (appointmentDAO.hasConflict(
                appt.getDoctorId(),
                appt.getAppointmentDate(),
                appt.getAppointmentTime()))
            throw new Exception("That doctor already has an appointment at this time. Please choose another slot.");

        if (!appointmentDAO.save(appt))
            throw new Exception("Failed to book appointment.");
    }

    public void cancelAppointment(int appointmentId) throws Exception {
        if (!appointmentDAO.updateStatus(appointmentId, "CANCELLED"))
            throw new Exception("Failed to cancel appointment.");
    }

    public void completeAppointment(int appointmentId) throws Exception {
        if (!appointmentDAO.updateStatus(appointmentId, "COMPLETED"))
            throw new Exception("Failed to mark appointment as completed.");
    }

    public List<Appointment> getAppointmentsByPatient(int patientId) throws Exception {
        return appointmentDAO.findByPatientId(patientId);
    }

    public List<Appointment> getAppointmentsByDoctor(int doctorId) throws Exception {
        return appointmentDAO.findByDoctorId(doctorId);
    }

    public List<Appointment> getAllAppointments() throws Exception {
        return appointmentDAO.findAll();
    }

    public List<Appointment> getAppointmentsForDate(LocalDate date) throws Exception {
        return appointmentDAO.findUpcomingByDate(date);
    }
}

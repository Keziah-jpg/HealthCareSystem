package com.health.dao;

import com.health.model.Appointment;
import com.health.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    public boolean save(Appointment appt) throws SQLException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, appt.getPatientId());
        stmt.setInt(2, appt.getDoctorId());
        stmt.setDate(3, Date.valueOf(appt.getAppointmentDate()));
        stmt.setTime(4, Time.valueOf(appt.getAppointmentTime()));
        stmt.setString(5, appt.getReason());
        return stmt.executeUpdate() > 0;
    }

    public boolean hasConflict(int doctorId, LocalDate date, java.time.LocalTime time) throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments WHERE doctor_id=? AND appointment_date=? AND appointment_time=? AND status='SCHEDULED'";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, doctorId);
        stmt.setDate(2, Date.valueOf(date));
        stmt.setTime(3, Time.valueOf(time));
        ResultSet rs = stmt.executeQuery();
        rs.next();
        return rs.getInt(1) > 0;
    }

    public boolean updateStatus(int id, String status) throws SQLException {
        String sql = "UPDATE appointments SET status=? WHERE id=?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, status);
        stmt.setInt(2, id);
        return stmt.executeUpdate() > 0;
    }

    public List<Appointment> findByPatientId(int patientId) throws SQLException {
        String sql = "SELECT a.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE a.patient_id = ? ORDER BY a.appointment_date, a.appointment_time";
        return executeQuery(sql, patientId);
    }

    public List<Appointment> findByDoctorId(int doctorId) throws SQLException {
        String sql = "SELECT a.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE a.doctor_id = ? ORDER BY a.appointment_date, a.appointment_time";
        return executeQuery(sql, doctorId);
    }

    public List<Appointment> findAll() throws SQLException {
        String sql = "SELECT a.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "ORDER BY a.appointment_date, a.appointment_time";
        return executeQuery(sql, -1);
    }

    public List<Appointment> findUpcomingByDate(LocalDate date) throws SQLException {
        String sql = "SELECT a.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE a.appointment_date = ? AND a.status = 'SCHEDULED'";
        List<Appointment> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setDate(1, Date.valueOf(date));
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private List<Appointment> executeQuery(String sql, int id) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        if (id != -1) stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        a.setAppointmentDate(rs.getDate("appointment_date").toLocalDate());
        a.setAppointmentTime(rs.getTime("appointment_time").toLocalTime());
        a.setStatus(rs.getString("status"));
        a.setReason(rs.getString("reason"));
        a.setPatientName(rs.getString("patient_name"));
        a.setDoctorName(rs.getString("doctor_name"));
        return a;
    }
}

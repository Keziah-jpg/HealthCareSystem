package com.health.dao;

import com.health.model.HealthRecord;
import com.health.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HealthRecordDAO {

    public boolean save(HealthRecord record) throws SQLException {
        String sql = "INSERT INTO health_records (patient_id, doctor_id, record_date, diagnosis, prescription, notes) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, record.getPatientId());
        stmt.setInt(2, record.getDoctorId());
        stmt.setDate(3, Date.valueOf(record.getRecordDate()));
        stmt.setString(4, record.getDiagnosis());
        stmt.setString(5, record.getPrescription());
        stmt.setString(6, record.getNotes());
        return stmt.executeUpdate() > 0;
    }

    public List<HealthRecord> findByPatientId(int patientId) throws SQLException {
        String sql = "SELECT hr.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM health_records hr " +
                     "JOIN patients p ON hr.patient_id = p.id " +
                     "JOIN doctors d ON hr.doctor_id = d.id " +
                     "WHERE hr.patient_id = ? ORDER BY hr.record_date DESC";
        List<HealthRecord> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patientId);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public List<HealthRecord> findAll() throws SQLException {
        String sql = "SELECT hr.*, p.full_name as patient_name, d.full_name as doctor_name " +
                     "FROM health_records hr " +
                     "JOIN patients p ON hr.patient_id = p.id " +
                     "JOIN doctors d ON hr.doctor_id = d.id " +
                     "ORDER BY hr.record_date DESC";
        List<HealthRecord> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    private HealthRecord mapRow(ResultSet rs) throws SQLException {
        HealthRecord hr = new HealthRecord();
        hr.setId(rs.getInt("id"));
        hr.setPatientId(rs.getInt("patient_id"));
        hr.setDoctorId(rs.getInt("doctor_id"));
        hr.setRecordDate(rs.getDate("record_date").toLocalDate());
        hr.setDiagnosis(rs.getString("diagnosis"));
        hr.setPrescription(rs.getString("prescription"));
        hr.setNotes(rs.getString("notes"));
        hr.setPatientName(rs.getString("patient_name"));
        hr.setDoctorName(rs.getString("doctor_name"));
        return hr;
    }
}
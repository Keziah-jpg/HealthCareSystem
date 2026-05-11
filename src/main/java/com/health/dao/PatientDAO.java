package com.health.dao;

import com.health.model.Patient;
import com.health.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public boolean save(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (user_id, full_name, date_of_birth, gender, phone, address) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, patient.getUserId());
        stmt.setString(2, patient.getFullName());
        stmt.setDate(3, Date.valueOf(patient.getDateOfBirth()));
        stmt.setString(4, patient.getGender());
        stmt.setString(5, patient.getPhone());
        stmt.setString(6, patient.getAddress());
        return stmt.executeUpdate() > 0;
    }

    public Patient findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM patients WHERE user_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            Patient p = new Patient();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setFullName(rs.getString("full_name"));
            p.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
            p.setGender(rs.getString("gender"));
            p.setPhone(rs.getString("phone"));
            p.setAddress(rs.getString("address"));
            return p;
        }
        return null;
    }

    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT * FROM patients";
        List<Patient> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();

        while (rs.next()) {
            Patient p = new Patient();
            p.setId(rs.getInt("id"));
            p.setUserId(rs.getInt("user_id"));
            p.setFullName(rs.getString("full_name"));
            p.setDateOfBirth(rs.getDate("date_of_birth").toLocalDate());
            p.setGender(rs.getString("gender"));
            p.setPhone(rs.getString("phone"));
            p.setAddress(rs.getString("address"));
            list.add(p);
        }
        return list;
    }

    public boolean update(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET full_name=?, date_of_birth=?, gender=?, phone=?, address=? WHERE id=?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, patient.getFullName());
        stmt.setDate(2, Date.valueOf(patient.getDateOfBirth()));
        stmt.setString(3, patient.getGender());
        stmt.setString(4, patient.getPhone());
        stmt.setString(5, patient.getAddress());
        stmt.setInt(6, patient.getId());
        return stmt.executeUpdate() > 0;
    }
}

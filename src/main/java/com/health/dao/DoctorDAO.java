package com.health.dao;

import com.health.model.Doctor;
import com.health.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    public boolean save(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctors (user_id, full_name, specialization, phone, available_days, available_time_start, available_time_end) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, doctor.getUserId());
        stmt.setString(2, doctor.getFullName());
        stmt.setString(3, doctor.getSpecialization());
        stmt.setString(4, doctor.getPhone());
        stmt.setString(5, doctor.getAvailableDays());
        stmt.setTime(6, Time.valueOf(doctor.getAvailableTimeStart()));
        stmt.setTime(7, Time.valueOf(doctor.getAvailableTimeEnd()));
        return stmt.executeUpdate() > 0;
    }

    public Doctor findByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM doctors WHERE user_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, userId);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) return mapRow(rs);
        return null;
    }

    public List<Doctor> findAll() throws SQLException {
        String sql = "SELECT * FROM doctors";
        List<Doctor> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()) list.add(mapRow(rs));
        return list;
    }

    public boolean update(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctors SET full_name=?, specialization=?, phone=?, available_days=?, available_time_start=?, available_time_end=? WHERE id=?";
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, doctor.getFullName());
        stmt.setString(2, doctor.getSpecialization());
        stmt.setString(3, doctor.getPhone());
        stmt.setString(4, doctor.getAvailableDays());
        stmt.setTime(5, Time.valueOf(doctor.getAvailableTimeStart()));
        stmt.setTime(6, Time.valueOf(doctor.getAvailableTimeEnd()));
        stmt.setInt(7, doctor.getId());
        return stmt.executeUpdate() > 0;
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setId(rs.getInt("id"));
        d.setUserId(rs.getInt("user_id"));
        d.setFullName(rs.getString("full_name"));
        d.setSpecialization(rs.getString("specialization"));
        d.setPhone(rs.getString("phone"));
        d.setAvailableDays(rs.getString("available_days"));
        d.setAvailableTimeStart(rs.getTime("available_time_start").toLocalTime());
        d.setAvailableTimeEnd(rs.getTime("available_time_end").toLocalTime());
        return d;
    }
}
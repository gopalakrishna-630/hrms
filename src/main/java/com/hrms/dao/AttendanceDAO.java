package com.hrms.dao;

import com.hrms.model.Attendance;
import com.hrms.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    public void markAttendance(Attendance attendance) throws SQLException {
        String sql = "INSERT INTO attendance (employee_id, date, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, attendance.getEmployeeId());
            pstmt.setString(2, attendance.getDate());
            pstmt.setString(3, attendance.getStatus());
            pstmt.executeUpdate();
        }
    }

    public List<Attendance> getAllAttendance() throws SQLException {
        List<Attendance> records = new ArrayList<>();
        String sql = "SELECT a.id, a.employee_id, e.name, a.date, a.status " +
                     "FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.id";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                records.add(new Attendance(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getString("name"),
                        rs.getString("date"),
                        rs.getString("status")
                ));
            }
        }
        return records;
    }
    
    public int getAttendanceCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM attendance WHERE status = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public int getAttendanceCountByStatusAndDate(String status, String date) throws SQLException {
        String sql = "SELECT COUNT(a.id) AS total FROM attendance a JOIN employees e ON a.employee_id = e.id WHERE a.status = ? AND a.date = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, date);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total");
                }
            }
        }
        return 0;
    }

    public java.util.Map<String, Integer> getAttendanceStats() throws SQLException {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        String sql = "SELECT status, COUNT(*) as count FROM attendance GROUP BY status";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("status"), rs.getInt("count"));
            }
        }
        return map;
    }

    public boolean isAttendancePosted(String date) throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM attendance WHERE date = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, date);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("total") > 0;
                }
            }
        }
        return false;
    }
}

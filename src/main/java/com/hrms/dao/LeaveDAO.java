package com.hrms.dao;

import com.hrms.model.Leave;
import com.hrms.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {
    public void applyLeave(Leave leave) throws SQLException {
        String sql = "INSERT INTO leaves (employee_id, leave_type, start_date, end_date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, leave.getEmployeeId());
            pstmt.setString(2, leave.getLeaveType());
            pstmt.setString(3, leave.getStartDate());
            pstmt.setString(4, leave.getEndDate());
            pstmt.setString(5, leave.getStatus());
            pstmt.executeUpdate();
        }
    }

    public void updateLeaveStatus(int id, String status) throws SQLException {
        String sql = "UPDATE leaves SET status=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();
        }
    }

    public List<Leave> getAllLeaves() throws SQLException {
        List<Leave> leaves = new ArrayList<>();
        String sql = "SELECT l.id, l.employee_id, e.name, l.leave_type, l.start_date, l.end_date, l.status " +
                     "FROM leaves l " +
                     "JOIN employees e ON l.employee_id = e.id";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                leaves.add(new Leave(
                        rs.getInt("id"),
                        rs.getInt("employee_id"),
                        rs.getString("name"),
                        rs.getString("leave_type"),
                        rs.getString("start_date"),
                        rs.getString("end_date"),
                        rs.getString("status")
                ));
            }
        }
        return leaves;
    }

    public int getLeaveCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(l.id) AS total FROM leaves l JOIN employees e ON l.employee_id = e.id WHERE l.status = ?";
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
}

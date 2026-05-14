package com.hrms.dao;

import com.hrms.model.Employee;
import com.hrms.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public void addEmployee(Employee emp) throws SQLException {
        String sql = "INSERT INTO employees (name, department, designation, contact) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getDepartment());
            pstmt.setString(3, emp.getDesignation());
            pstmt.setString(4, emp.getContact());
            pstmt.executeUpdate();
        }
    }

    public void updateEmployee(Employee emp) throws SQLException {
        String sql = "UPDATE employees SET name=?, department=?, designation=?, contact=? WHERE id=?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getDepartment());
            pstmt.setString(3, emp.getDesignation());
            pstmt.setString(4, emp.getContact());
            pstmt.setInt(5, emp.getId());
            pstmt.executeUpdate();
        }
    }

    public void deleteEmployee(int id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection()) {
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM attendance WHERE employee_id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM leaves WHERE employee_id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM employees WHERE id = ?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
        }
    }

    public List<Employee> getAllEmployees() throws SQLException {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, (SELECT COUNT(*) FROM attendance a WHERE a.employee_id = e.id AND a.status = 'Absent (Punished)') as punished_count FROM employees e";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Employee emp = new Employee(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department"),
                        rs.getString("designation"),
                        rs.getString("contact")
                );
                emp.setPunished(rs.getInt("punished_count") > 0);
                employees.add(emp);
            }
        }
        return employees;
    }
    
    public int getTotalEmployeesCount() throws SQLException {
        String sql = "SELECT COUNT(*) AS total FROM employees";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        }
        return 0;
    }

    public java.util.Map<String, Integer> getEmployeeCountByDepartment() throws SQLException {
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        String sql = "SELECT department, COUNT(*) as count FROM employees GROUP BY department";
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                map.put(rs.getString("department"), rs.getInt("count"));
            }
        }
        return map;
    }
}

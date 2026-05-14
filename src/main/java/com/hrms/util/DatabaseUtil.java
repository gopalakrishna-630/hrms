package com.hrms.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseUtil {
    private static final String DB_URL = "jdbc:sqlite:hrms.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Create Employees Table
            String createEmployeesTable = "CREATE TABLE IF NOT EXISTS employees (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL," +
                    "department TEXT," +
                    "designation TEXT," +
                    "contact TEXT" +
                    ");";
            stmt.execute(createEmployeesTable);

            // Create Attendance Table
            String createAttendanceTable = "CREATE TABLE IF NOT EXISTS attendance (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "employee_id INTEGER," +
                    "date TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "FOREIGN KEY (employee_id) REFERENCES employees(id)" +
                    ");";
            stmt.execute(createAttendanceTable);

            // Create Leaves Table
            String createLeavesTable = "CREATE TABLE IF NOT EXISTS leaves (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "employee_id INTEGER," +
                    "leave_type TEXT NOT NULL," +
                    "start_date TEXT NOT NULL," +
                    "end_date TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "FOREIGN KEY (employee_id) REFERENCES employees(id)" +
                    ");";
            stmt.execute(createLeavesTable);

        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error initializing database: " + e.getMessage());
        }
    }
}

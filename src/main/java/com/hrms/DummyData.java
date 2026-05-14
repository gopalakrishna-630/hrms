package com.hrms;

import com.hrms.util.DatabaseUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class DummyData {
    public static void main(String[] args) {
        String[] names = {"Alice Smith", "Bob Johnson", "Charlie Davis", "Diana Evans", "Ethan Harris",
                          "Fiona Clark", "George Lewis", "Hannah Walker", "Ian Hall", "Julia Young", 
                          "Kevin King", "Laura Scott"};
        String[] depts = {"IT", "HR", "Finance", "IT", "Sales", "HR", "Sales", "IT", "Finance", "Marketing", "IT", "Marketing"};
        String[] roles = {"Software Engineer", "HR Manager", "Accountant", "DevOps Engineer", "Sales Executive",
                          "Recruiter", "Sales Lead", "QA Tester", "Financial Analyst", "Marketing Specialist", "Systems Administrator", "Content Writer"};
        String[] contacts = {"alice@example.com", "bob@example.com", "charlie@example.com", "diana@example.com",
                             "ethan@example.com", "fiona@example.com", "george@example.com", "hannah@example.com",
                             "ian@example.com", "julia@example.com", "kevin@example.com", "laura@example.com"};

        String sql = "INSERT INTO employees (name, department, designation, contact) VALUES (?, ?, ?, ?)";

        try {
            // Ensure tables exist
            DatabaseUtil.initializeDatabase();
            
            try (Connection conn = DatabaseUtil.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {
                 
                for (int i = 0; i < names.length; i++) {
                    pstmt.setString(1, names[i]);
                    pstmt.setString(2, depts[i]);
                    pstmt.setString(3, roles[i]);
                    pstmt.setString(4, contacts[i]);
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                System.out.println("Successfully inserted " + names.length + " dummy employees!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package com.hrms.controller;

import com.hrms.dao.AttendanceDAO;
import com.hrms.dao.EmployeeDAO;
import com.hrms.dao.LeaveDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.util.Map;

public class ReportsController {

    @FXML private Label lblTotalEmployees;
    @FXML private Label lblPresentToday;
    @FXML private Label lblAbsentToday;
    
    @FXML private BarChart<String, Number> barChartDepartments;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();

    @FXML
    public void initialize() {
        loadReportData();
    }

    @FXML
    private void handleRefresh() {
        loadReportData();
    }

    private void loadReportData() {
        try {
            int totalEmp = employeeDAO.getTotalEmployeesCount();
            String today = java.time.LocalDate.now().toString();
            int present = attendanceDAO.getAttendanceCountByStatusAndDate("Present", today);
            int absent = attendanceDAO.getAttendanceCountByStatusAndDate("Absent (Punished)", today);

            lblTotalEmployees.setText(String.valueOf(totalEmp));
            lblPresentToday.setText(String.valueOf(present));
            lblAbsentToday.setText(String.valueOf(absent));
            
            loadCharts();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadCharts() throws SQLException {
        // Bar Chart: Departments
        Map<String, Integer> deptStats = employeeDAO.getEmployeeCountByDepartment();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Employees");
        for (Map.Entry<String, Integer> entry : deptStats.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey() != null ? entry.getKey() : "Unknown", entry.getValue()));
        }
        barChartDepartments.getData().clear();
        barChartDepartments.getData().add(series);
    }
}

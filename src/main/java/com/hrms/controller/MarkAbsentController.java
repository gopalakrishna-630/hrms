package com.hrms.controller;

import com.hrms.dao.AttendanceDAO;
import com.hrms.dao.EmployeeDAO;
import com.hrms.dao.LeaveDAO;
import com.hrms.model.Attendance;
import com.hrms.model.Employee;
import com.hrms.model.Leave;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MarkAbsentController {

    @FXML private Label lblDate;
    @FXML private TextField txtSearch;
    @FXML private TableView<Employee> tableEmployees;
    @FXML private TableColumn<Employee, Boolean> colPresent;
    @FXML private TableColumn<Employee, Integer> colId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colDepartment;
    @FXML private TableColumn<Employee, String> colDesignation;

    private String attendanceDate;
    private LocalDate attDateParsed;
    
    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();
    
    private ObservableList<Employee> allEmployees = FXCollections.observableArrayList();
    private FilteredList<Employee> filteredData;
    private List<Leave> allLeaves;

    public void initData(String date) {
        this.attendanceDate = date;
        this.attDateParsed = LocalDate.parse(date);
        lblDate.setText("Mark Attendance for " + date);
        
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        
        colPresent.setCellValueFactory(cellData -> cellData.getValue().presentProperty());
        colPresent.setCellFactory(col -> new TableCell<Employee, Boolean>() {
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    if (item) {
                        setText("✔");
                        setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold; -fx-font-size: 16px; -fx-alignment: CENTER;");
                    } else {
                        setText("");
                        setStyle("");
                    }
                }
            }
        });
        
        tableEmployees.setOnMouseClicked(event -> {
            Employee emp = tableEmployees.getSelectionModel().getSelectedItem();
            if (emp != null) {
                emp.setPresent(!emp.isPresent());
                tableEmployees.refresh();
            }
        });
        
        try {
            allEmployees.setAll(employeeDAO.getAllEmployees());
            
            filteredData = new FilteredList<>(allEmployees, p -> true);
            
            txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
                filteredData.setPredicate(emp -> {
                    if (newValue == null || newValue.isEmpty()) return true;
                    String lowerCaseFilter = newValue.toLowerCase();
                    if (emp.getName().toLowerCase().contains(lowerCaseFilter)) return true;
                    else if (emp.getDepartment() != null && emp.getDepartment().toLowerCase().contains(lowerCaseFilter)) return true;
                    else if (String.valueOf(emp.getId()).contains(lowerCaseFilter)) return true;
                    return false;
                });
            });
            
            SortedList<Employee> sortedData = new SortedList<>(filteredData);
            sortedData.comparatorProperty().bind(tableEmployees.comparatorProperty());
            tableEmployees.setItems(sortedData);
            
            allLeaves = leaveDAO.getAllLeaves();
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load data from database.");
        }
    }

    @FXML
    private void handleSelectAll() {
        if (filteredData != null) {
            for (Employee emp : filteredData) {
                emp.setPresent(true);
            }
            tableEmployees.refresh();
        }
    }

    @FXML
    private void handleDeselectAll() {
        if (filteredData != null) {
            for (Employee emp : filteredData) {
                emp.setPresent(false);
            }
            tableEmployees.refresh();
        }
    }

    @FXML
    private void handleSubmit() {
        int countPresent = 0;
        int countLeave = 0;
        int countPunished = 0;

        StringBuilder report = new StringBuilder();

        try {
            for (Employee emp : allEmployees) {
                String status;
                
                if (emp.isPresent()) {
                    status = "Present";
                    countPresent++;
                } else {
                    // Check if has approved leave
                    boolean hasLeave = hasApprovedLeave(emp.getId());
                    if (hasLeave) {
                        status = "Leave";
                        countLeave++;
                    } else {
                        status = "Absent (Punished)";
                        countPunished++;
                        report.append("- ").append(emp.getName()).append(" (No Leave)\n");
                    }
                }
                
                Attendance attendance = new Attendance(0, emp.getId(), emp.getName(), attendanceDate, status);
                attendanceDAO.markAttendance(attendance);
            }
            
            String summary = String.format("Attendance Saved!\n\nPresent: %d\nOn Leave: %d\nPunished: %d", 
                                           countPresent, countLeave, countPunished);
            
            if (countPunished > 0) {
                summary += "\n\nPunished Employees:\n" + report.toString();
                showAlert(Alert.AlertType.WARNING, "Warning - Employees Punished", summary);
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Success", summary);
            }
            
            closeWindow();
            
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to save attendance records.");
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
    
    private void closeWindow() {
        Stage stage = (Stage) tableEmployees.getScene().getWindow();
        stage.close();
    }

    private boolean hasApprovedLeave(int employeeId) {
        if (allLeaves == null) return false;
        
        for (Leave leave : allLeaves) {
            if (leave.getEmployeeId() == employeeId && "Approved".equalsIgnoreCase(leave.getStatus())) {
                try {
                    LocalDate start = LocalDate.parse(leave.getStartDate());
                    LocalDate end = LocalDate.parse(leave.getEndDate());
                    
                    // If attendance date is between start and end inclusive
                    if (!attDateParsed.isBefore(start) && !attDateParsed.isAfter(end)) {
                        return true;
                    }
                } catch (Exception e) {
                    // Ignore parse errors, continue
                }
            }
        }
        return false;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

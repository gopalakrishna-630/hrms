package com.hrms.controller;

import com.hrms.dao.EmployeeDAO;
import com.hrms.dao.LeaveDAO;
import com.hrms.model.Employee;
import com.hrms.model.Leave;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class LeaveController {

    @FXML private ComboBox<Employee> cbEmployee;
    @FXML private TextField txtLeaveType;
    @FXML private DatePicker dpStartDate;
    @FXML private DatePicker dpEndDate;

    @FXML private TableView<Leave> tableLeaves;
    @FXML private TableColumn<Leave, Integer> colId;
    @FXML private TableColumn<Leave, Integer> colEmpId;
    @FXML private TableColumn<Leave, String> colEmpName;
    @FXML private TableColumn<Leave, String> colLeaveType;
    @FXML private TableColumn<Leave, String> colStartDate;
    @FXML private TableColumn<Leave, String> colEndDate;
    @FXML private TableColumn<Leave, String> colStatus;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private final LeaveDAO leaveDAO = new LeaveDAO();
    private ObservableList<Leave> leaveList = FXCollections.observableArrayList();
    private Leave selectedLeave = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEmpId.setCellValueFactory(new PropertyValueFactory<>("employeeId"));
        colEmpName.setCellValueFactory(new PropertyValueFactory<>("employeeName"));
        colLeaveType.setCellValueFactory(new PropertyValueFactory<>("leaveType"));
        colStartDate.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        colEndDate.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        tableLeaves.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            selectedLeave = newSelection;
        });

        loadEmployees();
        loadLeaves();
    }

    private void loadEmployees() {
        try {
            cbEmployee.setItems(FXCollections.observableArrayList(employeeDAO.getAllEmployees()));
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load employees.");
        }
    }

    private void loadLeaves() {
        try {
            leaveList.setAll(leaveDAO.getAllLeaves());
            tableLeaves.setItems(leaveList);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load leave requests.");
        }
    }

    @FXML
    private void handleApplyLeave() {
        Employee emp = cbEmployee.getValue();
        if (emp != null && !txtLeaveType.getText().isEmpty() &&
                dpStartDate.getValue() != null && dpEndDate.getValue() != null) {

            Leave leave = new Leave(
                    0,
                    emp.getId(),
                    emp.getName(),
                    txtLeaveType.getText(),
                    dpStartDate.getValue().toString(),
                    dpEndDate.getValue().toString(),
                    "Pending"
            );

            try {
                leaveDAO.applyLeave(leave);
                loadLeaves();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Leave applied successfully.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to apply leave.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill all fields.");
        }
    }

    @FXML
    private void handleApprove() {
        if (selectedLeave != null) {
            try {
                leaveDAO.updateLeaveStatus(selectedLeave.getId(), "Approved");
                loadLeaves();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update leave status.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a leave request.");
        }
    }

    @FXML
    private void handleReject() {
        if (selectedLeave != null) {
            try {
                leaveDAO.updateLeaveStatus(selectedLeave.getId(), "Rejected");
                loadLeaves();
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update leave status.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select a leave request.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

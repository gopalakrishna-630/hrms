package com.hrms.controller;

import com.hrms.dao.EmployeeDAO;
import com.hrms.model.Employee;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;

public class EmployeeController {
    @FXML private TextField txtName;
    @FXML private ComboBox<String> cbDepartment;
    @FXML private ComboBox<String> cbDesignation;
    @FXML private TextField txtContact;

    @FXML private TableView<Employee> tableEmployees;
    @FXML private TableColumn<Employee, Integer> colId;
    @FXML private TableColumn<Employee, String> colName;
    @FXML private TableColumn<Employee, String> colDepartment;
    @FXML private TableColumn<Employee, String> colDesignation;
    @FXML private TableColumn<Employee, String> colContact;

    private final EmployeeDAO employeeDAO = new EmployeeDAO();
    private ObservableList<Employee> employeeList = FXCollections.observableArrayList();
    private Employee selectedEmployee = null;

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setCellFactory(col -> new TableCell<Employee, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    Employee emp = getTableView().getItems().get(getIndex());
                    if (emp.isPunished()) {
                        setText(item + " 🔴");
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else {
                        setText(item);
                        setStyle("-fx-text-fill: #334155;");
                    }
                }
            }
        });
        colDepartment.setCellValueFactory(new PropertyValueFactory<>("department"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contact"));

        cbDepartment.getItems().addAll("IT", "HR", "Sales", "Marketing", "Finance", "Operations");
        cbDesignation.getItems().addAll("Manager", "Developer", "Analyst", "Designer", "Tester", "Executive");

        tableEmployees.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedEmployee = newSelection;
                txtName.setText(selectedEmployee.getName());
                cbDepartment.setValue(selectedEmployee.getDepartment());
                cbDesignation.setValue(selectedEmployee.getDesignation());
                txtContact.setText(selectedEmployee.getContact());
            }
        });

        loadEmployees();
    }

    private void loadEmployees() {
        try {
            employeeList.setAll(employeeDAO.getAllEmployees());
            tableEmployees.setItems(employeeList);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load employees.");
        }
    }

    @FXML
    private void handleAdd() {
        if (validateInput()) {
            Employee emp = new Employee(0, txtName.getText(), cbDepartment.getValue(),
                    cbDesignation.getValue(), txtContact.getText());
            try {
                employeeDAO.addEmployee(emp);
                loadEmployees();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Employee added successfully.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add employee.");
            }
        }
    }

    @FXML
    private void handleUpdate() {
        if (selectedEmployee != null && validateInput()) {
            selectedEmployee.setName(txtName.getText());
            selectedEmployee.setDepartment(cbDepartment.getValue());
            selectedEmployee.setDesignation(cbDesignation.getValue());
            selectedEmployee.setContact(txtContact.getText());
            try {
                employeeDAO.updateEmployee(selectedEmployee);
                loadEmployees();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Employee updated successfully.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update employee.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select an employee to update.");
        }
    }

    @FXML
    private void handleDelete() {
        if (selectedEmployee != null) {
            try {
                employeeDAO.deleteEmployee(selectedEmployee.getId());
                loadEmployees();
                clearFields();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Employee deleted successfully.");
            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete employee.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Warning", "Please select an employee to delete.");
        }
    }

    @FXML
    private void handleClear() {
        clearFields();
    }

    private void clearFields() {
        selectedEmployee = null;
        txtName.clear();
        cbDepartment.getSelectionModel().clearSelection();
        cbDesignation.getSelectionModel().clearSelection();
        txtContact.clear();
        tableEmployees.getSelectionModel().clearSelection();
    }

    private boolean validateInput() {
        if (txtName.getText().isEmpty() || cbDepartment.getValue() == null || cbDepartment.getValue().isEmpty() ||
            cbDesignation.getValue() == null || cbDesignation.getValue().isEmpty() || txtContact.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "All fields are required.");
            return false;
        }
        return true;
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}

package com.hrms.controller;

import com.hrms.dao.AttendanceDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class AttendanceController {

    @FXML private Label lblDate;
    
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final LocalDate today = LocalDate.now();

    @FXML
    public void initialize() {
        if (lblDate != null) {
            lblDate.setText(today.toString());
        }
    }

    @FXML
    private void handleProceed() {
        String selectedDate = today.toString();
        
        try {
            if (attendanceDAO.isAttendancePosted(selectedDate)) {
                showAlert(Alert.AlertType.WARNING, "Already Posted", "Attendance for today (" + selectedDate + ") has already been posted! You cannot post it again.");
                return;
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to check attendance status.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/mark_absent.fxml"));
            Parent root = loader.load();

            MarkAbsentController controller = loader.getController();
            controller.initData(selectedDate);

            Stage stage = new Stage();
            stage.setTitle("Mark Attendance");
            Scene scene = new Scene(root, 800, 650);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);
            stage.centerOnScreen();
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open absentee window.");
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

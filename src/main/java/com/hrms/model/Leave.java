package com.hrms.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Leave {
    private final IntegerProperty id;
    private final IntegerProperty employeeId;
    private final StringProperty employeeName; // For display
    private final StringProperty leaveType;
    private final StringProperty startDate;
    private final StringProperty endDate;
    private final StringProperty status; // Pending, Approved, Rejected

    public Leave(int id, int employeeId, String employeeName, String leaveType, String startDate, String endDate, String status) {
        this.id = new SimpleIntegerProperty(id);
        this.employeeId = new SimpleIntegerProperty(employeeId);
        this.employeeName = new SimpleStringProperty(employeeName);
        this.leaveType = new SimpleStringProperty(leaveType);
        this.startDate = new SimpleStringProperty(startDate);
        this.endDate = new SimpleStringProperty(endDate);
        this.status = new SimpleStringProperty(status);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public int getEmployeeId() { return employeeId.get(); }
    public IntegerProperty employeeIdProperty() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId.set(employeeId); }

    public String getEmployeeName() { return employeeName.get(); }
    public StringProperty employeeNameProperty() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName.set(employeeName); }

    public String getLeaveType() { return leaveType.get(); }
    public StringProperty leaveTypeProperty() { return leaveType; }
    public void setLeaveType(String leaveType) { this.leaveType.set(leaveType); }

    public String getStartDate() { return startDate.get(); }
    public StringProperty startDateProperty() { return startDate; }
    public void setStartDate(String startDate) { this.startDate.set(startDate); }

    public String getEndDate() { return endDate.get(); }
    public StringProperty endDateProperty() { return endDate; }
    public void setEndDate(String endDate) { this.endDate.set(endDate); }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }
    public void setStatus(String status) { this.status.set(status); }
}

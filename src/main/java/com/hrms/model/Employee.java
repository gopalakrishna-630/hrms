package com.hrms.model;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Employee {
    private final IntegerProperty id;
    private final StringProperty name;
    private final StringProperty department;
    private final StringProperty designation;
    private final StringProperty contact;
    private final BooleanProperty present;
    private final BooleanProperty punished;

    public Employee(int id, String name, String department, String designation, String contact) {
        this.id = new SimpleIntegerProperty(id);
        this.name = new SimpleStringProperty(name);
        this.department = new SimpleStringProperty(department);
        this.designation = new SimpleStringProperty(designation);
        this.contact = new SimpleStringProperty(contact);
        this.present = new SimpleBooleanProperty(false);
        this.punished = new SimpleBooleanProperty(false);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }
    public void setId(int id) { this.id.set(id); }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }
    public void setName(String name) { this.name.set(name); }

    public String getDepartment() { return department.get(); }
    public StringProperty departmentProperty() { return department; }
    public void setDepartment(String department) { this.department.set(department); }

    public String getDesignation() { return designation.get(); }
    public StringProperty designationProperty() { return designation; }
    public void setDesignation(String designation) { this.designation.set(designation); }

    public String getContact() { return contact.get(); }
    public StringProperty contactProperty() { return contact; }
    public void setContact(String contact) { this.contact.set(contact); }
    
    public boolean isPresent() { return present.get(); }
    public BooleanProperty presentProperty() { return present; }
    public void setPresent(boolean value) { this.present.set(value); }

    public boolean isPunished() { return punished.get(); }
    public BooleanProperty punishedProperty() { return punished; }
    public void setPunished(boolean value) { this.punished.set(value); }
    
    @Override
    public String toString() {
        return name.get(); // For easy display in comboboxes
    }
}

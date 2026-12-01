
package com.itservicedesk;

public class Ticket {

    // Ticket information
    private int id;
    private String title;
    private String description;
    private String priority;
    private String status;
    private String category;
    private String assignedTechnician;

    // Constructor
    public Ticket(int id, String title, String description,
            String priority, String status, String category,
            String assignedTechnician) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.status = status;
        this.category = category;
        this.assignedTechnician = assignedTechnician;

    }

    // Getters
    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public String getCategory() {
        return category;
    }

    public String getAssignedTechnician() {
        return assignedTechnician;
    }

    // Setters
    public void setTitle(String title) {
        this.title = title;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setAssignedTechnician(String assignedTechnician) {
        this.assignedTechnician = assignedTechnician;
    }

}

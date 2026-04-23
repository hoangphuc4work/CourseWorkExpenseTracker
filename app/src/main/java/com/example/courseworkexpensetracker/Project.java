package com.example.courseworkexpensetracker;

import java.io.Serializable;

/**
 * Data model class representing a project with all required and optional fields.
 * Implements Serializable for easy passing between activities via Intent.
 */
public class Project implements Serializable {
    
    // Required fields
    private String projectId;
    private String projectName;
    private String projectDescription;
    private String startDate;
    private String endDate;
    private String projectManager;
    private String projectStatus;
    private double projectBudget;
    
    // Optional fields
    private String specialRequirements;
    private String clientDepartmentInfo;
    
    // Additional creative fields
    private int priorityLevel; // 1-Low, 2-Medium, 3-High
    private String projectLocation;
    private String contactEmail;
    
    public Project() {
        // Default constructor
    }
    
    // Getters and Setters for required fields
    
    public String getProjectId() {
        return projectId;
    }
    
    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }
    
    public String getProjectName() {
        return projectName;
    }
    
    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }
    
    public String getProjectDescription() {
        return projectDescription;
    }
    
    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }
    
    public String getStartDate() {
        return startDate;
    }
    
    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }
    
    public String getEndDate() {
        return endDate;
    }
    
    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }
    
    public String getProjectManager() {
        return projectManager;
    }
    
    public void setProjectManager(String projectManager) {
        this.projectManager = projectManager;
    }
    
    public String getProjectStatus() {
        return projectStatus;
    }
    
    public void setProjectStatus(String projectStatus) {
        this.projectStatus = projectStatus;
    }
    
    public double getProjectBudget() {
        return projectBudget;
    }
    
    public void setProjectBudget(double projectBudget) {
        this.projectBudget = projectBudget;
    }
    
    // Getters and Setters for optional fields
    
    public String getSpecialRequirements() {
        return specialRequirements;
    }
    
    public void setSpecialRequirements(String specialRequirements) {
        this.specialRequirements = specialRequirements;
    }
    
    public String getClientDepartmentInfo() {
        return clientDepartmentInfo;
    }
    
    public void setClientDepartmentInfo(String clientDepartmentInfo) {
        this.clientDepartmentInfo = clientDepartmentInfo;
    }
    
    // Getters and Setters for additional creative fields
    
    public int getPriorityLevel() {
        return priorityLevel;
    }
    
    public void setPriorityLevel(int priorityLevel) {
        this.priorityLevel = priorityLevel;
    }
    
    public String getProjectLocation() {
        return projectLocation;
    }
    
    public void setProjectLocation(String projectLocation) {
        this.projectLocation = projectLocation;
    }
    
    public String getContactEmail() {
        return contactEmail;
    }
    
    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }
    
    /**
     * Returns a formatted string of the priority level for display purposes.
     */
    public String getPriorityLevelDisplay() {
        switch (priorityLevel) {
            case 3:
                return "High";
            case 2:
                return "Medium";
            case 1:
            default:
                return "Low";
        }
    }
}

package com.hostel.model;

public class Emergency {
    private String _id;
    private User student;
    private String emergencyType;
    private String description;
    private String location;
    private String status;
    private String createdAt;
    private String resolvedAt;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public String getEmergencyType() { return emergencyType; }
    public void setEmergencyType(String emergencyType) { this.emergencyType = emergencyType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(String resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getStudentName() { return student == null ? "" : student.getName(); }
    public String getStudentUsn() { return student == null ? "" : student.getUserId(); }
    public String getStudentRoom() {
        return student == null || student.getRoomNumber() == null ? "Unassigned"
                : String.valueOf(student.getBlock()) + "-" + student.getRoomNumber();
    }
}

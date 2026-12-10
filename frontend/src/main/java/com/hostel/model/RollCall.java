package com.hostel.model;

public class RollCall {
    private String _id;
    private User student;
    private String date;
    private String status;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStudentName() {
        return student != null ? student.getName() + " (" + student.getUserId() + ")" : "";
    }
}

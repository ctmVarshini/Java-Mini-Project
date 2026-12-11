package com.hostel.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class AttendanceLog {
    private String _id;
    private User student;
    private String action;
    private String gate;
    private String timestamp;
    private boolean isLateReturn;
    private String remarks;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getGate() { return gate; }
    public void setGate(String gate) { this.gate = gate; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getDisplayTimestamp() {
        if (timestamp == null || timestamp.isBlank()) return "";
        try {
            return DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a")
                    .withZone(ZoneId.systemDefault()).format(Instant.parse(timestamp));
        } catch (RuntimeException ignored) {
            return timestamp;
        }
    }
    public boolean isLateReturn() { return isLateReturn; }
    public void setIsLateReturn(boolean isLateReturn) { this.isLateReturn = isLateReturn; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getStudentName() {
        return student != null ? student.getName() + " (" + student.getUserId() + ")" : "";
    }

    public String getLateStatus() {
        return isLateReturn ? "LATE" : "ON TIME";
    }
}

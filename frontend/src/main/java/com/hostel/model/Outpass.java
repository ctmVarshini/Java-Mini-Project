package com.hostel.model;

public class Outpass {
    private String _id;
    private User student;
    private String type;
    private String reason;
    private String destination;
    private String fromDate;
    private String toDate;
    private String status;
    private String remarks;
    private Boolean qrUsed;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    public String getFromDate() { return fromDate; }
    public void setFromDate(String fromDate) { this.fromDate = fromDate; }
    public String getToDate() { return toDate; }
    public void setToDate(String toDate) { this.toDate = toDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public Boolean getQrUsed() { return qrUsed; }
    public void setQrUsed(Boolean qrUsed) { this.qrUsed = qrUsed; }

    public String getStudentName() {
        return student != null ? student.getName() + " (" + student.getUserId() + ")" : "";
    }
}

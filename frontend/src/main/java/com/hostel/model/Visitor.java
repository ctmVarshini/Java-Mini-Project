package com.hostel.model;

public class Visitor {
    private String _id;
    private String visitorName;
    private String phone;
    private String visitingStudentId;
    private String purpose;
    private String entryTime;
    private String exitTime;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getVisitorName() { return visitorName; }
    public void setVisitorName(String visitorName) { this.visitorName = visitorName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getVisitingStudentId() { return visitingStudentId; }
    public void setVisitingStudentId(String visitingStudentId) { this.visitingStudentId = visitingStudentId; }
    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public String getEntryTime() { return entryTime; }
    public void setEntryTime(String entryTime) { this.entryTime = entryTime; }
    public String getExitTime() { return exitTime; }
    public void setExitTime(String exitTime) { this.exitTime = exitTime; }
}

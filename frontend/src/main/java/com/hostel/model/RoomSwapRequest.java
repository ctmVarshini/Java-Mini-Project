package com.hostel.model;

public class RoomSwapRequest {
    private String _id;
    private User student;
    private String currentBlock;
    private String currentRoomNumber;
    private String currentBedNumber;
    private String targetBlock;
    private String targetRoomNumber;
    private String targetBedNumber;
    private String reason;
    private String status;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public String getCurrentBlock() { return currentBlock; }
    public void setCurrentBlock(String currentBlock) { this.currentBlock = currentBlock; }
    public String getCurrentRoomNumber() { return currentRoomNumber; }
    public void setCurrentRoomNumber(String currentRoomNumber) { this.currentRoomNumber = currentRoomNumber; }
    public String getCurrentBedNumber() { return currentBedNumber; }
    public void setCurrentBedNumber(String currentBedNumber) { this.currentBedNumber = currentBedNumber; }
    public String getTargetBlock() { return targetBlock; }
    public void setTargetBlock(String targetBlock) { this.targetBlock = targetBlock; }
    public String getTargetRoomNumber() { return targetRoomNumber; }
    public void setTargetRoomNumber(String targetRoomNumber) { this.targetRoomNumber = targetRoomNumber; }
    public String getTargetBedNumber() { return targetBedNumber; }
    public void setTargetBedNumber(String targetBedNumber) { this.targetBedNumber = targetBedNumber; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getStudentName() {
        return student != null ? student.getName() + " (" + student.getUserId() + ")" : "";
    }

    public String getFromLocation() {
        return currentBlock + "-" + currentRoomNumber + " (" + currentBedNumber + ")";
    }

    public String getToLocation() {
        return targetBlock + "-" + targetRoomNumber + " (" + targetBedNumber + ")";
    }
}

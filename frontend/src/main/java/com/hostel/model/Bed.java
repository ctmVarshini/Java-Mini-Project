package com.hostel.model;

public class Bed {
    private String bedNumber;
    private boolean isOccupied;
    private User occupiedBy;

    public String getBedNumber() { return bedNumber; }
    public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }
    public boolean isOccupied() { return isOccupied; }
    public void setIsOccupied(boolean isOccupied) { this.isOccupied = isOccupied; }
    public User getOccupiedBy() { return occupiedBy; }
    public void setOccupiedBy(User occupiedBy) { this.occupiedBy = occupiedBy; }
}

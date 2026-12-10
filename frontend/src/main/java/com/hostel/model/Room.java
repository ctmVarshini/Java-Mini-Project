package com.hostel.model;

import java.util.List;
import java.util.stream.Collectors;

public class Room {
    private String _id;
    private String block;
    private String roomNumber;
    private int floor;
    private int capacity;
    private List<Bed> beds;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public List<Bed> getBeds() { return beds; }
    public void setBeds(List<Bed> beds) { this.beds = beds; }

    public String getOccupancySummary() {
        if (beds == null) return "0/" + capacity;
        long occ = beds.stream().filter(Bed::isOccupied).count();
        return occ + "/" + capacity;
    }

    public String getBedsDetail() {
        if (beds == null) return "";
        return beds.stream().map(b -> {
            if (b.isOccupied() && b.getOccupiedBy() != null) {
                return b.getBedNumber() + ": " + b.getOccupiedBy().getName() + " (" + b.getOccupiedBy().getUserId() + ")";
            }
            return b.getBedNumber() + ": Available";
        }).collect(Collectors.joining(" | "));
    }
}

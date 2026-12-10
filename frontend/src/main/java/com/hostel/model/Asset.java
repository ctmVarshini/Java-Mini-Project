package com.hostel.model;

public class Asset {
    private String _id;
    private String name;
    private String type;
    private String block;
    private String roomNumber;
    private String condition;
    private int quantity;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getCondition() { return condition; }
    public void setCondition(String condition) { this.condition = condition; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getLocation() {
        return block + "-" + roomNumber;
    }
}

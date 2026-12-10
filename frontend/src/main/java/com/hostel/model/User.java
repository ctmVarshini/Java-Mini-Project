package com.hostel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class User {
    @JsonProperty("_id")
    private String _id;
    private String id;
    private String name;
    private String email;
    private String userId;
    private String role;
    private String phone;
    private String block;
    private String roomNumber;
    private String bedNumber;
    private List<User> roommates;

    public String getId() { return id != null ? id : _id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBlock() { return block; }
    public void setBlock(String block) { this.block = block; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getBedNumber() { return bedNumber; }
    public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }
    public List<User> getRoommates() { return roommates; }
    public void setRoommates(List<User> roommates) { this.roommates = roommates; }
}

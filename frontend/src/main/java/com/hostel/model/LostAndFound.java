package com.hostel.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class LostAndFound {
    private String _id;
    private String itemName;
    private String category;
    private String description;
    private String reportType;
    private String location;
    private String reportDate;
    private String imageUrl;
    private String contactInfo;
    private User reportedBy;
    private String status;
    private User claimedBy;
    private String claimDescription;
    private String claimStatus;
    private User approvedBy;
    private String returnedAt;
    private String createdAt;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getReportId() { return _id; }
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReportType() { return reportType; }
    public void setReportType(String reportType) { this.reportType = reportType; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getReportDate() { return reportDate; }
    public void setReportDate(String reportDate) { this.reportDate = reportDate; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }
    public User getReportedBy() { return reportedBy; }
    public void setReportedBy(User reportedBy) { this.reportedBy = reportedBy; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public User getClaimedBy() { return claimedBy; }
    public void setClaimedBy(User claimedBy) { this.claimedBy = claimedBy; }
    public String getClaimDescription() { return claimDescription; }
    public void setClaimDescription(String claimDescription) { this.claimDescription = claimDescription; }
    public String getClaimStatus() { return claimStatus; }
    public void setClaimStatus(String claimStatus) { this.claimStatus = claimStatus; }
    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }
    public String getReturnedAt() { return returnedAt; }
    public void setReturnedAt(String returnedAt) { this.returnedAt = returnedAt; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getReportIdShort() { return _id == null ? "" : _id.substring(0, Math.min(8, _id.length())); }
    public String getReportedByName() {
        return reportedBy == null ? "" : reportedBy.getName() + " (" + reportedBy.getUserId() + ")";
    }
    public String getStatusSummary() {
        return "PENDING".equals(claimStatus) ? status + " · CLAIM PENDING"
                : "APPROVED".equals(claimStatus) ? status + " · CLAIM APPROVED"
                : "REJECTED".equals(claimStatus) ? status + " · CLAIM REJECTED" : status;
    }
    public String getDisplayCreatedAt() {
        if (createdAt == null || createdAt.isBlank()) return reportDate == null ? "" : reportDate;
        try { return DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a").withZone(ZoneId.systemDefault()).format(Instant.parse(createdAt)); }
        catch (RuntimeException ignored) { return createdAt; }
    }
}

package com.hostel.model;

public class Invoice {
    private String _id;
    private String month;
    private int year;
    private double hostelFee;
    private double messFee;
    private double rebateAmount;
    private double totalAmount;
    private String status;
    private String dueDate;

    public String get_id() { return _id; }
    public void set_id(String _id) { this._id = _id; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
    public double getHostelFee() { return hostelFee; }
    public void setHostelFee(double hostelFee) { this.hostelFee = hostelFee; }
    public double getMessFee() { return messFee; }
    public void setMessFee(double messFee) { this.messFee = messFee; }
    public double getRebateAmount() { return rebateAmount; }
    public void setRebateAmount(double rebateAmount) { this.rebateAmount = rebateAmount; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }

    public String getPeriod() {
        return month + " " + year;
    }
}

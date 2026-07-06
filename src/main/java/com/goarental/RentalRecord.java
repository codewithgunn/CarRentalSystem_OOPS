package com.goarental;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RentalRecord {
    private String bookingId;
    private String customerUsername;
    private String carRegNo;
    private LocalDate startDate;
    private LocalDate endDate;
    private double totalBill;
    private String status; // "Booked", "Returned"
    private double pricePerDay;
    private String licenseNumber;
    private String depositStatus;
    
    // New Fields
    private String customerName;
    private String phoneNumber;
    private String emailAddress;

    // Constructor for processing brand new bookings
    public RentalRecord(String bookingId, String customerUsername, String carRegNo, 
                        LocalDate startDate, LocalDate endDate, double pricePerDay, 
                        String licenseNumber, String customerName, String phoneNumber, String emailAddress) {
        this.bookingId = bookingId;
        this.customerUsername = customerUsername;
        this.carRegNo = carRegNo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.pricePerDay = pricePerDay;
        this.licenseNumber = licenseNumber;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
        
        this.depositStatus = "Held";
        this.status = "Booked";
        
        long days = ChronoUnit.DAYS.between(startDate, endDate);
        if (days <= 0) days = 1; 
        this.totalBill = (days * pricePerDay) + 3000; // Adding ₹3000 deposit
    }

    // Constructor for parsing existing listings from text files
    public RentalRecord(String bookingId, String customerUsername, String carRegNo, 
                        LocalDate startDate, LocalDate endDate, double totalBill, 
                        String status, double pricePerDay, String licenseNumber, 
                        String depositStatus, String customerName, String phoneNumber, String emailAddress) {
        this.bookingId = bookingId;
        this.customerUsername = customerUsername;
        this.carRegNo = carRegNo;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalBill = totalBill;
        this.status = status;
        this.pricePerDay = pricePerDay;
        this.licenseNumber = licenseNumber;
        this.depositStatus = depositStatus;
        this.customerName = customerName;
        this.phoneNumber = phoneNumber;
        this.emailAddress = emailAddress;
    }
    
    public java.time.LocalDate getStartDate() {
        return this.startDate; 
    }

    public java.time.LocalDate getEndDate() {
        return this.endDate; 
    }

    public double getpricePerDay() {
        return this.pricePerDay; 
    }

    public String getBookingId() { return bookingId; }
    public String getCustomerUsername() { return customerUsername; }
    public String getCarRegNo() { return carRegNo; }
    public double getTotalBill() { return totalBill; }
    public String getStatus() { return status; }
    public String getLicenseNumber() { return licenseNumber; }
    public String getDepositStatus() { return depositStatus; }
    public void setDepositStatus(String depositStatus) { this.depositStatus = depositStatus; }
    public void setStatus(String status) { this.status = status; }
    
    public String getCustomerName() { return customerName; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmailAddress() { return emailAddress; }

    public String toFileString() {
        return bookingId + "," + customerUsername + "," + carRegNo + "," + 
               startDate + "," + endDate + "," + totalBill + "," + status + "," + 
               pricePerDay + "," + licenseNumber + "," + depositStatus + "," + 
               customerName + "," + phoneNumber + "," + emailAddress;
    }

    public double pricePerDay() {
        return this.pricePerDay; 
    }
}

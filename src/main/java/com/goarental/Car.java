package com.goarental;
public class Car {
    private String carRegNo; // Replaced carId with registration number
    private String make;
    private String model;
    private String transmission;
    private double pricePerDay;
    private boolean isAvailable;

    // Constructor for Admin Dashboard (Applies the +200 Automatic rule)
    public Car(String carRegNo, String make, String model, String transmission, double basePrice) {
        this.carRegNo = carRegNo;
        this.make = make;
        this.model = model;
        this.transmission = transmission;
        this.isAvailable = true; 
        
        if (transmission.equalsIgnoreCase("Automatic")) {
            this.pricePerDay = basePrice + 200;
        } else {
            this.pricePerDay = basePrice;
        }
    }

    // Constructor for File Loading (Preserves exact file data)
    public Car(String carRegNo, String make, String model, String transmission, double finalPrice, boolean isAvailable) {
        this.carRegNo = carRegNo;
        this.make = make;
        this.model = model;
        this.transmission = transmission;
        this.pricePerDay = finalPrice;
        this.isAvailable = isAvailable;
    }

    // Getters and Setters
    public String getCarRegNo() { return carRegNo; }
    public void setCarRegNo(String carRegNo) { this.carRegNo = carRegNo; }

    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getTransmission() { return transmission; }
    public double getPricePerDay() { return pricePerDay; }
    
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { this.isAvailable = available; }

    // Updated CSV string generator
    public String toFileString() {
        return carRegNo + "," + make + "," + model + "," + transmission + "," + pricePerDay + "," + isAvailable;
    }
}
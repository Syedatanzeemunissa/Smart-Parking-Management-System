package com.example.demo;

import jakarta.persistence.*;

@Entity
public class Slot {

    @Id
    @GeneratedValue
    private Long id;

    private int slotNumber;
    private boolean booked;

    private String bookedBy;
    private String location;
    private int duration;
    private String vehicleType;
    private String numberPlate;
    private double revenue;

    public Long getId() { return id; }
    public int getSlotNumber() { return slotNumber; }
    public boolean isBooked() { return booked; }
    public String getBookedBy() { return bookedBy; }
    public String getLocation() { return location; }
    public int getDuration() { return duration; }
    public String getVehicleType() { return vehicleType; }
    public String getNumberPlate() { return numberPlate; }
    public double getRevenue() { return revenue; }

    public void setSlotNumber(int slotNumber) { this.slotNumber = slotNumber; }
    public void setBooked(boolean booked) { this.booked = booked; }
    public void setBookedBy(String bookedBy) { this.bookedBy = bookedBy; }
    public void setLocation(String location) { this.location = location; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public void setNumberPlate(String numberPlate) { this.numberPlate = numberPlate; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
}

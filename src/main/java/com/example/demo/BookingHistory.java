package com.example.demo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class BookingHistory {

    @Id
    @GeneratedValue
    private Long id;

    private int slotNumber;
    private String location;
    private String action;
    private String name;
    private String vehicleType;
    private int duration;
    private double revenue;
    private LocalDateTime createdAt;

    public BookingHistory() {
    }

    public BookingHistory(int slotNumber, String location, String action, String name, String vehicleType, int duration, double revenue) {
        this.slotNumber = slotNumber;
        this.location = location;
        this.action = action;
        this.name = name;
        this.vehicleType = vehicleType;
        this.duration = duration;
        this.revenue = revenue;
        this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public int getSlotNumber() { return slotNumber; }
    public String getLocation() { return location; }
    public String getAction() { return action; }
    public String getName() { return name; }
    public String getVehicleType() { return vehicleType; }
    public int getDuration() { return duration; }
    public double getRevenue() { return revenue; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(Long id) { this.id = id; }
    public void setSlotNumber(int slotNumber) { this.slotNumber = slotNumber; }
    public void setLocation(String location) { this.location = location; }
    public void setAction(String action) { this.action = action; }
    public void setName(String name) { this.name = name; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }
    public void setDuration(int duration) { this.duration = duration; }
    public void setRevenue(double revenue) { this.revenue = revenue; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

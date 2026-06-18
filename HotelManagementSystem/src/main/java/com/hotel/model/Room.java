package com.hotel.model;

import java.io.Serializable;

/**
 * Room model representing a hotel room.
 * Implements Serializable for file-based persistence (Week 6 - Serialization).
 * Demonstrates Encapsulation (Week 1 - OOP concepts).
 */
public class Room implements Serializable {

    private static final long serialVersionUID = 1L;

    // Room types as enum (Week 2 - Enumeration)
    public enum RoomType {
        SINGLE(1500),
        DOUBLE(2500),
        DELUXE(3500),
        SUITE(5000);

        private final double basePrice;

        RoomType(double basePrice) {
            this.basePrice = basePrice;
        }

        public double getBasePrice() {
            return basePrice;
        }
    }

    // Private data members - Encapsulation (Week 1)
    private int roomNumber;
    private RoomType roomType;
    private double pricePerNight;
    private boolean available;

    // Default constructor
    public Room() {}

    // Parameterized constructor - Constructor Overloading (Week 1)
    public Room(int roomNumber, RoomType roomType) {
        this.roomNumber   = roomNumber;
        this.roomType     = roomType;
        this.pricePerNight = roomType.getBasePrice();
        this.available    = true;
    }

    public Room(int roomNumber, RoomType roomType, double pricePerNight) {
        this.roomNumber    = roomNumber;
        this.roomType      = roomType;
        this.pricePerNight = pricePerNight;
        this.available     = true;
    }

    // Getters and Setters
    public int getRoomNumber()               { return roomNumber; }
    public void setRoomNumber(int n)         { this.roomNumber = n; }

    public RoomType getRoomType()            { return roomType; }
    public void setRoomType(RoomType t)      { this.roomType = t; }

    public double getPricePerNight()         { return pricePerNight; }
    public void setPricePerNight(double p)   {
        if (p > 0) this.pricePerNight = p;
    }

    public boolean isAvailable()             { return available; }
    public void setAvailable(boolean a)      { this.available = a; }

    public String getAvailabilityStatus()    { return available ? "Available" : "Occupied"; }

    @Override
    public String toString() {
        return "Room[" + roomNumber + " | " + roomType + " | ₹" + pricePerNight + " | " + getAvailabilityStatus() + "]";
    }
}

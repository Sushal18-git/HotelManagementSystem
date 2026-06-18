package com.hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Booking model representing a hotel room booking.
 * Includes billing management (professor's extra feature).
 * Demonstrates Encapsulation (Week 1) and Serialization (Week 6).
 */
public class Booking implements Serializable {

    private static final long serialVersionUID = 3L;

    // Booking status enum (Week 2 - Enumeration)
    public enum BookingStatus {
        CONFIRMED, CHECKED_OUT, CANCELLED
    }

    private int           bookingId;
    private int           roomNumber;
    private int           guestId;
    private String        guestName;
    private String        roomType;
    private double        pricePerNight;
    private LocalDate     checkInDate;
    private LocalDate     checkOutDate;
    private BookingStatus status;

    // Billing fields
    private double roomCharges;
    private double serviceCharges;   // 10% service charge
    private double taxAmount;        // 18% GST
    private double totalBill;

    public Booking() {}

    public Booking(int bookingId, int roomNumber, int guestId,
                   String guestName, String roomType,
                   double pricePerNight, LocalDate checkIn, LocalDate checkOut) {
        this.bookingId     = bookingId;
        this.roomNumber    = roomNumber;
        this.guestId       = guestId;
        this.guestName     = guestName;
        this.roomType      = roomType;
        this.pricePerNight = pricePerNight;
        this.checkInDate   = checkIn;
        this.checkOutDate  = checkOut;
        this.status        = BookingStatus.CONFIRMED;
        calculateBill();
    }

    /**
     * Billing management - calculates total bill with service charges and GST.
     * Demonstrates Wrapper classes and arithmetic (Week 2).
     */
    public void calculateBill() {
        long nights = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        if (nights < 1) nights = 1;

        // Autoboxing demonstration (Week 2)
        Double priceObj   = pricePerNight;          // autoboxing
        Long   nightsObj  = nights;                 // autoboxing

        roomCharges    = priceObj * nightsObj;      // unboxing in arithmetic
        serviceCharges = roomCharges * 0.10;        // 10% service charge
        taxAmount      = (roomCharges + serviceCharges) * 0.18; // 18% GST
        totalBill      = roomCharges + serviceCharges + taxAmount;
    }

    public long getNumberOfNights() {
        long n = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        return n < 1 ? 1 : n;
    }

    // Getters and Setters
    public int           getBookingId()            { return bookingId; }
    public void          setBookingId(int id)       { this.bookingId = id; }

    public int           getRoomNumber()            { return roomNumber; }
    public void          setRoomNumber(int n)       { this.roomNumber = n; }

    public int           getGuestId()              { return guestId; }
    public void          setGuestId(int id)         { this.guestId = id; }

    public String        getGuestName()            { return guestName; }
    public void          setGuestName(String n)    { this.guestName = n; }

    public String        getRoomType()             { return roomType; }
    public void          setRoomType(String t)     { this.roomType = t; }

    public double        getPricePerNight()         { return pricePerNight; }
    public void          setPricePerNight(double p) { this.pricePerNight = p; }

    public LocalDate     getCheckInDate()          { return checkInDate; }
    public void          setCheckInDate(LocalDate d){ this.checkInDate = d; }

    public LocalDate     getCheckOutDate()         { return checkOutDate; }
    public void          setCheckOutDate(LocalDate d){ this.checkOutDate = d; }

    public BookingStatus getStatus()               { return status; }
    public void          setStatus(BookingStatus s){ this.status = s; }

    public double        getRoomCharges()          { return roomCharges; }
    public double        getServiceCharges()       { return serviceCharges; }
    public double        getTaxAmount()            { return taxAmount; }
    public double        getTotalBill()            { return totalBill; }

    @Override
    public String toString() {
        return "Booking[" + bookingId + " | Room:" + roomNumber
                + " | " + guestName + " | ₹" + String.format("%.2f", totalBill) + " | " + status + "]";
    }
}

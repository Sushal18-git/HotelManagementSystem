package com.hotel.model;

import java.io.Serializable;

/**
 * Guest model representing a hotel guest/customer.
 * Demonstrates Encapsulation (Week 1).
 * Implements Serializable for file persistence (Week 6).
 */
public class Guest implements Serializable {

    private static final long serialVersionUID = 2L;

    private int    guestId;
    private String name;
    private String contactNumber;
    private String email;

    public Guest() {}

    public Guest(int guestId, String name, String contactNumber, String email) {
        this.guestId       = guestId;
        this.name          = name;
        this.contactNumber = contactNumber;
        this.email         = email;
    }

    // Getters and Setters
    public int    getGuestId()                   { return guestId; }
    public void   setGuestId(int id)             { this.guestId = id; }

    public String getName()                      { return name; }
    public void   setName(String n)              { this.name = n; }

    public String getContactNumber()             { return contactNumber; }
    public void   setContactNumber(String c)     { this.contactNumber = c; }

    public String getEmail()                     { return email; }
    public void   setEmail(String e)             { this.email = e; }

    @Override
    public String toString() {
        return "Guest[" + guestId + " | " + name + " | " + contactNumber + "]";
    }
}

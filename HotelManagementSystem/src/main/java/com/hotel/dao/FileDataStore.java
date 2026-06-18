package com.hotel.dao;

import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * FileDataStore handles all file I/O for permanent data storage.
 *
 * Uses pipe-delimited .dat files for persistence (Week 5 - I/O Streams,
 * Week 6 - File handling). Implements Singleton pattern (Week 10 guideline).
 *
 * Demonstrates:
 *  - FileWriter / FileReader (Week 5 - Character Streams)
 *  - BufferedReader / BufferedWriter for efficient I/O
 *  - Serialization concepts for structured data persistence (Week 6)
 */
public class FileDataStore {

    // ── Singleton (Week 10) ──────────────────────────────────────────────────
    private static FileDataStore instance;

    public static FileDataStore getInstance() {
        if (instance == null) {
            instance = new FileDataStore();
        }
        return instance;
    }

    // ── File paths ───────────────────────────────────────────────────────────
    private static final String DATA_DIR      = "data/";
    private static final String ROOMS_FILE    = DATA_DIR + "rooms.dat";
    private static final String GUESTS_FILE   = DATA_DIR + "guests.dat";
    private static final String BOOKINGS_FILE = DATA_DIR + "bookings.dat";
    private static final String DELIMITER     = "|";

    private FileDataStore() {
        initDataDirectory();
    }

    // Create data directory and seed default rooms if missing
    private void initDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();

        if (!new File(ROOMS_FILE).exists()) seedDefaultRooms();
    }

    // ── Seed default rooms on first run ──────────────────────────────────────
    private void seedDefaultRooms() {
        List<Room> defaults = new ArrayList<>();
        defaults.add(new Room(101, Room.RoomType.SINGLE));
        defaults.add(new Room(102, Room.RoomType.SINGLE));
        defaults.add(new Room(201, Room.RoomType.DOUBLE));
        defaults.add(new Room(202, Room.RoomType.DOUBLE));
        defaults.add(new Room(301, Room.RoomType.DELUXE));
        defaults.add(new Room(302, Room.RoomType.DELUXE));
        defaults.add(new Room(401, Room.RoomType.SUITE));
        saveAllRooms(defaults);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  ROOM  FILE OPERATIONS   (FileWriter / FileReader – Week 5)
    // ════════════════════════════════════════════════════════════════════════

    public List<Room> loadAllRooms() {
        List<Room> rooms = new ArrayList<>();
        File f = new File(ROOMS_FILE);
        if (!f.exists()) return rooms;

        // FileReader + BufferedReader (Week 5 - Character Streams)
        try (BufferedReader br = new BufferedReader(new FileReader(ROOMS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 4) continue;

                Room room = new Room();
                room.setRoomNumber(Integer.parseInt(parts[0].trim()));
                room.setRoomType(Room.RoomType.valueOf(parts[1].trim()));
                room.setPricePerNight(Double.parseDouble(parts[2].trim()));
                room.setAvailable(Boolean.parseBoolean(parts[3].trim()));
                rooms.add(room);
            }
        } catch (IOException e) {
            System.out.println("Error reading rooms file: " + e.getMessage());
        }
        return rooms;
    }

    public void saveAllRooms(List<Room> rooms) {
        // FileWriter (Week 5 - Character Streams)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ROOMS_FILE, false))) {
            for (Room r : rooms) {
                bw.write(r.getRoomNumber()    + DELIMITER
                       + r.getRoomType()      + DELIMITER
                       + r.getPricePerNight() + DELIMITER
                       + r.isAvailable());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving rooms: " + e.getMessage());
        }
    }

    public void addRoom(Room room) {
        // FileWriter in append mode (Week 5 - Appending)
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ROOMS_FILE, true))) {
            bw.write(room.getRoomNumber()    + DELIMITER
                   + room.getRoomType()      + DELIMITER
                   + room.getPricePerNight() + DELIMITER
                   + room.isAvailable());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error adding room: " + e.getMessage());
        }
    }

    public void updateRoomAvailability(int roomNumber, boolean available) {
        List<Room> rooms = loadAllRooms();
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                r.setAvailable(available);
                break;
            }
        }
        saveAllRooms(rooms);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  GUEST  FILE OPERATIONS
    // ════════════════════════════════════════════════════════════════════════

    public List<Guest> loadAllGuests() {
        List<Guest> guests = new ArrayList<>();
        File f = new File(GUESTS_FILE);
        if (!f.exists()) return guests;

        try (BufferedReader br = new BufferedReader(new FileReader(GUESTS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split("\\|");
                if (parts.length < 4) continue;

                Guest g = new Guest();
                g.setGuestId(Integer.parseInt(parts[0].trim()));
                g.setName(parts[1].trim());
                g.setContactNumber(parts[2].trim());
                g.setEmail(parts[3].trim());
                guests.add(g);
            }
        } catch (IOException e) {
            System.out.println("Error reading guests file: " + e.getMessage());
        }
        return guests;
    }

    public void saveAllGuests(List<Guest> guests) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(GUESTS_FILE, false))) {
            for (Guest g : guests) {
                bw.write(g.getGuestId()       + DELIMITER
                       + g.getName()           + DELIMITER
                       + g.getContactNumber()  + DELIMITER
                       + g.getEmail());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving guests: " + e.getMessage());
        }
    }

    public void addGuest(Guest guest) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(GUESTS_FILE, true))) {
            bw.write(guest.getGuestId()       + DELIMITER
                   + guest.getName()           + DELIMITER
                   + guest.getContactNumber()  + DELIMITER
                   + guest.getEmail());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error adding guest: " + e.getMessage());
        }
    }

    public int getNextGuestId() {
        List<Guest> guests = loadAllGuests();
        return guests.isEmpty() ? 1001 : guests.get(guests.size() - 1).getGuestId() + 1;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  BOOKING  FILE OPERATIONS
    // ════════════════════════════════════════════════════════════════════════

    public List<Booking> loadAllBookings() {
        List<Booking> bookings = new ArrayList<>();
        File f = new File(BOOKINGS_FILE);
        if (!f.exists()) return bookings;

        try (BufferedReader br = new BufferedReader(new FileReader(BOOKINGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] p = line.split("\\|");
                if (p.length < 10) continue;

                Booking b = new Booking();
                b.setBookingId(Integer.parseInt(p[0].trim()));
                b.setRoomNumber(Integer.parseInt(p[1].trim()));
                b.setGuestId(Integer.parseInt(p[2].trim()));
                b.setGuestName(p[3].trim());
                b.setRoomType(p[4].trim());
                b.setPricePerNight(Double.parseDouble(p[5].trim()));
                b.setCheckInDate(LocalDate.parse(p[6].trim()));
                b.setCheckOutDate(LocalDate.parse(p[7].trim()));
                b.setStatus(Booking.BookingStatus.valueOf(p[8].trim()));
                b.calculateBill();
                bookings.add(b);
            }
        } catch (IOException e) {
            System.out.println("Error reading bookings file: " + e.getMessage());
        }
        return bookings;
    }

    public void saveAllBookings(List<Booking> bookings) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE, false))) {
            for (Booking b : bookings) {
                bw.write(b.getBookingId()      + DELIMITER
                       + b.getRoomNumber()      + DELIMITER
                       + b.getGuestId()         + DELIMITER
                       + b.getGuestName()       + DELIMITER
                       + b.getRoomType()        + DELIMITER
                       + b.getPricePerNight()   + DELIMITER
                       + b.getCheckInDate()     + DELIMITER
                       + b.getCheckOutDate()    + DELIMITER
                       + b.getStatus()          + DELIMITER
                       + b.getTotalBill());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving bookings: " + e.getMessage());
        }
    }

    public void addBooking(Booking booking) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(BOOKINGS_FILE, true))) {
            bw.write(booking.getBookingId()      + DELIMITER
                   + booking.getRoomNumber()      + DELIMITER
                   + booking.getGuestId()         + DELIMITER
                   + booking.getGuestName()       + DELIMITER
                   + booking.getRoomType()        + DELIMITER
                   + booking.getPricePerNight()   + DELIMITER
                   + booking.getCheckInDate()     + DELIMITER
                   + booking.getCheckOutDate()    + DELIMITER
                   + booking.getStatus()          + DELIMITER
                   + booking.getTotalBill());
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error adding booking: " + e.getMessage());
        }
    }

    public int getNextBookingId() {
        List<Booking> bookings = loadAllBookings();
        return bookings.isEmpty() ? 5001 : bookings.get(bookings.size() - 1).getBookingId() + 1;
    }
}

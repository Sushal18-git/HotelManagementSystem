package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Booking;
import com.hotel.model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Dashboard tab - shows summary statistics.
 * Demonstrates various JavaFX layouts: VBox, HBox, GridPane (Week 9).
 */
public class DashboardController {

    private final FileDataStore store = FileDataStore.getInstance();

    public VBox getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        // ── Header ───────────────────────────────────────────────────────────
        Label title = new Label("🏨  Welcome to Grand Vista Hotel");
        title.getStyleClass().add("dashboard-title");

        Label subtitle = new Label("Management Dashboard — Live Overview");
        subtitle.getStyleClass().add("dashboard-subtitle");

        // ── Stats cards ──────────────────────────────────────────────────────
        HBox cards = buildStatCards();
        cards.setAlignment(Pos.CENTER);

        // ── Recent bookings ──────────────────────────────────────────────────
        Label recentLabel = new Label("Recent Bookings");
        recentLabel.getStyleClass().add("section-header");

        VBox recentBox = buildRecentBookings();

        root.getChildren().addAll(title, subtitle, cards, recentLabel, recentBox);
        return root;
    }

    private HBox buildStatCards() {
        List<Room>    rooms    = store.loadAllRooms();
        List<Booking> bookings = store.loadAllBookings();

        long totalRooms     = rooms.size();
        long availableRooms = rooms.stream().filter(Room::isAvailable).count();
        long occupiedRooms  = totalRooms - availableRooms;
        long activeBookings = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED).count();
        double totalRevenue = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
                .mapToDouble(Booking::getTotalBill).sum();

        HBox cards = new HBox(20);
        cards.setAlignment(Pos.CENTER);
        cards.getChildren().addAll(
            buildCard("Total Rooms",       String.valueOf(totalRooms),     "card-blue"),
            buildCard("Available",         String.valueOf(availableRooms), "card-green"),
            buildCard("Occupied",          String.valueOf(occupiedRooms),  "card-orange"),
            buildCard("Active Bookings",   String.valueOf(activeBookings), "card-purple"),
            buildCard("Total Revenue",     "₹" + String.format("%.0f", totalRevenue), "card-teal")
        );
        return cards;
    }

    private VBox buildCard(String label, String value, String styleClass) {
        VBox card = new VBox(8);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setPrefSize(140, 110);
        card.getStyleClass().addAll("stat-card", styleClass);

        Label valLabel = new Label(value);
        valLabel.getStyleClass().add("card-value");

        Label keyLabel = new Label(label);
        keyLabel.getStyleClass().add("card-key");

        card.getChildren().addAll(valLabel, keyLabel);
        return card;
    }

    private VBox buildRecentBookings() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(10));
        box.getStyleClass().add("recent-box");

        List<Booking> bookings = store.loadAllBookings();
        if (bookings.isEmpty()) {
            box.getChildren().add(new Label("  No bookings yet."));
            return box;
        }

        // Header row
        HBox header = buildRow("Booking ID", "Guest", "Room", "Check-In", "Check-Out", "Total", "Status", true);
        box.getChildren().add(header);

        // Show last 5 bookings
        int start = Math.max(0, bookings.size() - 5);
        for (int i = bookings.size() - 1; i >= start; i--) {
            Booking b = bookings.get(i);
            HBox row = buildRow(
                String.valueOf(b.getBookingId()),
                b.getGuestName(),
                "Room " + b.getRoomNumber(),
                b.getCheckInDate().toString(),
                b.getCheckOutDate().toString(),
                "₹" + String.format("%.0f", b.getTotalBill()),
                b.getStatus().toString(),
                false
            );
            box.getChildren().add(row);
        }
        return box;
    }

    private HBox buildRow(String id, String guest, String room,
                          String in, String out, String total, String status, boolean isHeader) {
        HBox row = new HBox(10);
        row.setPadding(new Insets(6, 10, 6, 10));
        if (isHeader) row.getStyleClass().add("table-header");
        else          row.getStyleClass().add("table-row");

        String[] vals = {id, guest, room, in, out, total, status};
        double[] widths = {80, 130, 80, 100, 100, 90, 100};
        for (int i = 0; i < vals.length; i++) {
            Label l = new Label(vals[i]);
            l.setPrefWidth(widths[i]);
            if (isHeader) l.getStyleClass().add("table-header-cell");
            row.getChildren().add(l);
        }
        return row;
    }
}

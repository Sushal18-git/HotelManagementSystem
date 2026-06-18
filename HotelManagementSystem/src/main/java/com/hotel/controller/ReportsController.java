package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Booking;
import com.hotel.model.Room;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.*;

/**
 * Reports tab - occupancy and revenue summaries.
 * Demonstrates Collections.sort() (Week 8) and HashMap usage.
 */
public class ReportsController {

    private final FileDataStore store = FileDataStore.getInstance();

    public VBox getView() {
        VBox root = new VBox(20);
        root.setPadding(new Insets(20));

        Label title = new Label("Reports & Analytics");
        title.getStyleClass().add("tab-title");

        Button btnGenerate = new Button("🔄  Generate Reports");
        btnGenerate.getStyleClass().add("btn-primary");

        VBox reportBox = new VBox(15);
        btnGenerate.setOnAction(e -> {
            reportBox.getChildren().clear();
            reportBox.getChildren().addAll(
                buildOccupancyReport(),
                buildRevenueReport(),
                buildRoomTypeReport()
            );
        });

        // Auto-load
        reportBox.getChildren().addAll(
            buildOccupancyReport(),
            buildRevenueReport(),
            buildRoomTypeReport()
        );

        ScrollPane scroll = new ScrollPane(reportBox);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        root.getChildren().addAll(title, btnGenerate, scroll);
        return root;
    }

    private VBox buildOccupancyReport() {
        List<Room> rooms = store.loadAllRooms();
        long total     = rooms.size();
        long available = rooms.stream().filter(Room::isAvailable).count();
        long occupied  = total - available;
        double occRate = total > 0 ? (occupied * 100.0 / total) : 0;

        VBox box = new VBox(10);
        box.getStyleClass().add("report-card");
        box.setPadding(new Insets(15));

        Label heading = new Label("📊  Occupancy Report");
        heading.getStyleClass().add("report-heading");

        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(8);

        addReportRow(grid, "Total Rooms:",      String.valueOf(total),                    0);
        addReportRow(grid, "Available:",         String.valueOf(available),               1);
        addReportRow(grid, "Occupied:",          String.valueOf(occupied),                2);
        addReportRow(grid, "Occupancy Rate:",    String.format("%.1f%%", occRate),       3);

        box.getChildren().addAll(heading, grid);
        return box;
    }

    private VBox buildRevenueReport() {
        List<Booking> bookings = store.loadAllBookings();

        double totalRevenue     = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
                .mapToDouble(Booking::getTotalBill).sum();
        double pendingRevenue   = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED)
                .mapToDouble(Booking::getTotalBill).sum();
        double totalRoomCharges = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
                .mapToDouble(Booking::getRoomCharges).sum();
        double totalTax         = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT)
                .mapToDouble(Booking::getTaxAmount).sum();

        long totalBookings   = bookings.size();
        long activeBookings  = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CONFIRMED).count();
        long completedBookings = bookings.stream()
                .filter(b -> b.getStatus() == Booking.BookingStatus.CHECKED_OUT).count();

        VBox box = new VBox(10);
        box.getStyleClass().add("report-card");
        box.setPadding(new Insets(15));

        Label heading = new Label("💰  Revenue Report");
        heading.getStyleClass().add("report-heading");

        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(8);

        addReportRow(grid, "Total Bookings:",    String.valueOf(totalBookings),                   0);
        addReportRow(grid, "Active Bookings:",   String.valueOf(activeBookings),                  1);
        addReportRow(grid, "Completed:",         String.valueOf(completedBookings),               2);
        addReportRow(grid, "Room Charges:",      "₹" + String.format("%.2f", totalRoomCharges),  3);
        addReportRow(grid, "Tax Collected:",     "₹" + String.format("%.2f", totalTax),          4);
        addReportRow(grid, "Total Revenue:",     "₹" + String.format("%.2f", totalRevenue),      5);
        addReportRow(grid, "Pending Revenue:",   "₹" + String.format("%.2f", pendingRevenue),    6);

        box.getChildren().addAll(heading, grid);
        return box;
    }

    private VBox buildRoomTypeReport() {
        List<Booking> bookings = store.loadAllBookings();

        // HashMap to aggregate revenue by room type (Week 8 - Collections)
        Map<String, Double> revenueByType = new HashMap<>();
        Map<String, Long>   countByType   = new HashMap<>();

        for (Booking b : bookings) {
            if (b.getStatus() == Booking.BookingStatus.CHECKED_OUT) {
                revenueByType.merge(b.getRoomType(), b.getTotalBill(), Double::sum);
                countByType.merge(b.getRoomType(), 1L, Long::sum);
            }
        }

        // Sort by revenue descending - Collections.sort() (Week 8)
        List<Map.Entry<String, Double>> sorted = new ArrayList<>(revenueByType.entrySet());
        sorted.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        VBox box = new VBox(10);
        box.getStyleClass().add("report-card");
        box.setPadding(new Insets(15));

        Label heading = new Label("🛏  Revenue by Room Type");
        heading.getStyleClass().add("report-heading");

        if (sorted.isEmpty()) {
            box.getChildren().addAll(heading, new Label("  No completed bookings yet."));
            return box;
        }

        GridPane grid = new GridPane();
        grid.setHgap(40); grid.setVgap(8);

        // Header
        Label h1 = new Label("Room Type"); h1.getStyleClass().add("detail-key");
        Label h2 = new Label("Bookings");  h2.getStyleClass().add("detail-key");
        Label h3 = new Label("Revenue");   h3.getStyleClass().add("detail-key");
        grid.add(h1, 0, 0); grid.add(h2, 1, 0); grid.add(h3, 2, 0);

        int row = 1;
        for (Map.Entry<String, Double> e : sorted) {
            Label type = new Label(e.getKey());
            Label cnt  = new Label(String.valueOf(countByType.getOrDefault(e.getKey(), 0L)));
            Label rev  = new Label("₹" + String.format("%.2f", e.getValue()));
            type.getStyleClass().add("detail-val");
            cnt.getStyleClass().add("detail-val");
            rev.getStyleClass().add("detail-val");
            grid.add(type, 0, row);
            grid.add(cnt,  1, row);
            grid.add(rev,  2, row);
            row++;
        }

        box.getChildren().addAll(heading, grid);
        return box;
    }

    private void addReportRow(GridPane grid, String key, String val, int row) {
        Label k = new Label(key); k.getStyleClass().add("detail-key");
        Label v = new Label(val); v.getStyleClass().add("detail-val");
        grid.add(k, 0, row);
        grid.add(v, 1, row);
    }
}

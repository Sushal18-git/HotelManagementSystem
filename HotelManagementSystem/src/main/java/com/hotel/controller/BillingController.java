package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Booking;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Billing tab - displays detailed invoices.
 * Billing management is one of the professor's extra 5 features.
 * Uses VBox, HBox, GridPane layouts (Week 9).
 */
public class BillingController {

    private final FileDataStore store = FileDataStore.getInstance();
    private VBox                billDisplay;
    private ComboBox<String>    cmbBookings;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Billing & Invoices");
        title.getStyleClass().add("tab-title");

        // Selector bar
        HBox selector = new HBox(10);
        selector.setAlignment(Pos.CENTER_LEFT);

        cmbBookings = new ComboBox<>();
        cmbBookings.setPromptText("Select Booking ID");
        cmbBookings.setPrefWidth(200);
        refreshBookingCombo();

        Button btnView = new Button("🧾  View Invoice");
        btnView.getStyleClass().add("btn-primary");
        btnView.setOnAction(e -> loadBillFromCombo());

        Button btnRefresh = new Button("🔄 Refresh");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refreshBookingCombo());

        selector.getChildren().addAll(
                new Label("Select Booking:"), cmbBookings, btnView, btnRefresh);

        // Bill display area
        billDisplay = new VBox(8);
        billDisplay.setPadding(new Insets(20));
        billDisplay.getStyleClass().add("bill-card");
        billDisplay.setMinHeight(400);

        ScrollPane scroll = new ScrollPane(billDisplay);
        scroll.setFitToWidth(true);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label hint = new Label("Select a booking above and click View Invoice,\nor checkout a guest from the Bookings tab.");
        hint.getStyleClass().add("hint-label");
        hint.setWrapText(true);
        billDisplay.getChildren().add(hint);

        root.getChildren().addAll(title, selector, scroll);
        return root;
    }

    private void loadBillFromCombo() {
        String selected = cmbBookings.getValue();
        if (selected == null) return;
        int bookingId = Integer.parseInt(selected.split(" -")[0].trim());
        List<Booking> all = store.loadAllBookings();
        for (Booking b : all) {
            if (b.getBookingId() == bookingId) {
                showBill(b);
                return;
            }
        }
    }

    /**
     * Renders a detailed bill invoice in the billing tab.
     * Called from BookingsController after checkout.
     * Demonstrates billing management (professor's extra feature).
     */
    public void showBill(Booking b) {
        billDisplay.getChildren().clear();

        // ── Invoice Header ────────────────────────────────────────────────
        Label hotelName = new Label("🏨  GRAND VISTA HOTEL");
        hotelName.getStyleClass().add("invoice-hotel");

        Label address = new Label("MG Road, Udupi, Karnataka – 576101\nPhone: +91-820-2222222");
        address.getStyleClass().add("invoice-address");
        address.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Separator sep1 = new Separator();
        Separator sep2 = new Separator();
        Separator sep3 = new Separator();

        Label invoiceTitle = new Label("INVOICE");
        invoiceTitle.getStyleClass().add("invoice-title");

        // ── Booking Details (GridPane layout – Week 9) ────────────────────
        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(8);
        details.setPadding(new Insets(10, 0, 10, 0));

        addDetailRow(details, "Booking ID:",   String.valueOf(b.getBookingId()),    0);
        addDetailRow(details, "Guest Name:",   b.getGuestName(),                   1);
        addDetailRow(details, "Room Number:",  String.valueOf(b.getRoomNumber()),   2);
        addDetailRow(details, "Room Type:",    b.getRoomType(),                    3);
        addDetailRow(details, "Check-In:",     b.getCheckInDate().toString(),      4);
        addDetailRow(details, "Check-Out:",    b.getCheckOutDate().toString(),     5);
        addDetailRow(details, "Nights Stayed:",String.valueOf(b.getNumberOfNights()),6);
        addDetailRow(details, "Status:",       b.getStatus().toString(),           7);

        // ── Bill Breakdown ────────────────────────────────────────────────
        Label breakdownTitle = new Label("Bill Breakdown");
        breakdownTitle.getStyleClass().add("section-header");

        GridPane bill = new GridPane();
        bill.setHgap(20);
        bill.setVgap(8);
        bill.setPadding(new Insets(10, 0, 10, 40));

        addBillRow(bill, "Room Rate:",
                "₹" + String.format("%.2f", b.getPricePerNight()) + " × " + b.getNumberOfNights() + " night(s)",
                "₹" + String.format("%.2f", b.getRoomCharges()), 0, false);
        addBillRow(bill, "Service Charge (10%):", "",
                "₹" + String.format("%.2f", b.getServiceCharges()), 1, false);
        addBillRow(bill, "GST (18%):", "",
                "₹" + String.format("%.2f", b.getTaxAmount()), 2, false);

        Separator billSep = new Separator();

        addBillRow(bill, "TOTAL AMOUNT:", "", "₹" + String.format("%.2f", b.getTotalBill()), 3, true);

        // ── Footer ────────────────────────────────────────────────────────
        Label footer = new Label("Thank you for staying at Grand Vista Hotel!\nWe look forward to welcoming you again.");
        footer.getStyleClass().add("invoice-footer");
        footer.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        VBox container = new VBox(8);
        container.setAlignment(Pos.CENTER);
        container.getChildren().addAll(hotelName, address, sep1,
                invoiceTitle, sep2, details, sep3,
                breakdownTitle, bill, billSep, footer);

        billDisplay.getChildren().add(container);
    }

    private void addDetailRow(GridPane grid, String key, String val, int row) {
        Label k = new Label(key); k.getStyleClass().add("detail-key");
        Label v = new Label(val); v.getStyleClass().add("detail-val");
        grid.add(k, 0, row);
        grid.add(v, 1, row);
    }

    private void addBillRow(GridPane grid, String label, String detail,
                            String amount, int row, boolean isTotal) {
        Label l = new Label(label);
        Label d = new Label(detail);
        Label a = new Label(amount);
        if (isTotal) {
            l.getStyleClass().add("bill-total-label");
            a.getStyleClass().add("bill-total-amount");
        } else {
            l.getStyleClass().add("bill-label");
            a.getStyleClass().add("bill-amount");
        }
        grid.add(l, 0, row);
        grid.add(d, 1, row);
        grid.add(a, 2, row);
    }

    public void refreshBookingCombo() {
        List<Booking> bookings = store.loadAllBookings();
        javafx.collections.ObservableList<String> items =
                javafx.collections.FXCollections.observableArrayList();
        for (Booking b : bookings)
            items.add(b.getBookingId() + " - " + b.getGuestName()
                    + " (Room " + b.getRoomNumber() + ")");
        cmbBookings.setItems(items);
    }
}

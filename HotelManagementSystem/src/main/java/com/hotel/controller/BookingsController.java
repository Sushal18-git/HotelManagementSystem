package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Booking;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Bookings tab - book and checkout rooms.
 * Uses ComboBox, DatePicker, TableView (Week 9 Scene Builder components).
 * Demonstrates Polymorphism and Collections (Weeks 1, 8).
 */
public class BookingsController {

    private final FileDataStore         store = FileDataStore.getInstance();
    private TableView<Booking>          tableView;
    private ObservableList<Booking>     bookingData;

    // Form controls
    private ComboBox<String>            cmbGuest;
    private ComboBox<String>            cmbRoom;
    private DatePicker                  dpCheckIn;
    private DatePicker                  dpCheckOut;
    private Label                       lblBillPreview;

    // For checkout
    private final BillingController     billingController;

    public BookingsController(BillingController billingController) {
        this.billingController = billingController;
    }

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Booking Management");
        title.getStyleClass().add("tab-title");

        HBox content = new HBox(20);
        VBox tableBox = buildTable();
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        content.getChildren().addAll(buildForm(), tableBox);

        root.getChildren().addAll(title, content);
        return root;
    }

    // ── Booking Form ──────────────────────────────────────────────────────
    private VBox buildForm() {
        VBox formBox = new VBox(10);
        formBox.getStyleClass().add("form-card");
        formBox.setPadding(new Insets(15));
        formBox.setPrefWidth(280);

        Label formTitle = new Label("New Booking");
        formTitle.getStyleClass().add("form-title");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        // ComboBox for guest selection (Scene Builder component)
        cmbGuest = new ComboBox<>();
        cmbGuest.setPromptText("Select Guest");
        cmbGuest.setPrefWidth(200);
        refreshGuestCombo();

        // ComboBox for available rooms
        cmbRoom = new ComboBox<>();
        cmbRoom.setPromptText("Select Room");
        cmbRoom.setPrefWidth(200);
        refreshRoomCombo();

        // DatePickers (Scene Builder component)
        dpCheckIn  = new DatePicker(LocalDate.now());
        dpCheckOut = new DatePicker(LocalDate.now().plusDays(1));

        dpCheckIn.setPrefWidth(200);
        dpCheckOut.setPrefWidth(200);

        // Bill preview label - updates on date change
        lblBillPreview = new Label("Bill preview will appear here");
        lblBillPreview.getStyleClass().add("bill-preview");
        lblBillPreview.setWrapText(true);

        dpCheckIn.setOnAction(e  -> updateBillPreview());
        dpCheckOut.setOnAction(e -> updateBillPreview());
        cmbRoom.setOnAction(e    -> updateBillPreview());

        grid.add(new Label("Guest:"),    0, 0); grid.add(cmbGuest,   1, 0);
        grid.add(new Label("Room:"),     0, 1); grid.add(cmbRoom,    1, 1);
        grid.add(new Label("Check-In:"), 0, 2); grid.add(dpCheckIn,  1, 2);
        grid.add(new Label("Check-Out:"),0, 3); grid.add(dpCheckOut, 1, 3);

        Button btnBook    = new Button("✅  Confirm Booking");
        Button btnRefresh = new Button("🔄  Refresh Lists");
        Button btnCheckout = new Button("🏁  Checkout Selected");

        btnBook.getStyleClass().add("btn-primary");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnCheckout.getStyleClass().add("btn-danger");

        btnBook.setPrefWidth(240);
        btnRefresh.setPrefWidth(240);
        btnCheckout.setPrefWidth(240);

        btnBook.setOnAction(e   -> handleBooking());
        btnRefresh.setOnAction(e -> {
            refreshGuestCombo();
            refreshRoomCombo();
        });
        btnCheckout.setOnAction(e -> handleCheckout());

        formBox.getChildren().addAll(formTitle, grid, lblBillPreview,
                btnBook, btnRefresh, btnCheckout);
        return formBox;
    }

    // ── TableView ─────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildTable() {
        tableView = new TableView<>();
        tableView.getStyleClass().add("data-table");
        VBox.setVgrow(tableView, Priority.ALWAYS);

        TableColumn<Booking, Integer>  colId     = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("bookingId"));
        colId.setPrefWidth(60);

        TableColumn<Booking, String>   colGuest  = new TableColumn<>("Guest");
        colGuest.setCellValueFactory(new PropertyValueFactory<>("guestName"));
        colGuest.setPrefWidth(130);

        TableColumn<Booking, Integer>  colRoom   = new TableColumn<>("Room");
        colRoom.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colRoom.setPrefWidth(60);

        TableColumn<Booking, String>   colType   = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colType.setPrefWidth(80);

        TableColumn<Booking, String>   colIn     = new TableColumn<>("Check-In");
        colIn.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));
        colIn.setPrefWidth(100);

        TableColumn<Booking, String>   colOut    = new TableColumn<>("Check-Out");
        colOut.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));
        colOut.setPrefWidth(100);

        TableColumn<Booking, Double>   colBill   = new TableColumn<>("Total (₹)");
        colBill.setCellValueFactory(new PropertyValueFactory<>("totalBill"));
        colBill.setPrefWidth(90);

        TableColumn<Booking, Booking.BookingStatus> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        // Color-code status
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Booking.BookingStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item.toString());
                setStyle(switch (item) {
                    case CONFIRMED    -> "-fx-text-fill: #2ecc71; -fx-font-weight: bold;";
                    case CHECKED_OUT  -> "-fx-text-fill: #3498db; -fx-font-weight: bold;";
                    case CANCELLED    -> "-fx-text-fill: #e74c3c; -fx-font-weight: bold;";
                });
            }
        });

        tableView.getColumns().addAll(colId, colGuest, colRoom, colType,
                colIn, colOut, colBill, colStatus);

        bookingData = FXCollections.observableArrayList(store.loadAllBookings());
        tableView.setItems(bookingData);

        VBox box = new VBox(5, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return box;
    }

    // ── Handlers ──────────────────────────────────────────────────────────
    private void handleBooking() {
        if (cmbGuest.getValue() == null) { AlertHelper.showWarning("Input", "Select a guest."); return; }
        if (cmbRoom.getValue()  == null) { AlertHelper.showWarning("Input", "Select a room.");  return; }
        if (dpCheckIn.getValue() == null || dpCheckOut.getValue() == null) {
            AlertHelper.showWarning("Input", "Select check-in and check-out dates."); return;
        }
        if (!dpCheckOut.getValue().isAfter(dpCheckIn.getValue())) {
            AlertHelper.showError("Date Error", "Check-out must be after check-in."); return;
        }

        // Parse selected guest
        String guestStr = cmbGuest.getValue();
        int guestId = Integer.parseInt(guestStr.split(" - ")[0].trim());
        String guestName = guestStr.split(" - ")[1].trim();

        // Parse selected room
        String roomStr  = cmbRoom.getValue();
        int roomNo      = Integer.parseInt(roomStr.split(" \\|")[0].trim());

        List<Room> rooms = store.loadAllRooms();
        Room selectedRoom = null;
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNo) { selectedRoom = r; break; }
        }
        if (selectedRoom == null || !selectedRoom.isAvailable()) {
            AlertHelper.showError("Unavailable", "Room " + roomNo + " is not available."); return;
        }

        Booking booking = new Booking(
                store.getNextBookingId(),
                roomNo, guestId, guestName,
                selectedRoom.getRoomType().toString(),
                selectedRoom.getPricePerNight(),
                dpCheckIn.getValue(), dpCheckOut.getValue()
        );

        // Save booking and update room availability
        store.addBooking(booking);
        store.updateRoomAvailability(roomNo, false);

        bookingData.add(booking);
        refreshRoomCombo();

        AlertHelper.showInfo("Booking Confirmed",
                "Booking #" + booking.getBookingId() + " confirmed!\n"
              + "Total Bill: ₹" + String.format("%.2f", booking.getTotalBill()));
    }

    private void handleCheckout() {
        Booking selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Selection", "Select a booking to checkout."); return; }
        if (selected.getStatus() != Booking.BookingStatus.CONFIRMED) {
            AlertHelper.showWarning("Invalid", "Only CONFIRMED bookings can be checked out."); return;
        }

        if (AlertHelper.showConfirm("Checkout",
                "Checkout " + selected.getGuestName() + " from Room " + selected.getRoomNumber() + "?")) {
            // Update status
            List<Booking> all = store.loadAllBookings();
            for (Booking b : all) {
                if (b.getBookingId() == selected.getBookingId()) {
                    b.setStatus(Booking.BookingStatus.CHECKED_OUT);
                }
            }
            store.saveAllBookings(all);
            store.updateRoomAvailability(selected.getRoomNumber(), true);

            selected.setStatus(Booking.BookingStatus.CHECKED_OUT);
            tableView.refresh();
            refreshRoomCombo();

            // Show bill in Billing tab
            billingController.showBill(selected);

            AlertHelper.showInfo("Checked Out",
                    selected.getGuestName() + " has been checked out.\nFinal bill: ₹"
                    + String.format("%.2f", selected.getTotalBill())
                    + "\n\nSee the Billing tab for the detailed invoice.");
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private void updateBillPreview() {
        try {
            if (cmbRoom.getValue() == null
                    || dpCheckIn.getValue() == null
                    || dpCheckOut.getValue() == null) return;

            String roomStr = cmbRoom.getValue();
            int roomNo = Integer.parseInt(roomStr.split(" \\|")[0].trim());
            List<Room> rooms = store.loadAllRooms();
            for (Room r : rooms) {
                if (r.getRoomNumber() == roomNo) {
                    // Temporary booking to compute bill
                    LocalDate in  = dpCheckIn.getValue();
                    LocalDate out = dpCheckOut.getValue();
                    if (out == null || !out.isAfter(in)) return;

                    Booking temp = new Booking(0, roomNo, 0, "Preview",
                            r.getRoomType().toString(), r.getPricePerNight(), in, out);
                    lblBillPreview.setText(
                            "🧾 Bill Preview:\n"
                            + "  Nights: "          + temp.getNumberOfNights() + "\n"
                            + "  Room Charges: ₹"   + String.format("%.2f", temp.getRoomCharges()) + "\n"
                            + "  Service (10%): ₹"  + String.format("%.2f", temp.getServiceCharges()) + "\n"
                            + "  GST (18%): ₹"      + String.format("%.2f", temp.getTaxAmount()) + "\n"
                            + "  ─────────────────\n"
                            + "  Total: ₹"           + String.format("%.2f", temp.getTotalBill())
                    );
                    return;
                }
            }
        } catch (Exception ignored) {}
    }

    public void refreshGuestCombo() {
        List<Guest> guests = store.loadAllGuests();
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Guest g : guests) items.add(g.getGuestId() + " - " + g.getName());
        cmbGuest.setItems(items);
    }

    public void refreshRoomCombo() {
        List<Room> rooms = store.loadAllRooms();
        ObservableList<String> items = FXCollections.observableArrayList();
        // Uses Iterator (Week 8)
        for (Room r : rooms) {
            if (r.isAvailable())
                items.add(r.getRoomNumber() + " | " + r.getRoomType() + " | ₹" + r.getPricePerNight());
        }
        cmbRoom.setItems(items);
    }

    public void refreshTable() {
        bookingData.setAll(store.loadAllBookings());
    }
}

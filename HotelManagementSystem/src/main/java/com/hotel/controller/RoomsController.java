package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Room;
import com.hotel.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Rooms tab - add, view, filter rooms.
 * Uses TableView, ComboBox, TextField (Week 9 Scene Builder controls).
 * Demonstrates Collections (Week 8 - ArrayList, Iterator).
 */
public class RoomsController {

    private final FileDataStore store = FileDataStore.getInstance();

    // TableView columns use PropertyValueFactory - Scene Builder style (Week 9)
    private TableView<Room>              tableView;
    private ObservableList<Room>         roomData;

    // Form controls
    private TextField                    txtRoomNumber;
    private ComboBox<Room.RoomType>      cmbRoomType;
    private TextField                    txtPrice;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Room Management");
        title.getStyleClass().add("tab-title");

        HBox content = new HBox(20);
        content.getChildren().addAll(buildForm(), buildTable());
        HBox.setHgrow(buildTable(), Priority.ALWAYS);

        root.getChildren().addAll(title, buildFilterBar(), content);
        return root;
    }

    // ── Add Room Form (GridPane layout – Week 9) ──────────────────────────
    private VBox buildForm() {
        VBox formBox = new VBox(10);
        formBox.getStyleClass().add("form-card");
        formBox.setPadding(new Insets(15));
        formBox.setPrefWidth(250);

        Label formTitle = new Label("Add New Room");
        formTitle.getStyleClass().add("form-title");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        txtRoomNumber = new TextField();
        txtRoomNumber.setPromptText("e.g. 305");

        // ComboBox - Scene Builder component (Week 9 extra feature)
        cmbRoomType = new ComboBox<>(
                FXCollections.observableArrayList(Room.RoomType.values()));
        cmbRoomType.setPromptText("Select Type");
        cmbRoomType.setPrefWidth(180);

        // Auto-fill price on type selection
        cmbRoomType.setOnAction(e -> {
            Room.RoomType selected = cmbRoomType.getValue();
            if (selected != null)
                txtPrice.setText(String.valueOf(selected.getBasePrice()));
        });

        txtPrice = new TextField();
        txtPrice.setPromptText("Price per night");

        grid.add(new Label("Room No:"),  0, 0); grid.add(txtRoomNumber, 1, 0);
        grid.add(new Label("Type:"),     0, 1); grid.add(cmbRoomType,   1, 1);
        grid.add(new Label("Price (₹):"),0, 2); grid.add(txtPrice,      1, 2);

        Button btnAdd = new Button("➕  Add Room");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setPrefWidth(200);
        btnAdd.setOnAction(e -> handleAddRoom());

        Button btnClear = new Button("🗑  Clear");
        btnClear.getStyleClass().add("btn-secondary");
        btnClear.setPrefWidth(200);
        btnClear.setOnAction(e -> clearForm());

        formBox.getChildren().addAll(formTitle, grid, btnAdd, btnClear);
        return formBox;
    }

    // ── Filter bar ────────────────────────────────────────────────────────
    private HBox buildFilterBar() {
        HBox bar = new HBox(10);
        bar.setPadding(new Insets(5));

        ComboBox<String> cmbFilter = new ComboBox<>(
                FXCollections.observableArrayList("All Rooms", "Available Only", "Occupied Only"));
        cmbFilter.setValue("All Rooms");
        cmbFilter.setOnAction(e -> filterRooms(cmbFilter.getValue()));
        
        Button btnRefresh = new Button("Refresh");

         btnRefresh.setOnAction(e -> {
         cmbFilter.setValue("All Rooms");  // reset filter
         refreshTable();                  // reload data
            });
        // Table auto-refreshes when tab is selected (handled in MainApp listener)
        bar.getChildren().addAll(new Label("Filter:"), cmbFilter);
        return bar;
    }

    // ── TableView (Scene Builder component – Week 9) ──────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildTable() {
        tableView = new TableView<>();
        tableView.getStyleClass().add("data-table");
        VBox.setVgrow(tableView, Priority.ALWAYS);

        TableColumn<Room, Integer> colNo    = new TableColumn<>("Room No");
        colNo.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));
        colNo.setPrefWidth(80);

        TableColumn<Room, Room.RoomType> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("roomType"));
        colType.setPrefWidth(100);

        TableColumn<Room, Double> colPrice  = new TableColumn<>("Price/Night (₹)");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("pricePerNight"));
        colPrice.setPrefWidth(130);

        TableColumn<Room, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("availabilityStatus"));
        colStatus.setPrefWidth(100);

        // Color-code availability status
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(item.equals("Available")
                        ? "-fx-text-fill: #2ecc71; -fx-font-weight: bold;"
                        : "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
        });

        tableView.getColumns().addAll(colNo, colType, colPrice, colStatus);

        roomData = FXCollections.observableArrayList(store.loadAllRooms());
        tableView.setItems(roomData);

        VBox tableBox = new VBox(5, tableView);
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        return tableBox;
    }

    // ── Handlers ──────────────────────────────────────────────────────────
    private void handleAddRoom() {
        try {
            String numStr = txtRoomNumber.getText().trim();
            if (numStr.isEmpty()) { AlertHelper.showWarning("Input Error", "Enter a room number."); return; }

            int roomNo = Integer.parseInt(numStr);

            // Duplicate check - Iterator usage (Week 8)
            List<Room> existing = store.loadAllRooms();
            for (Room r : existing) {
                if (r.getRoomNumber() == roomNo) {
                    AlertHelper.showError("Duplicate", "Room " + roomNo + " already exists.");
                    return;
                }
            }

            if (cmbRoomType.getValue() == null) { AlertHelper.showWarning("Input Error", "Select a room type."); return; }
            double price = Double.parseDouble(txtPrice.getText().trim());
            if (price <= 0) { AlertHelper.showWarning("Input Error", "Price must be positive."); return; }

            Room room = new Room(roomNo, cmbRoomType.getValue(), price);
            store.addRoom(room);
            roomData.add(room);
            clearForm();
            AlertHelper.showInfo("Success", "Room " + roomNo + " added successfully!");

        } catch (NumberFormatException ex) {
            AlertHelper.showError("Format Error", "Room number and price must be valid numbers.");
        }
    }

    private void filterRooms(String filter) {
        List<Room> all = store.loadAllRooms();
        List<Room> filtered = switch (filter) {
            case "Available Only" -> all.stream().filter(Room::isAvailable).toList();
            case "Occupied Only"  -> all.stream().filter(r -> !r.isAvailable()).toList();
            default               -> all;
        };
        roomData.setAll(filtered);
    }

    public void refreshTable() {
        roomData.setAll(store.loadAllRooms());
    }

    private void clearForm() {
        txtRoomNumber.clear();
        cmbRoomType.setValue(null);
        txtPrice.clear();
    }
}

package com.hotel.controller;

import com.hotel.dao.FileDataStore;
import com.hotel.model.Guest;
import com.hotel.util.AlertHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Guests tab - register and manage guests.
 * Uses TableView, TextField, GridPane (Week 9 components).
 * Demonstrates Collections (Week 8 - ArrayList).
 */
public class GuestsController {

    private final FileDataStore      store = FileDataStore.getInstance();
    private TableView<Guest>         tableView;
    private ObservableList<Guest>    guestData;

    private TextField txtName, txtContact, txtEmail;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));

        Label title = new Label("Guest Management");
        title.getStyleClass().add("tab-title");

        HBox content = new HBox(20);
        VBox tableBox = buildTable();
        HBox.setHgrow(tableBox, Priority.ALWAYS);
        content.getChildren().addAll(buildForm(), tableBox);

        root.getChildren().addAll(title, content);
        return root;
    }

    // ── Form (GridPane – Week 9) ──────────────────────────────────────────
    private VBox buildForm() {
        VBox formBox = new VBox(10);
        formBox.getStyleClass().add("form-card");
        formBox.setPadding(new Insets(15));
        formBox.setPrefWidth(260);

        Label formTitle = new Label("Register Guest");
        formTitle.getStyleClass().add("form-title");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        txtName    = new TextField(); txtName.setPromptText("Full Name");
        txtContact = new TextField(); txtContact.setPromptText("10-digit number");
        txtEmail   = new TextField(); txtEmail.setPromptText("email@example.com");

        grid.add(new Label("Name:"),    0, 0); grid.add(txtName,    1, 0);
        grid.add(new Label("Contact:"), 0, 1); grid.add(txtContact, 1, 1);
        grid.add(new Label("Email:"),   0, 2); grid.add(txtEmail,   1, 2);

        Button btnAdd   = new Button("➕  Register Guest");
        Button btnClear = new Button("🗑  Clear");
        btnAdd.getStyleClass().add("btn-primary");
        btnClear.getStyleClass().add("btn-secondary");
        btnAdd.setPrefWidth(210); btnClear.setPrefWidth(210);

        btnAdd.setOnAction(e -> handleAddGuest());
        btnClear.setOnAction(e -> clearForm());

        // Delete selected guest button
        Button btnDelete = new Button("❌  Remove Selected");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setPrefWidth(210);
        btnDelete.setOnAction(e -> handleDeleteGuest());

        formBox.getChildren().addAll(formTitle, grid, btnAdd, btnClear, btnDelete);
        return formBox;
    }

    // ── TableView ─────────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private VBox buildTable() {
        tableView = new TableView<>();
        tableView.getStyleClass().add("data-table");
        VBox.setVgrow(tableView, Priority.ALWAYS);

        TableColumn<Guest, Integer> colId      = new TableColumn<>("Guest ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("guestId"));
        colId.setPrefWidth(80);

        TableColumn<Guest, String> colName     = new TableColumn<>("Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(150);

        TableColumn<Guest, String> colContact  = new TableColumn<>("Contact");
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));
        colContact.setPrefWidth(120);

        TableColumn<Guest, String> colEmail    = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(200);

        tableView.getColumns().addAll(colId, colName, colContact, colEmail);

        guestData = FXCollections.observableArrayList(store.loadAllGuests());
        tableView.setItems(guestData);

        VBox box = new VBox(5, tableView);
        VBox.setVgrow(tableView, Priority.ALWAYS);
        return box;
    }

    // ── Handlers ──────────────────────────────────────────────────────────
    private void handleAddGuest() {
        String name    = txtName.getText().trim();
        String contact = txtContact.getText().trim();
        String email   = txtEmail.getText().trim();

        if (name.isEmpty() || contact.isEmpty() || email.isEmpty()) {
            AlertHelper.showWarning("Input Error", "All fields are required.");
            return;
        }
        if (!contact.matches("\\d{10}")) {
            AlertHelper.showError("Validation Error", "Contact must be a 10-digit number.");
            return;
        }
        if (!email.contains("@")) {
            AlertHelper.showError("Validation Error", "Enter a valid email address.");
            return;
        }

        int id    = store.getNextGuestId();
        Guest g   = new Guest(id, name, contact, email);
        store.addGuest(g);
        guestData.add(g);
        clearForm();
        AlertHelper.showInfo("Success", "Guest registered with ID: " + id);
    }

    private void handleDeleteGuest() {
        Guest selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) { AlertHelper.showWarning("Selection", "Select a guest to remove."); return; }

        if (AlertHelper.showConfirm("Confirm", "Remove guest: " + selected.getName() + "?")) {
            List<Guest> all = store.loadAllGuests();
            all.removeIf(g -> g.getGuestId() == selected.getGuestId());
            store.saveAllGuests(all);
            guestData.remove(selected);
        }
    }

    public void refreshTable() {
        guestData.setAll(store.loadAllGuests());
    }

    private void clearForm() {
        txtName.clear(); txtContact.clear(); txtEmail.clear();
    }
}

package com.hotel;

import com.hotel.controller.*;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

/**
 * MainApp – Entry point for the Hotel Management System.
 *
 * Week 10 Guidelines:
 * ✅ Tab-based JavaFX application
 * ✅ Modular and well-structured code
 * ✅ File-based permanent data storage (no database)
 * ✅ Standalone JavaFX desktop application
 * ✅ Add / view rooms
 * ✅ Book and checkout rooms
 *
 * Professor's extra 5 features:
 * ✅ 1. Permanent storage in .dat files (FileDataStore)
 * ✅ 2. Screen design with different styles/layouts (dark CSS,
 * GridPane/VBox/HBox)
 * ✅ 3. Maven build tool (pom.xml)
 * ✅ 4. Billing management (BillingController + Booking.calculateBill())
 * ✅ 5. Scene Builder components (TableView, ComboBox, DatePicker)
 */
public class MainApp extends Application {

    private RoomsController roomsController;
    private GuestsController guestsController;
    private BookingsController bookingsController;
    private BillingController billingController;
    private ReportsController reportsController;
    private DashboardController dashboardController;

    @Override
    public void start(Stage primaryStage) {

        // ── Initialise all controllers ────────────────────────────────────
        dashboardController = new DashboardController();
        roomsController = new RoomsController();
        guestsController = new GuestsController();
        billingController = new BillingController();
        bookingsController = new BookingsController(billingController);
        reportsController = new ReportsController();

        // ── Build tab pane ────────────────────────────────────────────────
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab tabDash = new Tab("🏠  Dashboard", dashboardController.getView());
        Tab tabRooms = new Tab("🛏  Rooms", roomsController.getView());
        Tab tabGuests = new Tab("👤  Guests", guestsController.getView());
        Tab tabBookings = new Tab("📋  Bookings", bookingsController.getView());
        Tab tabBilling = new Tab("💰  Billing", billingController.getView());
        Tab tabReports = new Tab("📊  Reports", reportsController.getView());

        tabPane.getTabs().addAll(
                tabDash, tabRooms, tabGuests, tabBookings, tabBilling, tabReports);

        // Refresh dashboard when switching to it
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, old, nw) -> {
            if (nw == tabDash)
                tabDash.setContent(dashboardController.getView());
            if (nw == tabReports)
                tabReports.setContent(reportsController.getView());
            if (nw == tabBilling)
                billingController.refreshBookingCombo();
        });

        // ── Root layout ───────────────────────────────────────────────────
        BorderPane root = new BorderPane();
        root.setTop(buildTopBar());
        root.setCenter(tabPane);

        // ── Scene with CSS stylesheet (Week 9 – Screen design with styles) ──
        Scene scene = new Scene(root, 1100, 700);
        scene.getStylesheets().add(
                getClass().getResource("/com/hotel/css/styles.css").toExternalForm());

        primaryStage.setTitle("🏨  Grand Vista Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.getStyleClass().add("top-bar");
        bar.setPadding(new Insets(10, 20, 10, 20));

        Label logo = new Label("🏨  Grand Vista Hotel — Management System");
        logo.getStyleClass().add("top-bar-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label version = new Label("v1.0  |  OSDL Week 10");
        version.getStyleClass().add("top-bar-version");

        bar.getChildren().addAll(logo, spacer, version);
        return bar;
    }

    public static void main(String[] args) {
        launch(args);
    }
}

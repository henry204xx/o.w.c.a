package com.labpro.controller.admin;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import com.labpro.controller.auth.AccountSwitchController;
import com.labpro.datahandler.DataStore;
import com.labpro.utils.FXMLUtils;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;


public class AdminMainLayout {
 
    @FXML private VBox contentArea;
    @FXML private Label digitalClock;
    // Navigation buttons
    @FXML private VBox menuVBox;

    @FXML private Button settingsButton;
    
    // Account buttons
    @FXML private Button switchAccountBtn;
    @FXML private Button logoutBtn;
    
    private Button currentActiveButton;
    private Thread clockThread;
    private Clock clockRunnable;


    private Map<String, Button> buttonMap = new HashMap<>();
    private final Map<Button, Runnable> buttonActionMap = new HashMap<>();

    @FXML 
    private void initialize() {
        buttonActionMap.put(settingsButton, () -> {
            loadSettings();
            setActiveButton(settingsButton);
        });

        // Setup digital clock
        setupDigitalClock();
        
        // Setup button actions
        setupButtonActions();

        // Put side bar default buttons
        putDefaultButtons();
        loadDashboard();
        setActiveButton(buttonMap.get("Dashboard"));
    }

    private void putDefaultButtons(){
        addVBoxButton("Dashboard", () -> loadDashboard());
        addVBoxButton("Shipment Management", () -> loadShipmentManagement());
        addVBoxButton("Courier Management", () -> loadCourierManagement());
        addVBoxButton("Parcel Management", () -> loadParcelManagement());
//        addVBoxButton("Statistics", () -> loadStatistics());
    }

    private void setupDigitalClock() {
        if (digitalClock != null) {
            clockRunnable = new Clock(digitalClock);
            clockThread = new Thread(clockRunnable);
            clockThread.setDaemon(true); // So the thread doesn't prevent app from exiting
            clockThread.start();
        }
    }

    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        digitalClock.setText(now.format(formatter));
    }
        
    private void setupButtonActions() {
        // Setup account switching dan logout
        if (switchAccountBtn != null) {
            switchAccountBtn.setOnAction(this::handleSwitchAccount);
        }
        
        if (logoutBtn != null) {
            logoutBtn.setOnAction(this::handleLogout);
        }
    }

    @FXML
    private void onClickBtn(ActionEvent event) {
        Object source = event.getSource();
        Runnable action = buttonActionMap.get(source);
//        setActiveButton((Button) source);

        if (action != null) {
            try {
                action.run();
            } catch (Exception e) {
                System.err.println("Error executing button action: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            System.err.println("No action defined for button: " + source);
        }
    }
    
    private void loadDashboard() {
        System.out.println("Loading Dashboard...");
        FXMLUtils.loadView(contentArea, "/fxml/admin/admin-dashboard.fxml", new AdminDashboardController());
    }
    
    private void loadShipmentManagement() {
        System.out.println("Loading Shipment Management...");
        FXMLUtils.loadView(contentArea, "/fxml/admin/shipment-management.fxml", new ShipmentManagementController());
    }
    
    private void loadCourierManagement() {
        System.out.println("Loading Courier Management...");
        FXMLUtils.loadView(contentArea, "/fxml/admin/courier-management.fxml", new CourierManagementController());
    }
    
    private void loadParcelManagement() {
        System.out.println("Loading Parcel Management...");
        FXMLUtils.loadView(contentArea, "/fxml/admin/parcel-management.fxml", new ParcelManagementController());
    }

    private void loadSettings() {
        System.out.println("Loading Settings...");
        FXMLUtils.loadView(contentArea, "/fxml/admin/settings.fxml", new SettingsController());
    }
    
//    private void loadStatistics() {
//        System.out.println("Loading Statistik...");
//        FXMLUtils.loadView(contentArea, "/fxml/statistics/statistics.fxml", new StatisticsController());
//    }
    
    private void setActiveButton(Button button) {
        // Remove active class dari button sebelumnya
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("active");
        }
        
        // Set button baru sebagai active
        currentActiveButton = button;
        if (currentActiveButton != null && !currentActiveButton.getStyleClass().contains("active")) {
            currentActiveButton.getStyleClass().add("active");
        }
    }
    
    private void handleSwitchAccount(ActionEvent event) {
        System.out.println("Switch Account clicked");
        try {
             // Load FXML halaman ganti akun
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/account-switch.fxml"));
            Parent root = loader.load();

            // Ambil stage utama dari tombol
            Stage stage = (Stage) switchAccountBtn.getScene().getWindow();

            // Set controller-nya agar punya akses ke stage
            AccountSwitchController controller = loader.getController();
            controller.setPrimaryStage(stage); // penting agar switch bisa kembali ke dashboard

            // Buat scene baru dan pasang stylesheet
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

            // Ganti scene
            stage.setScene(scene);
            stage.setTitle("Ganti Akun - O.W.C.A Logistics");
        } catch (Exception e) {
            System.err.println("Error loading account switch: " + e.getMessage());
            // Fallback: tampilkan pesan
            showErrorMessage("Halaman ganti akun belum tersedia");
        }
    }
    
    private void handleLogout(ActionEvent event) {
        System.out.println("Logout clicked");
        try {
            // Clear current account
            DataStore.currentAccount = null;
            
            // Redirect ke login page (implementasi sesuai kebutuhan)
            // Untuk sementara, tutup aplikasi atau kembali ke login
            javafx.application.Platform.exit();
            
        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
        }
    }
    
    private void showErrorMessage(String message) {
        contentArea.getChildren().clear();
        javafx.scene.control.Label errorLabel = new javafx.scene.control.Label(message);
        errorLabel.setStyle("-fx-text-fill: orange; -fx-font-size: 16px; -fx-padding: 20px;");
        contentArea.getChildren().add(errorLabel);
    }
    
    // Cleanup ketika controller di-destroy
    public void cleanup() {
        if (clockRunnable != null) {
            clockRunnable.stopClock();
        }
    }

    public void addPluginButton(String name, String path, Object controller){
        addVBoxButton(name, () -> FXMLUtils.loadView(contentArea, path, controller));
    }

    public void removePluginButton(String name){
        Button button = buttonMap.get(name);
        if (button != null) {
            menuVBox.getChildren().remove(button);
            buttonMap.remove(name);
            buttonActionMap.remove(button);
        }
    }

    public void addVBoxButton(String name, Runnable action) {
        Button button = new Button(name);
        button.setMaxWidth(Double.MAX_VALUE);

        button.setOnAction(this::onClickBtn);

        menuVBox.getChildren().add(button);
        buttonActionMap.put(button, () -> {
            action.run();
            setActiveButton(button);
        });
        buttonMap.put(name, button);
    }
}
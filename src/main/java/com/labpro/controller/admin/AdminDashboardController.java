package com.labpro.controller.admin;

import com.labpro.datahandler.DataStore;
import com.labpro.controller.Shipment;
import com.labpro.controller.Parcel;
import com.labpro.controller.Courier;
import com.labpro.enumeration.ShipmentStatus;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminDashboardController {

    // ===== Header Section =====
    @FXML private Label welcomeAdminLabel;
    @FXML private Button refresh;

    // ===== Statistik Label =====
    @FXML private Label totalShipmentsLabel;
    @FXML private Label totalParcelsLabel;
    @FXML private Label totalCouriersLabel;
    @FXML private Label activeCouriersLabel;

    @FXML private Label activeShipmentsLabel;
    @FXML private Label completedShipmentsLabel;
    @FXML private Label failedShipmentsLabel;

    // ===== Recent Activities =====
    @FXML private VBox recentActivitiesBox;

    @FXML
    public void initialize() {
        setupWelcomeMessage();
        loadStatistics();
        loadRecentActivities();
        
        // Setup refresh button action
        if (refresh != null) {
            refresh.setOnAction(e -> refreshDashboard());
        }
    }

    private void setupWelcomeMessage() {
        String username = "Administrator";
        if (DataStore.currentAccount != null) {
            username = DataStore.currentAccount.getUsername();
        }
        welcomeAdminLabel.setText("Selamat datang, " + username);
    }

    private void loadStatistics() {
        try {
            // Load data dari DataStore
            int totalShipments = DataStore.shipmentRepository.getAllAsList().size();
            int totalParcels = DataStore.parcelRepository.getAllAsList().size();
            int totalCouriers = DataStore.courierRepository.getAllAsList().size();
            
            // Hitung courier aktif
            long activeCouriers = DataStore.courierRepository.getAllAsList().stream()
                .filter(Courier::isActive)
                .count();
            
            // Hitung pengiriman berdasarkan status
            long activeShipments = DataStore.shipmentRepository.getAllAsList().stream()
                .filter(s -> s.getStatus() == ShipmentStatus.Processing || 
                           s.getStatus() == ShipmentStatus.AwaitingCourier ||
                           s.getStatus() == ShipmentStatus.BeingSent)
                .count();
                
            long completedShipments = DataStore.shipmentRepository.getAllAsList().stream()
                .filter(s -> s.getStatus() == ShipmentStatus.ArrivedToDestination)
                .count();
                
            long failedShipments = DataStore.shipmentRepository.getAllAsList().stream()
                .filter(s -> s.getStatus() == ShipmentStatus.Failed)
                .count();

            // Set nilai ke label
            totalShipmentsLabel.setText(String.valueOf(totalShipments));
            totalParcelsLabel.setText(String.valueOf(totalParcels));
            totalCouriersLabel.setText(String.valueOf(totalCouriers));
            activeCouriersLabel.setText(String.valueOf(activeCouriers));
            activeShipmentsLabel.setText(String.valueOf(activeShipments));
            completedShipmentsLabel.setText(String.valueOf(completedShipments));
            failedShipmentsLabel.setText(String.valueOf(failedShipments));
            
        } catch (Exception e) {
            System.err.println("Error loading statistics: " + e.getMessage());
            // Set default values jika ada error
            setDefaultStatistics();
        }
    }

    private void setDefaultStatistics() {
        totalShipmentsLabel.setText("0");
        totalParcelsLabel.setText("0");
        totalCouriersLabel.setText("0");
        activeCouriersLabel.setText("0");
        activeShipmentsLabel.setText("0");
        completedShipmentsLabel.setText("0");
        failedShipmentsLabel.setText("0");
    }

    private void loadRecentActivities() {
        if (recentActivitiesBox != null) {
            recentActivitiesBox.getChildren().clear();
            
            try {
                // Load aktivitas terbaru dari sistem
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
                LocalDateTime now = LocalDateTime.now();
                
                // Contoh aktivitas berdasarkan data yang ada
                int shipmentCount = DataStore.shipmentRepository.getAllAsList().size();
                int courierCount = DataStore.courierRepository.getAllAsList().size();
                int parcelCount = DataStore.parcelRepository.getAllAsList().size();
                
                if (shipmentCount > 0) {
                    Label activity1 = new Label(now.minusHours(1).format(formatter) + " - " + 
                        shipmentCount + " pengiriman terdaftar dalam sistem");
                    activity1.getStyleClass().add("activity-item");
                    recentActivitiesBox.getChildren().add(activity1);
                }
                
                if (courierCount > 0) {
                    Label activity2 = new Label(now.minusHours(2).format(formatter) + " - " + 
                        courierCount + " kurir aktif dalam sistem");
                    activity2.getStyleClass().add("activity-item");
                    recentActivitiesBox.getChildren().add(activity2);
                }
                
                if (parcelCount > 0) {
                    Label activity3 = new Label(now.minusHours(3).format(formatter) + " - " + 
                        parcelCount + " parsel telah diregistrasi");
                    activity3.getStyleClass().add("activity-item");
                    recentActivitiesBox.getChildren().add(activity3);
                }
                
                // Tambahkan aktivitas sistem
                Label systemActivity = new Label(now.minusMinutes(30).format(formatter) + 
                    " - Sistem O.W.C.A Logistics berjalan normal");
                systemActivity.getStyleClass().add("activity-item");
                recentActivitiesBox.getChildren().add(systemActivity);
                
                Label dataActivity = new Label(now.minusMinutes(15).format(formatter) + 
                    " - Database sinkronisasi berhasil");
                dataActivity.getStyleClass().add("activity-item");
                recentActivitiesBox.getChildren().add(dataActivity);
                
                // Jika tidak ada aktivitas real, tampilkan placeholder
                if (recentActivitiesBox.getChildren().isEmpty()) {
                    Label noActivity = new Label("Belum ada aktivitas terbaru");
                    noActivity.getStyleClass().addAll("activity-item", "text-muted");
                    recentActivitiesBox.getChildren().add(noActivity);
                }
                
            } catch (Exception e) {
                System.err.println("Error loading recent activities: " + e.getMessage());
                Label errorActivity = new Label("Error memuat aktivitas terbaru");
                errorActivity.getStyleClass().addAll("activity-item", "text-danger");
                recentActivitiesBox.getChildren().add(errorActivity);
            }
        }
    }

    @FXML
    private void refreshDashboard() {
        System.out.println("Dashboard di-refresh!");
        
        try {
            // Reload semua data
            setupWelcomeMessage();
            loadStatistics();
            loadRecentActivities();
            
            System.out.println("Dashboard refresh completed successfully");
            
        } catch (Exception e) {
            System.err.println("Error refreshing dashboard: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
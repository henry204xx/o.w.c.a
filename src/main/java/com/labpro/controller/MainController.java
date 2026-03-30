package com.labpro.controller;

import com.labpro.controller.courier.CourierMainLayout;
import com.labpro.controller.courier.CourierProfileController;
import com.labpro.datahandler.DataStore; // pastikan import ini!
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

public class MainController {
    @FXML private VBox contentArea;

    private Courier currentCourier;

    @FXML
    public void initialize() {
        // Ambil kurir dengan username Snowyy46 untuk testing
        currentCourier = getActiveCourier();

        if (currentCourier == null) {
            System.err.println("Kurir dengan username 'Snowyy46' tidak ditemukan! Silakan cek data repository.");
            // Bisa tambahkan UI info di contentArea jika perlu
            return;
        }
        showDashboard();
    }

    private Courier getActiveCourier() {
        // 1. Pakai method repo yang sudah ada:
        // return DataStore.courierRepository.getByKey("Snowyy46");
        // atau
        // return DataStore.courierRepository.get("Snowyy46");
        // Jika di atas tidak ada, pakai cara manual berikut:
    
        for (Courier c : DataStore.courierRepository.getAllAsList()) {
            if (c.getUsername().equals("Snowyy46")) {
                return c;
            }
        }
        return null;
    }

    public void showDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier-dashboard.fxml"));
            Parent dashboard = loader.load();
            CourierMainLayout dashboardController = loader.getController();
            dashboardController.setCourier(currentCourier);
//            dashboardController.setMainController(this);
            contentArea.getChildren().setAll(dashboard);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void showProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier-profile.fxml"));
            Parent profile = loader.load();
            CourierProfileController profileController = loader.getController();
            profileController.setCourier(currentCourier);
            contentArea.getChildren().setAll(profile);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

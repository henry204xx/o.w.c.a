package com.labpro;

import com.labpro.datahandler.DataStore;
import com.labpro.controller.auth.LoginController;
import com.labpro.utils.FXMLUtils;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;



public class App extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader splashLoader = new FXMLLoader(getClass().getResource("/fxml/splash.fxml"));
            Parent splashRoot = splashLoader.load();
            Scene splashScene = new Scene(splashRoot);
            primaryStage.setScene(splashScene);

            primaryStage.getIcons().add(
                new Image(getClass().getResourceAsStream("/images/logo-xxi.png"))
            );

            primaryStage.setTitle("O.W.C.A Logistics");
            primaryStage.setMinWidth(450);
            primaryStage.setMinHeight(300);
            primaryStage.show();
    
            new Thread(() -> {
                long splashStart = System.currentTimeMillis();
    
                // === Proses loading data yang butuh waktu ===
                try {
                    DataStore.configureAdapter("json");
                    try {
                        DataStore.loadAll("data");
                    } catch (Exception e) {
                        createDummyData();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                FXMLUtils.initializeDependencies();
    
                // === Pastikan splash minimal tampil 3 detik ===
                long elapsed = System.currentTimeMillis() - splashStart;
                long minSplashMillis = 3000; 
                if (elapsed < minSplashMillis) {
                    try {
                        Thread.sleep(minSplashMillis - elapsed);
                    } catch (InterruptedException ignored) {}
                }
    
                javafx.application.Platform.runLater(() -> {
                    try {
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/Login.fxml"));
                        Parent root = loader.load();
    
                        LoginController controller = loader.getController();
                        controller.setPrimaryStage(primaryStage);
    
                        Scene scene = new Scene(root);
                        scene.getStylesheets().addAll(
                            getClass().getResource("/css/style.css").toExternalForm()
                        );
                        applyTheme(scene, DataStore.setting.getTheme());
    
                        primaryStage.setTitle("O.W.C.A Logistics - Login");
                        primaryStage.setScene(scene);
                        primaryStage.setMinWidth(500);
                        primaryStage.setMinHeight(350);
                        primaryStage.show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }).start();
    
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void createDummyData() { }
    public static void main(String[] args) { launch(args); }

    // for applying setting
    private void applyTheme(Scene scene, String themeName) {
        // Dapatkan scene
        if (scene == null) return;

        // Hapus semua styleClass tema khusus pada root
        scene.getRoot().getStyleClass().removeAll("light-theme");

        // Apply class sesuai tema
        if ("Quantum Light".equals(themeName)) {
            scene.getRoot().getStyleClass().add("light-theme");
        }
        // Untuk tema lain ("Quantum Dark" atau "System Default"), stay dark (tidak perlu aksi tambahan)
    }
}

package com.labpro.controller.auth;

import com.labpro.controller.Account;
import com.labpro.controller.admin.AdminMainLayout;
import com.labpro.controller.courier.CourierMainLayout;
import com.labpro.controller.courier.CourierMainPageController;
import com.labpro.controller.plugin.HairuNaraSekininTotteNe;
import com.labpro.controller.plugin.PluginLoader;
import com.labpro.datahandler.DataStore;
import com.labpro.enumeration.AccountType;
import com.labpro.utils.TextEncryption;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AccountSwitchController {

    @FXML
    private TextField switchUsernameField;
    @FXML
    private PasswordField switchPasswordField;
    @FXML
    private Button loginButton;
    @FXML
    private Button clearButton;
    @FXML
    private ProgressIndicator loadingIndicator;
    @FXML
    private Label statusMessage; // <- GANTI dari messageLabel ke statusMessage, sesuai fx:id di FXML

    private Stage primaryStage;

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    // Handle login action
    @FXML
    public void handleLogin() {
        String username = switchUsernameField.getText();
        String password = switchPasswordField.getText();

        loadingIndicator.setVisible(true);

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Username dan Password tidak boleh kosong!", true);
            return;
        }

        Account account = DataStore.accountRepository.findById(username);

//        for(Account a : DataStore.accountRepository.getAllAsList()){
//            a.print();
//        }

        if (account != null) {
            if(!(DataStore.currentAccount.getUsername().equals(username))) {
                String decryptedPassword = TextEncryption.aesDecrypt(account.getPassword());
                if (decryptedPassword.equals(password)) {
                    DataStore.currentAccount = account;
                    showMessage("Login Berhasil!", false);
                    navigateToDashboard(account);
                } else {
                    showMessage("Username atau Password salah!", true);
                }
            } else {
                showMessage("Anda tidak dapat beralih ke akun yang sama!", true);
            }
        } else {
            showMessage("Username tidak ditemukan!", true);
        }
    }

    @FXML
    public void handleClear() {
        switchUsernameField.clear();
        switchPasswordField.clear();
        statusMessage.setText(""); // <- pakai statusMessage, bukan messageLabel
        statusMessage.setStyle(""); // Reset style jika ada
    }

    @FXML
    //back to dashboard
    public void handleBack() {
        if (DataStore.currentAccount != null) {
            navigateToDashboard(DataStore.currentAccount);
        } else {
            showMessage("Tidak ada akun yang sedang login!", true);
        }
    }

    // Show status/error message dengan warna yang sesuai
    private void showMessage(String msg, boolean isError) {
        statusMessage.setText(msg);
        loadingIndicator.setVisible(false);
        if (isError) {
            statusMessage.setStyle("-fx-text-fill: #ef5350;"); // merah (error)
        } else {
            statusMessage.setStyle("-fx-text-fill: #66bb6a;"); // hijau (sukses)
        }
    }

    // Fungsi untuk mengarahkan ke dashboard yang sesuai berdasarkan jenis akun
      private void navigateToDashboard(Account account) {
        try {
            String fxmlPath;
            String title;
            if (account.getAccountType() == AccountType.Admin) {
                fxmlPath = "/fxml/admin/admin-main-layout.fxml";
                title = "Dashboard Admin";
            } else if (account.getAccountType() == AccountType.Courier) {
                fxmlPath = "/fxml/courier/main.fxml";
                title = "Dashboard Kurir";
            } else {
                showMessage("Role tidak diketahui!", true);
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (account.getAccountType() == AccountType.Admin){
                AdminMainLayout layout = loader.getController();
                HairuNaraSekininTotteNe.pluginLoader = new PluginLoader(layout);
            }
            Parent root;

            if(account.getAccountType() == AccountType.Courier){
                // dashboard
                FXMLLoader innerLoader = new FXMLLoader(getClass().getResource("/fxml/courier/courier-dashboard.fxml"));
                CourierMainLayout courierMainLayout = new CourierMainLayout(DataStore.shipmentRepository, DataStore.courierRepository, account);

                innerLoader.setController(courierMainLayout);
                Parent courierView = innerLoader.load();

                // main
                CourierMainPageController courierMainPageController = new CourierMainPageController(courierView);
                loader.setController(courierMainPageController);

                root = loader.load();
            } else {
                root = loader.load();
                if (account.getAccountType() == AccountType.Admin){
                    AdminMainLayout layout = loader.getController();
                    HairuNaraSekininTotteNe.pluginLoader = new PluginLoader(layout);
                }
            }

            Scene scene = new Scene(root);
            // Tambahkan CSS utama
            scene.getStylesheets().addAll(
                getClass().getResource("/css/style.css").toExternalForm()
                // getClass().getResource("/css/main.css").toExternalForm(),
                // getClass().getResource("/css/variable.css").toExternalForm(),
                // getClass().getResource("/css/buttons.css").toExternalForm(),
                // getClass().getResource("/css/tables_lists.css").toExternalForm()
            );

            primaryStage.setScene(scene);
            primaryStage.setTitle(title + " - O.W.C.A Logistics");
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(650);

        } catch (Exception e) {
            e.printStackTrace();
            showMessage("Gagal memuat dashboard!", true);
        }
    }

    // method tambahan untuk kebutuhan unit testing
    public boolean isLoginValid(String username, String password) {
        Account account = DataStore.accountRepository.findById(username);
        if (account == null) return false;
        String decryptedPassword = TextEncryption.aesDecrypt(account.getPassword());
        return decryptedPassword.equals(password) && !username.equals(DataStore.currentAccount.getUsername());
    }
}

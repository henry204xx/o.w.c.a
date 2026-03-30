package com.labpro.controller.courier;

import com.labpro.controller.Account;
import com.labpro.controller.Courier;
import com.labpro.controller.auth.AccountSwitchController;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.utils.FXMLUtils;

import com.labpro.utils.TextEncryption;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.Parent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class CourierProfileController {
    @FXML private VBox contentArea;

    @FXML private Label nameLabel;
    @FXML private Label usernameLabel;
    @FXML private Label statusLabel;
    @FXML private Label genderLabel;
    @FXML private Label birthLabel;
    @FXML private Label joinLabel;
    @FXML private ImageView profileImageView;
    @FXML private Button backBtn;
    @FXML private Button switchAccountBtn;
    @FXML private Button editProfileBtn;

    @FXML private Label passLabel;
    @FXML private TextField passField;
    @FXML private Button simpan;

    private Repository<String, Courier> courierRepository;
    private Account currentAccount;
    private Courier currentCourier;

    public CourierProfileController(Repository<String, Courier> courierRepository, Account currentAccount){
        this.courierRepository = courierRepository;
        this.currentAccount = currentAccount;
        this.currentCourier = courierRepository.findById(currentAccount.getUsername());
    }

    @FXML
    public void initialize(){
        setCourier(currentCourier);
        loadImageFromFileSystem();
    }

    public void setCourier(Courier courier) {
        this.currentCourier = courier;
        if (nameLabel != null)
            nameLabel.setText(courier.getFullName());
        if (usernameLabel != null)
            usernameLabel.setText("Username: " + courier.getUsername());
        if (statusLabel != null)
            statusLabel.setText("Status: " + (courier.isActive() ? "Aktif" : "Tidak Aktif"));
        if (genderLabel != null)
            genderLabel.setText(courier.getGender() != null ? courier.getGender().toString() : "-");
        if (birthLabel != null)
            birthLabel.setText(courier.getBirthDate() != null ? courier.getBirthDate().toString() : "-");
        if (joinLabel != null)
            joinLabel.setText(courier.getJoinDate() != null ? courier.getJoinDate().toString() : "-");
    }

    @FXML
    private void handleBack() {
        FXMLUtils.loadViewCourier(contentArea, "/fxml/courier/courier-dashboard.fxml");
    }

    @FXML
    private void handleSwitchAccount() {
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
        }
    }

    @FXML
    private void handleEditProfile(){
        String oldImagePath = DataStore.setting.getDataPath() + "/images/" + currentCourier.getPhoto();

        String path = DataStore.setting.getDataPath() + "/images";

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Profil");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if(selectedFile != null){
            try {
                BufferedImage image = ImageIO.read(selectedFile);

                File dir = new File(path);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                // encoding nama gambar
                String encodedName = UUID.randomUUID().toString() + ".png";
                File outputFile = new File(dir, encodedName);

                // simpan sebagai png
                ImageIO.write(image, "png", outputFile);
                System.out.println("Image saved to: " + outputFile.getAbsolutePath());

                // update data di kurir ybs
                currentCourier.setPhoto(encodedName);
                save();
                loadImageFromFileSystem();

                // hapus data gambar yang lama (jika ada)
                deleteImageFromFileSystem(oldImagePath);
            } catch (IOException e) {
                System.err.println("Error processing image: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void handleLogout() {
        Platform.exit();
    }

    @FXML
    private void handleSave(){
        String newPassword = passField.getText();
        if(passField.getLength() == 0){
            Alert alert = new Alert(Alert.AlertType.WARNING, "Password tidak boleh kosong.");
            alert.showAndWait();
            return;
        }

        currentAccount.setPassword(TextEncryption.aesEncrypt(newPassword));
        Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pssword berhasil diubah!");
        alert.showAndWait();

        passField.setText("");
        save();
    }

    public void loadImageFromFileSystem() {
        String imagePath = DataStore.setting.getDataPath() + "/images/" + currentCourier.getPhoto();
        try{
            File file = new File(imagePath);
            if (file.exists()) {
                Image image = new Image(file.toURI().toString());
                profileImageView.setImage(image);
            } else {
                Image image = new Image(getClass().getResource("/images/default.jpeg").toExternalForm());
                profileImageView.setImage(image);
            }
        } catch(Exception e){
            Image image = new Image(getClass().getResource("/images/default.jpeg").toExternalForm());
            profileImageView.setImage(image);
        }
    }

    public void deleteImageFromFileSystem(String path){
        File oldFile = new File(path);
        if (oldFile.exists()) {
            oldFile.delete();
        }
    }

    private void save(){
        DataStore.saveCourierToDatabase(DataStore.setting.getDataPath() + "/couriers." + DataStore.setting.getFileFormat());
        DataStore.saveAccountToDatabase(DataStore.setting.getDataPath() + "/accounts." + DataStore.setting.getFileFormat());
    }
}

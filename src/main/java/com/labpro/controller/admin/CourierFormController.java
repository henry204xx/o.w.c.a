package com.labpro.controller.admin;

import com.labpro.controller.Account;
import com.labpro.controller.Courier;
import com.labpro.controller.components.Date;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.AccountType;
import com.labpro.enumeration.Gender;
import com.labpro.utils.TextEncryption;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;

public class CourierFormController {
    @FXML private Label titleLabel;
    @FXML private TextField usernameField;
    @FXML private TextField fullNameField;
    @FXML private ComboBox<Gender> genderField;
    @FXML private DatePicker birthDateField;
    @FXML private DatePicker joinDateField;
    @FXML private ComboBox<String> statusField;
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;

    @FXML private ImageView profilePicture;

    private final Repository<String, Courier> courierRepository;
    private Repository<String, Account> accountRepository;
    private Courier currentCourier = null;
    private Account currentAccount = null;

    public CourierFormController(Courier currentCourier){
        this.courierRepository = null;
        this.currentCourier = currentCourier;
        this.accountRepository = DataStore.accountRepository;
        this.currentAccount = accountRepository.findById(currentCourier.getPrimaryKey());
    }

    public CourierFormController(Repository<String, Courier> courierRepository) {
        this.courierRepository = courierRepository;
        this.currentCourier = null;
    }

    public CourierFormController(Repository<String, Courier> courierRepository, Courier currentCourier) {
        this.courierRepository = courierRepository;
        this.currentCourier = currentCourier;
    }

    private void fillFields(){
        usernameField.setText(currentCourier.getUsername());
        fullNameField.setText(currentCourier.getFullName());
        genderField.setValue(currentCourier.getGender());
        Date birthDate = currentCourier.getBirthDate();
        birthDateField.setValue(LocalDate.of(birthDate.getYear(), birthDate.getMonth(), birthDate.getDay()));
        Date joinDate = currentCourier.getJoinDate();
        joinDateField.setValue(LocalDate.of(joinDate.getYear(), joinDate.getMonth(), joinDate.getDay()));
        statusField.setValue(currentCourier.getStatus());
    }

    private void setupComboboxes(){
        genderField.setItems(FXCollections.observableArrayList(Gender.values()));
        statusField.setValue(null);

        statusField.setItems(FXCollections.observableArrayList("Aktif", "Tidak Aktif"));
        statusField.setValue("Tidak Aktif");
    }

    private void setupView(){
        usernameField.setEditable(false);
        fullNameField.setEditable(false);
        genderField.setDisable(true);
        birthDateField.setDisable(true);
        joinDateField.setDisable(true);
        statusField.setDisable(true);

        cancelBtn.setVisible(false);
        saveBtn.setVisible(false);
    }

    public void loadImageFromFileSystem(String imagePath) {
        imagePath = DataStore.setting.getDataPath() + "/images/" + imagePath;
        try{
            File file = new File(imagePath);
            if (file.exists()) {
                Image image = new Image(file.toURI().toString());
                profilePicture.setImage(image);
            } else {
                Image image = new Image(getClass().getResource("/images/default.jpeg").toExternalForm());
                profilePicture.setImage(image);
            }
        } catch(Exception e){
            Image image = new Image(getClass().getResource("/images/default.jpeg").toExternalForm());
            profilePicture.setImage(image);
        }
    }

    @FXML
    public void initialize() {
        this.accountRepository = DataStore.accountRepository;

        if(currentCourier!=null){
            this.currentAccount = accountRepository.findById(currentCourier.getPrimaryKey());
        }

        setupComboboxes();
        if(currentCourier!=null && courierRepository!=null){
            titleLabel.setText("Form Edit Kurir");
            fillFields();
            loadImageFromFileSystem(currentCourier.getPhoto());
        } else if(currentCourier!=null && courierRepository==null){
            titleLabel.setText("Detail kurir");
            fillFields();
            setupView();
            loadImageFromFileSystem(currentCourier.getPhoto());
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSave() {
        try {
            // Example: collect form data and print to console
            String username = usernameField.getText();
            String fullName = fullNameField.getText();
            Gender gender = genderField.getValue();
            LocalDate localBirthDate = birthDateField.getValue();
            LocalDate localJoinDate = joinDateField.getValue();
            String status = statusField.getValue();

            System.out.println("----- Courier Info -----");
            System.out.println("Username    : " + usernameField.getText());
            System.out.println("Full Name   : " + fullNameField.getText());
            System.out.println("Gender      : " + genderField.getValue());
            System.out.println("Birth Date  : " + birthDateField.getValue());
            System.out.println("Join Date   : " + joinDateField.getValue());
            System.out.println("Status      : " + statusField.getValue());
            System.out.println("-------------------------");

            boolean isActive = (status=="Aktif");
            Date birthDate = new Date(
                    localBirthDate.getDayOfMonth(),
                    localBirthDate.getMonthValue(),
                    localJoinDate.getYear());
            Date joinDate = new Date(
                    localBirthDate.getDayOfMonth(),
                    localBirthDate.getMonthValue(),
                    localJoinDate.getYear());

            // Tidak boleh ada yang kosong
            if (username == null || username.isBlank() ||
                    fullName == null || fullName.isBlank() ||
                    gender == null ||
                    localBirthDate == null ||
                    localJoinDate == null ||
                    status == null || status.isBlank()) {

                throw new IllegalArgumentException("Semua field harus diisi!");
            }

            // nama minimal 3 karakter
            if(fullName.length()<3){
                throw new IllegalArgumentException("Nama minimal 3 karakter!");
            }

            if(currentCourier==null){
                // cek add
                if(courierRepository.findById(username)!=null) {
                    throw new IllegalArgumentException("Username sudah digunakan!");
                }
            }

            if(currentCourier==null){
                // add
                currentCourier = new Courier(username, fullName, birthDate, gender, "", isActive, joinDate);
                courierRepository.upsert(currentCourier);
                accountRepository.upsert(new Account(currentCourier.getUsername(), TextEncryption.aesEncrypt(currentCourier.getUsername()), "", AccountType.Courier));
            } else{
                // edit
                if(courierRepository.findById(username)!=null && !username.equals(currentCourier.getUsername())){
                    throw new IllegalArgumentException("Username sudah digunakan!");
                }

                accountRepository.deleteById(username);

                currentCourier.setUsername(username);
                currentCourier.setFullName(fullName);
                currentCourier.setBirthDate(birthDate);
                currentCourier.setJoinDate(joinDate);
                currentCourier.setGender(gender);
                currentCourier.setPhoto(""); // TODO
                currentCourier.setActive(isActive);

                accountRepository.upsert(new Account(currentCourier.getUsername(), TextEncryption.aesEncrypt(currentCourier.getUsername()), "", AccountType.Courier));
            }

            Stage stage = (Stage) saveBtn.getScene().getWindow();
            stage.close();
        } catch(IllegalArgumentException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION, e.getMessage());
            alert.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Invalid Data.");
            alert.showAndWait();
        }

    }
}

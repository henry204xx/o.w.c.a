package com.labpro.controller.admin;

import com.labpro.controller.Courier;
import com.labpro.controller.Parcel;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.Address;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.controller.factory.ShipmentFactory;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ShipmentStatus;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ShipmentFormController {

    @FXML private TextField idField;
    @FXML private ComboBox<String> typeField;

    @FXML private TextField originCountryField;
    @FXML private TextField originCityField;
    @FXML private TextField originStreetField;
    @FXML private TextField originPostalField;

    @FXML private TextField destinationCountryField;
    @FXML private TextField destinationCityField;
    @FXML private TextField destinationStreetField;
    @FXML private TextField destinationPostalField;

    @FXML private TextField senderField;
    @FXML private TextField senderPhoneField;
    @FXML private TextField receiverField;
    @FXML private TextField receiverPhoneField;
    @FXML private ComboBox<String> courierField;

    @FXML private TextField taxCodeField;
    @FXML private Button uploadTaxDocumentBtn;
    @FXML private Label taxDocumentLabel;
    @FXML private VBox taxInfoBox;

    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;

    private Repository<Integer, Shipment> shipmentRepo;
    private Repository<String, Courier> courierRepo;
    private Repository<Integer, Parcel> parcelRepo;
    private Shipment newShipment;

    // List to store selected parcels from ParcelShipmentController
    private List<Parcel> selectedParcels = new ArrayList<>();

    // Store the path of uploaded tax document
    private String taxDocumentPath;

    // Directory to store uploaded documents
    private static final String DOCUMENTS_DIR = "documents/tax/";

    public ShipmentFormController(Repository<Integer, Shipment> shipmentRepo,
                                  Repository<String, Courier> courierRepo, Repository<Integer, Parcel> parcelRepository) {
        this.shipmentRepo = shipmentRepo;
        this.courierRepo = courierRepo;
        this.parcelRepo = parcelRepository;

        // Create documents directory if it doesn't exist
        createDocumentsDirectory();
    }

    public Shipment getNewShipment() {
        return newShipment;
    }

    @FXML
    private void initialize() {
        typeField.setItems(FXCollections.observableArrayList("Domestik", "Internasional"));
        List<String> courierNames = courierRepo.getAllAsList().stream()
                .map(Courier::getFullName)
                .collect(Collectors.toList());
        courierNames.add(0, "-");
        courierField.setItems(FXCollections.observableArrayList(courierNames));

        taxInfoBox.setVisible(false);
        taxInfoBox.setManaged(false);

        typeField.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isInternational = "Internasional".equalsIgnoreCase(newVal);
            taxInfoBox.setVisible(isInternational);
            taxInfoBox.setManaged(isInternational);
        });

        // Initialize tax document components
        taxDocumentLabel.setText("Belum ada dokumen dipilih");
        uploadTaxDocumentBtn.setOnAction(e -> uploadTaxDocument());

        cancelBtn.setOnAction(e -> closeWindow());
        saveBtn.setOnAction(e -> saveShipment());
    }

    @FXML
    private void uploadTaxDocument() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Dokumen Pajak");

        // Set extension filter for PDF files
        FileChooser.ExtensionFilter pdfFilter = new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(pdfFilter);

        // Set initial directory
        File initialDir = new File(System.getProperty("user.home"));
        if (initialDir.exists()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        // Show open dialog
        Stage stage = (Stage) uploadTaxDocumentBtn.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                // Save the file to the documents directory
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = Paths.get(DOCUMENTS_DIR + fileName);

                // Copy file to target location
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                // Store the relative path
                taxDocumentPath = targetPath.toString();

                // Update UI
                taxDocumentLabel.setText(selectedFile.getName());
                showAlert("Dokumen pajak berhasil diunggah: " + selectedFile.getName());

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Gagal mengunggah dokumen pajak. Silakan coba lagi.");
            }
        }
    }

    private void createDocumentsDirectory() {
        try {
            Path documentsPath = Paths.get(DOCUMENTS_DIR);
            if (!Files.exists(documentsPath)) {
                Files.createDirectories(documentsPath);
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to create documents directory: " + e.getMessage());
        }
    }

    private boolean validateFields() {
        TextField[] requiredTextFields = {
                originCountryField, originCityField, originStreetField, originPostalField,
                destinationCountryField, destinationCityField, destinationStreetField, destinationPostalField,
                senderField, senderPhoneField, receiverField, receiverPhoneField
        };

        for (TextField tf : requiredTextFields) {
            if (tf.getText() == null || tf.getText().trim().isEmpty()) {
                showAlert("Field tidak boleh kosong: " + tf.getPromptText());
                return false;
            }
        }

        // Check ComboBoxes
        if (typeField.getValue() == null || typeField.getValue().trim().isEmpty()) {
            showAlert("Tipe pengiriman harus dipilih.");
            return false;
        }

        String originCountry = originCountryField.getText().trim();
        String destinationCountry = destinationCountryField.getText().trim();
        String shipmentType = typeField.getValue().trim();

        //check if country same or not for domestic/international
        if (shipmentType.equalsIgnoreCase("Domestik") && !originCountry.equalsIgnoreCase(destinationCountry)) {
            showAlert("Untuk pengiriman Domestik, negara asal dan tujuan harus sama.");
            return false;
        }

        if (shipmentType.equalsIgnoreCase("Internasional") && originCountry.equalsIgnoreCase(destinationCountry)) {
            showAlert("Untuk pengiriman Internasional, negara asal dan tujuan harus berbeda.");
            return false;
        }

        if (!senderPhoneField.getText().matches("\\d+")) {
            showAlert("Nomor telepon pengirim hanya boleh terdiri dari angka (0-9).");
            return false;
        }

        if (!receiverPhoneField.getText().matches("\\d+")) {
            showAlert("Nomor telepon penerima hanya boleh terdiri dari angka (0-9).");
            return false;
        }

        if (!originPostalField.getText().matches("\\d+")) {
            showAlert("Kode pos asal hanya boleh berisi angka.");
            return false;
        }

        if (!destinationPostalField.getText().matches("\\d+")) {
            showAlert("Kode pos tujuan hanya boleh berisi angka.");
            return false;
        }

        if (selectedParcels == null || selectedParcels.isEmpty()) {
            showAlert("Daftar parsel tidak boleh kosong. Silakan pilih minimal satu parsel.");
            return false;
        }

        // If international, validate tax fields
        if ("Internasional".equalsIgnoreCase(typeField.getValue())) {
            if ((taxCodeField.getText() == null || taxCodeField.getText().trim().isEmpty()) &&
                    (taxDocumentPath == null || taxDocumentPath.trim().isEmpty())) {
                showAlert("Kode pajak atau dokumen pajak wajib diisi.");
                return false;
            }
        }

        String taxCode = taxCodeField.getText().trim();
        if (!taxCode.isEmpty() && !taxCode.matches("\\d+")) {
            showAlert("Kode pajak hanya boleh terdiri dari angka (0-9).");
            return false;
        }

        return true;
    }

    private void saveShipment() {
        try {
            if (!validateFields()) return;

            String type = typeField.getValue();
            if (type == null) {
                showAlert("Tipe pengiriman belum dipilih.");
                return;
            }

            Address origin = new Address(
                    originCountryField.getText(),
                    originPostalField.getText(),
                    originCityField.getText(),
                    originStreetField.getText()

            );

            Address destination = new Address(
                    destinationCountryField.getText(),
                    destinationPostalField.getText(),
                    destinationCityField.getText(),
                    destinationStreetField.getText()
            );

            String sender = senderField.getText();
            String senderPhone = senderPhoneField.getText();
            String receiver = receiverField.getText();
            String receiverPhone = receiverPhoneField.getText();

            if (type.equalsIgnoreCase("Domestik")) {
                newShipment = ShipmentFactory.createDomesticShipmentFromRepo(
                        shipmentRepo,
                        origin, destination,
                        sender, senderPhone,
                        receiver, receiverPhone
                );
            } else if (type.equalsIgnoreCase("Internasional")) {
                CustomsInformation customsInfo = new CustomsInformation();


                String taxCode = taxCodeField.getText();
                if (taxCode != null && !taxCode.trim().isEmpty()) {
                     customsInfo.setTaxCode(taxCode);
                }

                if (taxDocumentPath != null && !taxDocumentPath.trim().isEmpty()) {

                     customsInfo.setTaxDocument(taxDocumentPath);
                }

                newShipment = ShipmentFactory.createInternationalShipmentFromRepo(
                        shipmentRepo,
                        origin, destination,
                        sender, senderPhone,
                        receiver, receiverPhone,
                        customsInfo
                );
            } else {
                showAlert("Tipe pengiriman tidak valid.");
                return;
            }

            // Set courier
            String courierName = courierField.getValue();
            if (courierName != null && !courierName.equals("-")) {
                Courier courier = courierRepo.getAllAsList().stream()
                        .filter(c -> c.getFullName().equalsIgnoreCase(courierName))
                        .findFirst()
                        .orElse(null);
                newShipment.setCourier(courier);
            }

            // Add selected parcels to the shipment
            if (!selectedParcels.isEmpty()) {
                newShipment.setParcels(selectedParcels);
                for (Parcel parcel : selectedParcels) {
                    parcel.setParcelStatus(com.labpro.enumeration.ParcelStatus.Registered);
                    parcelRepo.upsert(parcel);
                }
            }

            shipmentRepo.upsert(newShipment);
            closeWindow();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Gagal menyimpan pengiriman. Mohon periksa semua isian.");
        }
    }

    @FXML
    private void goToTambahParsel() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/parcel-shipment.fxml"));

            // Create callback to receive selected parcels
            ParcelShipmentController.ParcelSelectionCallback callback = (parcels) -> {
                this.selectedParcels.clear();
                this.selectedParcels.addAll(parcels);
                showAlert("Berhasil memilih " + parcels.size() + " parsel untuk pengiriman ini.");
            };

            ParcelShipmentController controller = new ParcelShipmentController(this.parcelRepo, callback);
            loader.setController(controller);

            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Tambah Parsel");

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            // stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Gagal membuka halaman Tambah Parsel.");
        }
    }

    private double parseDouble(String value, String fieldName) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            showAlert(fieldName + " harus berupa angka.");
            return Double.NaN;
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) saveBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setGraphic(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
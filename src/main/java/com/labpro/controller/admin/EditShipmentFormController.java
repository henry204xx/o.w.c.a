package com.labpro.controller.admin;

import com.labpro.controller.Courier;
import com.labpro.controller.DomesticShipment;
import com.labpro.controller.InternationalShipment;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.Address;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ShipmentStatus;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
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
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;

public class EditShipmentFormController {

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

    @FXML private ComboBox<ShipmentStatus> statusField;
    @FXML private TextField senderField;
    @FXML private TextField senderPhoneField;
    @FXML private TextField receiverField;
    @FXML private TextField receiverPhoneField;
    @FXML private ComboBox<String> courierField;

    @FXML private VBox taxInfoBox;
    @FXML private TextField taxCodeField;
    @FXML private Button uploadTaxDocumentBtn;
    @FXML private Label taxDocumentLabel;

    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;

    private Repository<Integer, Shipment> shipmentRepo;
    private Repository<String, Courier> courierRepo;
    private Shipment shipmentToEdit;

    // Store the path of uploaded tax document
    private String taxDocumentPath;

    // Directory to store uploaded documents
    private static final String DOCUMENTS_DIR = "documents/tax/";

    public EditShipmentFormController(Repository<Integer, Shipment> shipmentRepo,
                                      Repository<String, Courier> courierRepo,
                                      Shipment shipment) {
        this.shipmentRepo = shipmentRepo;
        this.courierRepo = courierRepo;
        this.shipmentToEdit = shipment;

        createDocumentsDirectory();
    }

    @FXML
    private void initialize() {
        typeField.setItems(FXCollections.observableArrayList("Domestik", "Internasional"));
        List<ShipmentStatus> selectedStatuses = Arrays.stream(ShipmentStatus.values())
                .filter(status -> EnumSet.of(
                        ShipmentStatus.WaitingConfirmation,
                        ShipmentStatus.Processing,
                        ShipmentStatus.AwaitingCourier
                ).contains(status))
                .collect(Collectors.toList());

        statusField.setItems(FXCollections.observableArrayList(selectedStatuses));
        List<String> courierNames = courierRepo.getAllAsList().stream()
                .map(Courier::getFullName)
                .collect(Collectors.toList());
        courierNames.add(0, "-");
        courierField.setItems(FXCollections.observableArrayList(courierNames));

        cancelBtn.setOnAction(e -> closeWindow());
        saveBtn.setOnAction(e -> updateShipment());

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

        populateFields();
    }

    @FXML
    private void uploadTaxDocument() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Dokumen Pajak");

        // extension filter for PDF files
        FileChooser.ExtensionFilter pdfFilter = new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf");
        fileChooser.getExtensionFilters().add(pdfFilter);

        // Set initial directory
        File initialDir = new File(System.getProperty("user.home"));
        if (initialDir.exists()) {
            fileChooser.setInitialDirectory(initialDir);
        }


        Stage stage = (Stage) uploadTaxDocumentBtn.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);

        if (selectedFile != null) {
            try {
                // Save the file to the documents directory
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = Paths.get(DOCUMENTS_DIR + fileName);

                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

                taxDocumentPath = targetPath.toString();

                taxDocumentLabel.setText(selectedFile.getName());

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

    private void populateFields() {
        if (shipmentToEdit == null) return;

        if (shipmentToEdit instanceof InternationalShipment) {
            typeField.setValue("Internasional");
        } else if (shipmentToEdit instanceof DomesticShipment) {
            typeField.setValue("Domestik");
        }

        Address origin = shipmentToEdit.getOrigin();
        originCountryField.setText(origin.getCountry());
        originCityField.setText(origin.getCity());
        originStreetField.setText(origin.getStreet());
        originPostalField.setText(origin.getPostalCode());

        Address destination = shipmentToEdit.getDestination();
        destinationCountryField.setText(destination.getCountry());
        destinationCityField.setText(destination.getCity());
        destinationStreetField.setText(destination.getStreet());
        destinationPostalField.setText(destination.getPostalCode());

        senderField.setText(shipmentToEdit.getSenderName());
        senderPhoneField.setText(shipmentToEdit.getSenderPhoneNumber());
        receiverField.setText(shipmentToEdit.getReceiverName());
        receiverPhoneField.setText(shipmentToEdit.getReceiverPhoneNumber());

        statusField.setValue(shipmentToEdit.getStatus());

        if (shipmentToEdit.getCourier() != null) {
            courierField.setValue(shipmentToEdit.getCourier().getFullName());
        } else {
            courierField.setValue("-");
        }

        if (shipmentToEdit instanceof InternationalShipment intlShipment) {
            CustomsInformation customsInfo = intlShipment.getCustomsInformation();
            if (customsInfo != null) {
                taxCodeField.setText(customsInfo.getTaxCode());

                String existingTaxDocument = customsInfo.getTaxDocument();
                if (existingTaxDocument != null && !existingTaxDocument.trim().isEmpty()) {
                    taxDocumentPath = existingTaxDocument;

                    Path path = Paths.get(existingTaxDocument);
                    String fileName = path.getFileName().toString();
                    taxDocumentLabel.setText(fileName);
                } else {
                    taxDocumentLabel.setText("Belum ada dokumen dipilih");
                }
            }
        }
    }

    private String generateLogMessageForStatus(ShipmentStatus status) {
        return switch (status) {
            case WaitingConfirmation -> "Pengiriman menunggu konfirmasi.";
            case Processing -> "Pengiriman sedang diproses oleh sistem.";
            case AwaitingCourier -> "Menunggu kurir untuk mengambil paket.";
            case BeingSent -> "Paket sedang dalam perjalanan ke tujuan.";
            case ArrivedToDestination -> "Paket telah sampai di tujuan.";
            case Failed -> "Pengiriman gagal.";
        };
    }

    private boolean isValidStatusTransition(ShipmentStatus current, ShipmentStatus next) {
        return next.ordinal() == current.ordinal() + 1;
    }

    private boolean validateFields() {
        // Validate required TextFields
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

        // Validate ComboBoxes
        if (typeField.getValue() == null || typeField.getValue().trim().isEmpty()) {
            showAlert("Tipe pengiriman harus dipilih.");
            return false;
        }

        if (statusField.getValue() == null) {
            showAlert("Status pengiriman harus dipilih.");
            return false;
        }

        ShipmentStatus selectedStatus = ShipmentStatus.valueOf(String.valueOf(statusField.getValue()));

        if ((selectedStatus == ShipmentStatus.BeingSent || selectedStatus == ShipmentStatus.ArrivedToDestination)
                && (courierField.getValue() == null || courierField.getValue().trim().isEmpty() || courierField.getValue().equals("-"))) {
            showAlert("Kurir harus dipilih ketika status sudah dikirim.");
            return false;
        }

        String originCountry = originCountryField.getText().trim();
        String destinationCountry = destinationCountryField.getText().trim();
        String shipmentType = typeField.getValue().trim();

        // Domestic/International country logic validation
        if (shipmentType.equalsIgnoreCase("Domestik") && !originCountry.equalsIgnoreCase(destinationCountry)) {
            showAlert("Untuk pengiriman Domestik, negara asal dan tujuan harus sama.");
            return false;
        }

        if (shipmentType.equalsIgnoreCase("Internasional") && originCountry.equalsIgnoreCase(destinationCountry)) {
            showAlert("Untuk pengiriman Internasional, negara asal dan tujuan harus berbeda.");
            return false;
        }

        // Validate phone numbers (digits only)
        if (!senderPhoneField.getText().matches("\\d+")) {
            showAlert("Nomor telepon pengirim hanya boleh terdiri dari angka (0-9).");
            return false;
        }

        if (!receiverPhoneField.getText().matches("\\d+")) {
            showAlert("Nomor telepon penerima hanya boleh terdiri dari angka (0-9).");
            return false;
        }

        // Validate postal codes (digits only)
        if (!originPostalField.getText().matches("\\d+")) {
            showAlert("Kode pos asal hanya boleh berisi angka.");
            return false;
        }

        if (!destinationPostalField.getText().matches("\\d+")) {
            showAlert("Kode pos tujuan hanya boleh berisi angka.");
            return false;
        }

        // If international shipment, validate tax code and document
        if (shipmentType.equalsIgnoreCase("Internasional")) {
            if ((taxCodeField.getText() == null || taxCodeField.getText().trim().isEmpty()) &&
                    (taxDocumentPath == null || taxDocumentPath.trim().isEmpty())) {
                showAlert("Kode pajak atau dokumen pajak wajib diisi untuk pengiriman internasional.");
                return false;
            }

            String taxCode = taxCodeField.getText().trim();
            if (!taxCode.isEmpty() && !taxCode.matches("\\d+")) {
                showAlert("Kode pajak hanya boleh terdiri dari angka (0-9).");
                return false;
            }
        }

        return true;
    }

    private void updateShipment() {
        try {
            if (!validateFields()) {
                return;
            }

//            if (shipmentToEdit.getStatus().ordinal() >= ShipmentStatus.BeingSent.ordinal()) {
//                String selectedCourier = courierField.getValue();
//                String currentCourier = null;
//                if (shipmentToEdit.getCourier() != null) {
//                    currentCourier = shipmentToEdit.getCourier().getFullName();
//                }
//
//                // error if courier changed
//                if (selectedCourier != null && !selectedCourier.equals(currentCourier)) {
//                    throw new IllegalStateException("Tidak bisa mengubah kurir saat parcel sedang dikirim.");
//                }
//            }

            if ("Internasional".equalsIgnoreCase(typeField.getValue())) {
                if (taxCodeField.getText().isEmpty()) {
                    showAlert("Kode pajak wajib diisi untuk pengiriman internasional.");
                    return;
                }
                if (taxDocumentPath == null || taxDocumentPath.isEmpty()) {
                    showAlert("Dokumen pajak wajib diunggah untuk pengiriman internasional.");
                    return;
                }
            }

            String originCountry = originCountryField.getText().trim();
            String destinationCountry = destinationCountryField.getText().trim();
            String type = typeField.getValue();

            if ("Domestik".equalsIgnoreCase(type)) {
                if (!originCountry.equalsIgnoreCase(destinationCountry)) {
                    showAlert("Untuk pengiriman domestik, negara asal dan tujuan harus sama.");
                    return;
                }
            } else if ("Internasional".equalsIgnoreCase(type)) {
                if (originCountry.equalsIgnoreCase(destinationCountry)) {
                    showAlert("Untuk pengiriman internasional, negara asal dan tujuan harus berbeda.");
                    return;
                }
            }

            Address updatedOrigin = new Address(
                    originCountryField.getText(),
                    originPostalField.getText(),
                    originCityField.getText(),
                    originStreetField.getText()
            );

            Address updatedDestination = new Address(
                    destinationCountryField.getText(),
                    destinationPostalField.getText(),
                    destinationCityField.getText(),
                    destinationStreetField.getText()
            );

            String selectedType = typeField.getValue();
            Shipment updatedShipment;

            if (selectedType.equals("Internasional")) {
                if (shipmentToEdit instanceof InternationalShipment intlShipment) {
                    updatedShipment = intlShipment;
                } else {
                    updatedShipment = new InternationalShipment();
                    updatedShipment.setShipmentID(shipmentToEdit.getShipmentID());
                }

                CustomsInformation customs = new CustomsInformation(
                        taxCodeField.getText(),
                        taxDocumentPath != null ? taxDocumentPath : ""
                );
                ((InternationalShipment) updatedShipment).setCustomsInformation(customs);

            } else {
                if (shipmentToEdit instanceof DomesticShipment domesticShipment) {
                    updatedShipment = domesticShipment;
                } else {
                    updatedShipment = new DomesticShipment();
                    updatedShipment.setShipmentID(shipmentToEdit.getShipmentID());
                }
            }

            updatedShipment.setOrigin(updatedOrigin);
            updatedShipment.setDestination(updatedDestination);
            updatedShipment.setSenderName(senderField.getText());
            updatedShipment.setSenderPhoneNumber(senderPhoneField.getText());
            updatedShipment.setReceiverName(receiverField.getText());
            updatedShipment.setReceiverPhoneNumber(receiverPhoneField.getText());

            ShipmentStatus newStatus = statusField.getValue();
            ShipmentStatus currentStatus = shipmentToEdit.getStatus();

            if (newStatus != currentStatus) {
                if (!isValidStatusTransition(currentStatus, newStatus)) {
                    throw new IllegalStateException("Status tidak bisa mundur dari " + currentStatus + " ke " + newStatus);
                }
                String logMessage = generateLogMessageForStatus(newStatus);
                updatedShipment.addLogEntryToList(new ShipmentLogEntry(LocalDateTime.now(), newStatus, logMessage));
            }

            updatedShipment.setStatus(newStatus);

            String courierName = courierField.getValue();
            Courier courier = null;
            if (courierName != null && !courierName.equals("-")) {
                courier = courierRepo.getAllAsList().stream()
                        .filter(c -> c.getFullName().equalsIgnoreCase(courierName))
                        .findFirst()
                        .orElse(null);
            }
            updatedShipment.setCourier(courier);

            shipmentRepo.upsert(updatedShipment);
            closeWindow();
        } catch (IllegalStateException e) {
            showAlert("Status tidak valid: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Gagal mengupdate pengiriman. Periksa kembali input.");
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) saveBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setGraphic(null);
        alert.setTitle("Error");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
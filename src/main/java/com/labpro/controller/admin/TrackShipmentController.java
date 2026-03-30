package com.labpro.controller.admin;

import com.labpro.controller.Parcel;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ParcelStatus;
import com.labpro.enumeration.ShipmentStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TrackShipmentController {

    // Labels for shipment information
    @FXML private Label trackingIdLabel;
    @FXML private Label senderLabel;
    @FXML private Label receiverLabel;
    @FXML private Label courierLabel;
    @FXML private Label statusLabel;

    // Table for parcels
    @FXML private TableView<Parcel> parselTable;
    @FXML private TableColumn<Parcel, Integer> parselIdColumn;
    @FXML private TableColumn<Parcel, String> parselDimensionColumn;
    @FXML private TableColumn<Parcel, Double> parselWeightColumn;
    @FXML private TableColumn<Parcel, Double> parselVolumeColumn;
    @FXML private TableColumn<Parcel, String> parselItemTypeColumn;

    // Table for status logs
    @FXML private TableView<ShipmentLogEntry> logStatusTable;
    @FXML private TableColumn<ShipmentLogEntry, String> datetimeColumn;
    @FXML private TableColumn<ShipmentLogEntry, ShipmentStatus> statusColumn;
    @FXML private TableColumn<ShipmentLogEntry, String> messageColumn;

    @FXML private Button closeBtn;
    @FXML private Button editParcelsBtn;

    private Repository<Integer, Parcel> parcelRepository;
    private Repository<Integer, Shipment> shipmentRepository;
    private Shipment shipment;
    private ObservableList<Parcel> parcels = FXCollections.observableArrayList();
    private ObservableList<ShipmentLogEntry> statusLogs = FXCollections.observableArrayList();

    // Original constructor - keep for backward compatibility
    public TrackShipmentController(Repository<Integer, Parcel> parcelRepository, Shipment shipment) {
        this.parcelRepository = parcelRepository;
        this.shipment = shipment;
    }

    public TrackShipmentController(Repository<Integer, Parcel> parcelRepository,
                                   Repository<Integer, Shipment> shipmentRepository,
                                   Shipment shipment) {
        this.parcelRepository = parcelRepository;
        this.shipmentRepository = shipmentRepository;
        this.shipment = shipment;
    }

    @FXML
    public void initialize() {
        parselTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        logStatusTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setupParcelTableColumns();
        setupStatusLogTableColumns();

        parselTable.setItems(parcels);
        logStatusTable.setItems(statusLogs);

        closeBtn.setOnAction(e -> closeWindow());

        if (editParcelsBtn != null) {
            editParcelsBtn.setOnAction(e -> editShipmentParcels());
            // Only enable if we have shipment repository and shipment is editable
            editParcelsBtn.setDisable(shipmentRepository == null || !isShipmentEditable());
        }

        if (shipment != null) {
            populateData();
        }
    }

    private boolean isShipmentEditable() {
        if (shipment == null) return false;

        ShipmentStatus status = shipment.getStatus();
        return status == ShipmentStatus.Processing || status == ShipmentStatus.WaitingConfirmation;
    }

    @FXML
    private void editShipmentParcels() {
        if (shipment == null || parcelRepository == null) {
            showAlert("Error", "Cannot edit parcels: Missing data.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/parcel-shipment.fxml"));

            // Create callback to handle updated parcel selection
            ParcelShipmentController.ParcelSelectionCallback callback = (updatedParcels) -> {
                updateShipmentParcels(updatedParcels);
            };

            // Get current parcels from shipment
            List<Parcel> currentParcels = shipment.getParcels() != null ?
                    new ArrayList<>(shipment.getParcels()) : new ArrayList<>();

            // Create controller with current parcels pre-selected
            ParcelShipmentController controller = new ParcelShipmentController(
                    parcelRepository,
                    callback,
                    currentParcels  // Pre-populate with current shipment parcels
            );

            loader.setController(controller);
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Edit Parcels - Shipment ID: " + shipment.getShipmentID());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            // stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Gagal membuka window.");
        }
    }

    private void updateShipmentParcels(List<Parcel> updatedParcels) {
        try {
            // Get old parcels to reset their status
            List<Parcel> oldParcels = shipment.getParcels();
            if (oldParcels != null) {
                for (Parcel oldParcel : oldParcels) {
                    // Reset status of parcels that are no longer in the shipment
                    if (!updatedParcels.contains(oldParcel)) {
                        oldParcel.setParcelStatus(ParcelStatus.Unregistered);
                        parcelRepository.upsert(oldParcel);
                    }
                }
            }

            // Update shipment with new parcels
            shipment.setParcels(new ArrayList<>(updatedParcels));

            // Update status of new parcels
            for (Parcel parcel : updatedParcels) {
                parcel.setParcelStatus(ParcelStatus.Registered);
                parcelRepository.upsert(parcel);
            }

            // Save updated shipment
            if (shipmentRepository != null) {
                shipmentRepository.upsert(shipment);
            }

            // Refresh the display
            setParcels(updatedParcels);

            showAlert("Success", "Parcel berhasil terupadate! Terdapat " + updatedParcels.size() + " parcel di pengiriman.");

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Update gagal.");
        }
    }

    private void populateData() {
        // Set shipment information
        setShipmentInfo(
                String.valueOf(shipment.getShipmentID()),
                shipment.getSenderName(),
                shipment.getReceiverName(),
                shipment.getCourier() != null ? shipment.getCourier().getFullName() : "Not assigned",
                shipment.getStatus()
        );

        List<Parcel> parcelList = shipment.getParcels();
        setParcels(parcelList);

        List<ShipmentLogEntry> logEntries = shipment.getLogEntries();
        setStatusLogs(logEntries);
    }

    private void setupParcelTableColumns() {
        parselIdColumn.setCellValueFactory(new PropertyValueFactory<>("parcelID"));
        parselDimensionColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() ->
                    String.format("%d x %d x %d",
                            parcel.getDimension().getLength(),
                            parcel.getDimension().getWidth(),
                            parcel.getDimension().getHeight()
                    )
            );
        });
        parselWeightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        parselVolumeColumn.setCellValueFactory(new PropertyValueFactory<>("volume"));
        parselItemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
    }

    private void setupStatusLogTableColumns() {
        datetimeColumn.setCellValueFactory(cellData -> {
            ShipmentLogEntry entry = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() ->
                    entry.getTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            );
        });
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("entryStatus"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
    }

    public void setShipmentInfo(String trackingId, String sender, String receiver,
                                String courier, ShipmentStatus status) {
        trackingIdLabel.setText(trackingId);
        senderLabel.setText(sender);
        receiverLabel.setText(receiver);
        courierLabel.setText(courier);
        statusLabel.setText(status.toString());
    }

    public void setParcels(List<Parcel> parcelList) {
        parcels.clear();
        if (parcelList != null) {
            parcels.addAll(parcelList);
        }
    }

    public void setStatusLogs(List<ShipmentLogEntry> logEntries) {
        statusLogs.clear();
        if (logEntries != null) {
            statusLogs.addAll(logEntries);
        }
    }

    private void closeWindow() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
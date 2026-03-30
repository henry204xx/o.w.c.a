package com.labpro.controller.courier;

import com.labpro.controller.Account;
import com.labpro.controller.Courier;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ShipmentStatus;
import com.labpro.utils.FXMLUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.security.spec.ECField;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class StatusUpdateController {
    @FXML private VBox contentArea;

    @FXML private ComboBox<Shipment> shipmentComboBox;
    @FXML private Label shipmentInfoLabel;
    @FXML private Label currentStatusLabel;
    @FXML private Label senderInfoLabel;
    @FXML private Label receiverInfoLabel;
    @FXML private Label routeInfoLabel;
    @FXML private Label parcelCountLabel;
    @FXML private ComboBox<ShipmentStatus> newStatusComboBox;
    @FXML private TextArea messageTextArea;
    @FXML private Button updateStatusBtn;
    @FXML private Button refreshBtn;
    @FXML private ListView<String> statusHistoryList;

    private Repository<Integer, Shipment> shipmentRepository;
    private Repository<String, Courier> courierRepository;
    private ArrayList<Shipment> assignedShipments;
    private Account currentAccount;
    private Courier currentCourier;

    public StatusUpdateController(Repository<Integer, Shipment> shipmentRepository, Repository<String, Courier> courierRepository, Account currentAccount){
        this.shipmentRepository = shipmentRepository;
        this.courierRepository = courierRepository;

        this.currentAccount = currentAccount;
        this.assignedShipments = shipmentRepository.getAllAsList().stream()
                .filter(s -> s.getCourier().getPrimaryKey().equals(currentAccount.getUsername()))
                .collect(Collectors.toCollection(ArrayList::new));

        this.currentCourier = courierRepository.findById(this.currentAccount.getPrimaryKey());
    }

    public void initialize() {
        loadShipmentCombobox();

        shipmentComboBox.getSelectionModel().selectedItemProperty().addListener((obs, oldShipment, newShipment) -> {
            if (newShipment != null) {
                loadShipmentDetails(newShipment);
                loadStatusCombobox(newShipment);
                loadStatusHistoryList(newShipment);
            }
        });
    }

//    ---------------------------------------------------------------------------------------------------------------------

    private void loadShipmentCombobox(){
        ObservableList<Shipment> observableShipments = FXCollections.observableArrayList(assignedShipments);
        shipmentComboBox.setItems(observableShipments);

        shipmentComboBox.setConverter(new StringConverter<Shipment>() {
            @Override
            public String toString(Shipment shipment) {
                return (shipment != null) ? shipment.getReceiptNumber() : "";
            }

            @Override
            public Shipment fromString(String string) {
                // This method is not typically used unless you're allowing text input
                return null;
            }
        });

        // Optional: Select the first item
        if (!observableShipments.isEmpty()) {
            shipmentComboBox.getSelectionModel().selectFirst();
            loadShipmentDetails(shipmentComboBox.getSelectionModel().getSelectedItem());
            loadStatusCombobox(shipmentComboBox.getSelectionModel().getSelectedItem());
            loadStatusHistoryList(shipmentComboBox.getSelectionModel().getSelectedItem());
        }

        messageTextArea.setText("");
    }

    private void loadShipmentDetails(Shipment currentShipment) {
        shipmentInfoLabel.setText("ID Pengiriman/No.Resi: " + currentShipment.getShipmentID() + "/" + currentShipment.getReceiptNumber());
        currentStatusLabel.setText("Status Saat Ini: " + currentShipment.getStatus());
        senderInfoLabel.setText("Pengirim: " + currentShipment.getSenderName());
        receiverInfoLabel.setText("Penerima: " + currentShipment.getReceiverName());
        routeInfoLabel.setText("[" + currentShipment.getOrigin() + "] -> [" + currentShipment.getDestination() + "]");
        parcelCountLabel.setText("Jumlah Parcel: " + currentShipment.getParcels().size());
    }

    private void loadStatusCombobox(Shipment currentShipment){
        ShipmentStatus currentStatus = currentShipment.getStatus();

        if (currentStatus == ShipmentStatus.ArrivedToDestination || currentStatus == ShipmentStatus.Failed) {
            newStatusComboBox.getItems().clear();
            return;
        }

        // periksa status sebelum isi combobox
        List<ShipmentStatus> availableStatuses = Arrays.stream(ShipmentStatus.values())
                .filter(status -> status.ordinal() > currentStatus.ordinal())
                .collect(Collectors.toList());
        ObservableList<ShipmentStatus> observableStatuses = FXCollections.observableArrayList(availableStatuses.get(0));
        if(availableStatuses.get(0)!=ShipmentStatus.Failed){
            observableStatuses.add(ShipmentStatus.Failed);
        }
        newStatusComboBox.setItems(observableStatuses);

        // pilih yang pertama (kalau ada)
        if (!observableStatuses.isEmpty()) {
            newStatusComboBox.getSelectionModel().selectFirst();
        }
    }

    public void loadStatusHistoryList(Shipment currentShipment){
        List<ShipmentLogEntry> logEntries = currentShipment.getLogEntries();

        // ubah log ke string
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd, HH.mm");
        List<String> formattedEntries = logEntries.stream()
                .map(entry -> String.format("[%s] %s - %s",
                        entry.getTime().format(formatter),
                        entry.getEntryStatus().name(),
                        entry.getMessage()))
                .collect(Collectors.toList());

        // isi history
        ObservableList<String> observableEntries = FXCollections.observableArrayList(formattedEntries);
        statusHistoryList.setItems(observableEntries);
    }

    @FXML
    private void goBackToDashboard(ActionEvent event) {
        FXMLUtils.loadViewCourier(contentArea, "/fxml/courier/courier-dashboard.fxml");
    }

    @FXML
    private void refreshData(ActionEvent event) {
        loadShipmentCombobox();
    }

    @FXML
    private void updateShipmentStatus(ActionEvent event) {
        ShipmentStatus selectedStatus = newStatusComboBox.getValue();
        String message = messageTextArea.getText();

        if (selectedStatus == null || message == null || message.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Data tidak lengkap!");
            alert.showAndWait();
            return;
        }

        Shipment currentShipment = shipmentComboBox.getSelectionModel().getSelectedItem();

        shipmentRepository.findById(currentShipment.getPrimaryKey()).setStatus(selectedStatus);
        ShipmentLogEntry log = new ShipmentLogEntry(LocalDateTime.now(), selectedStatus, message);
        shipmentRepository.findById(currentShipment.getPrimaryKey()).getLogEntries().add(log);

        loadShipmentDetails(currentShipment);
        loadStatusCombobox(currentShipment);
        loadStatusHistoryList(currentShipment);
        messageTextArea.setText("");

        save();
    }

    private void save(){
        DataStore.saveShipmentToDatabase(DataStore.setting.getDataPath() + "/shipments." + DataStore.setting.getFileFormat());
    }
}

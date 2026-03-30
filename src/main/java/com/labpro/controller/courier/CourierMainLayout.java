package com.labpro.controller.courier;

import com.labpro.controller.Account;
import com.labpro.controller.Courier;
import com.labpro.controller.MainController;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.Date;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ShipmentStatus;
import com.labpro.utils.FXMLUtils;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class CourierMainLayout {
    @FXML private VBox containerVBox;

    @FXML private Label welcomeCourierLabel;
    @FXML private Label courierInfoLabel;
    @FXML private Button profileBtn;
    @FXML private Button notifBtn;
    @FXML private Button refreshBtn;

    @FXML private ImageView profileImageView;

    // Statistik
    @FXML private Label totalAssignedLabel;
    @FXML private Label pendingLabel;
    @FXML private Label inTransitLabel;
    @FXML private Label completedLabel;
    @FXML private Label totalShipmentsLabel;

    // Tabel
    @FXML private TableView<Shipment> assignedShipmentsTable;
    @FXML private TableColumn<Shipment, Integer> shipmentIdColumn;
    @FXML private TableColumn<Shipment, String> receiptColumn;
    @FXML private TableColumn<Shipment, String> originColumn;
    @FXML private TableColumn<Shipment, String> destinationColumn;
    @FXML private TableColumn<Shipment, ShipmentStatus> statusColumn;
    @FXML private TableColumn<Shipment, String> senderColumn;
    @FXML private TableColumn<Shipment, String> receiverColumn;
    @FXML private TableColumn<Shipment, Integer> parcelCountColumn;
    @FXML private TableColumn<Shipment, String> createdDateColumn;

    @FXML private Button updateStatusBtn;
    @FXML private Button viewDetailBtn;

    private Repository<Integer, Shipment> shipmentRepository;
    private Repository<String, Courier> courierRepository;
    private ArrayList<Shipment> assignedShipments;
    private Account currentAccount;
    private Courier currentCourier;

    public CourierMainLayout(Repository<Integer, Shipment> shipmentRepository, Repository<String, Courier> courierRepository, Account currentAccount){
        this.shipmentRepository = shipmentRepository;
        this.courierRepository = courierRepository;

        this.currentAccount = currentAccount;
        this.assignedShipments = shipmentRepository.getAllAsList().stream()
                .filter(s -> s.getCourier().getPrimaryKey().equals(currentAccount.getUsername()))
                .collect(Collectors.toCollection(ArrayList::new));

        this.currentCourier = courierRepository.findById(this.currentAccount.getPrimaryKey());
    }

    @FXML
    private void initialize(){

        assignedShipmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        setCourier(currentCourier);

        setupColumns();
        updateStats();
        loadData();
        loadImageFromFileSystem();
        Circle clip = new Circle(25, 25, 25); // centerX, centerY, radius (half of fitWidth)
        profileImageView.setClip(clip);
    }

    private void setupColumns(){
        shipmentIdColumn.setCellValueFactory(new PropertyValueFactory<>("shipmentID"));
        receiptColumn.setCellValueFactory(new PropertyValueFactory<>("receiptNumber"));
        originColumn.setCellValueFactory(new PropertyValueFactory<>("origin"));
        destinationColumn.setCellValueFactory(new PropertyValueFactory<>("destination"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        senderColumn.setCellValueFactory(new PropertyValueFactory<>("senderName"));
        receiverColumn.setCellValueFactory(new PropertyValueFactory<>("receiverName"));
        parcelCountColumn.setCellValueFactory(new PropertyValueFactory<>("parcelCount"));

//        createdDateColumn.setCellValueFactory(new PropertyValueFactory<>("creationDate"));

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd, HH.mm");
        createdDateColumn.setCellValueFactory(cellData -> {
            LocalDateTime dateTime = cellData.getValue().getCreationDate();
            String formatted = dateTime != null ? dateTime.format(formatter) : "";
            return new SimpleStringProperty(formatted);
        });
    }

    private void loadData(){
        assignedShipmentsTable.setItems(FXCollections.observableArrayList(assignedShipments));
    }

    public void setCourier(Courier courier) {
        this.currentCourier = courier;

        if (welcomeCourierLabel != null)
            welcomeCourierLabel.setText("Selamat datang, " + (courier != null ? courier.getFullName() : "-"));
        if (courierInfoLabel != null)
            courierInfoLabel.setText("Username: " + (courier != null ? courier.getUsername() : "-") + " | Status: " + (courier != null && courier.isActive() ? "Aktif" : "Tidak Aktif"));
    }

    private void updateStats() {
        int total = assignedShipments.size();
        int pending = (int) assignedShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.AwaitingCourier).count();
        int inTransit = (int) assignedShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.BeingSent).count();
        int completed = (int) assignedShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.ArrivedToDestination).count();
        if (totalAssignedLabel != null) totalAssignedLabel.setText(String.valueOf(total));
        if (pendingLabel != null) pendingLabel.setText(String.valueOf(pending));
        if (inTransitLabel != null) inTransitLabel.setText(String.valueOf(inTransit));
        if (completedLabel != null) completedLabel.setText(String.valueOf(completed));
        if (totalShipmentsLabel != null) totalShipmentsLabel.setText("Total: " + total + " pengiriman");
    }

    @FXML
    private void openProfilePage() {
        VBox contentArea = (VBox) containerVBox.getScene().lookup("#contentArea");
        FXMLUtils.loadViewCourier(contentArea, "/fxml/courier/courier-profile.fxml");
    }

    @FXML
    private void showNotifPopup() {
        // Filter shipment yang statusnya AwaitingCourier
        List<Shipment> awaiting = assignedShipments.stream()
            .filter(s -> s.getStatus() == ShipmentStatus.WaitingConfirmation)
            .collect(Collectors.toList());
    
        if (awaiting.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Tidak ada pengiriman yang menunggu untuk diambil.");
            alert.setHeaderText("Notifikasi");
            alert.showAndWait();
            return;
        }
    
        // Build string notifikasi
        StringBuilder sb = new StringBuilder();
        sb.append("Parcel yang harus diambil:\n\n");
        for (Shipment s : awaiting) {
            sb.append("• No Resi: ").append(s.getReceiptNumber())
              .append(" | Asal: ").append(s.getOrigin() != null ? s.getOrigin().getCity() : "-")
              .append(" | Tujuan: ").append(s.getDestination() != null ? s.getDestination().getCity() : "-")
              .append("\n");
        }
    
        Alert alert = new Alert(Alert.AlertType.INFORMATION, sb.toString());
        alert.setHeaderText("Pengiriman Menunggu Kurir");
        alert.showAndWait();
    }

    @FXML
    private void refreshData() {
        loadData();
        updateStats();
        assignedShipmentsTable.refresh();
    }

    @FXML
    private void handleUpdateStatus() {
        VBox contentArea = (VBox) containerVBox.getScene().lookup("#contentArea");
        FXMLUtils.loadViewCourier(contentArea, "/fxml/courier/status-update.fxml");
    }

    @FXML
    private void handleViewDetail() {
        Shipment selected = assignedShipmentsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Pilih data pengiriman terlebih dahulu.");
            alert.showAndWait();
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd, HH.mm");
        Alert alert = new Alert(Alert.AlertType.INFORMATION,
                "ID: " + selected.getShipmentID() +
                "\nNo Resi: " + selected.getReceiptNumber() +
                "\nStatus: " + selected.getStatus() +
                "\nAsal: " + (selected.getOrigin() != null ? selected.getOrigin().getCity() : "-") +
                "\nTujuan: " + (selected.getDestination() != null ? selected.getDestination().getCity() : "-") +
                "\nPengirim: " + selected.getSenderName() +
                "\nPenerima: " + selected.getReceiverName() +
                "\nJumlah Parcel: " + (selected.getParcels() != null ? selected.getParcels().size() : 0) +
                "\nTanggal: " + (selected.getCreationDate() != null ? selected.getCreationDate().format(formatter) : "-")
        );
        alert.showAndWait();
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
}
    package com.labpro.controller.admin;

    import java.io.File;
    import java.io.IOException;
    import java.util.Collection;
    import java.util.List;

    import com.labpro.controller.*;
    import com.labpro.controller.admin.searcher.KeywordSearchStrategy;
    import com.labpro.controller.admin.searcher.StatusSearchStrategy;
    import com.labpro.controller.admin.searcher.TypeSearchStrategy;
    import com.labpro.controller.components.SearchCriteria;
    import com.labpro.datahandler.DataStore;
    import com.labpro.datahandler.Repository;
    import com.labpro.datahandler.filehandler.FileHandler;
    import com.labpro.datahandler.filehandler.PDFHandler;
    import com.labpro.enumeration.ParcelStatus;
    import com.labpro.enumeration.ShipmentStatus;
    import com.labpro.enumeration.ShipmentType;

    import com.labpro.interfaces.searcher.SearchStrategy;
    import javafx.beans.property.SimpleObjectProperty;
    import javafx.collections.FXCollections;
    import javafx.event.ActionEvent;
    import javafx.fxml.FXML;
    import javafx.fxml.FXMLLoader;
    import javafx.scene.Parent;
    import javafx.scene.Scene;
    import javafx.scene.control.*;
    import javafx.stage.Modality;
    import javafx.stage.Stage;

        public class ShipmentManagementController {

    //        @FXML private Label totalShipmentsLabel;
    //        @FXML private Label deliveredShipmentsLabel;

            @FXML private TextField searchField;
            @FXML private ComboBox<ShipmentStatus> statusFilter;
            @FXML private ComboBox<ShipmentType> typeFilter;
            @FXML private Button deleteBtn;
            @FXML private Button ExportPDF;

            @FXML private TableView<Shipment> shipmentTable;
            @FXML private TableColumn<Shipment, Integer> idColumn;
            @FXML private TableColumn<Shipment, ShipmentType> typeColumn;
            @FXML private TableColumn<Shipment, String> originColumn;
            @FXML private TableColumn<Shipment, String> destinationColumn;
            @FXML private TableColumn<Shipment, ShipmentStatus> statusColumn;
            @FXML private TableColumn<Shipment, String> senderColumn;
            @FXML private TableColumn<Shipment, String> receiverColumn;
            @FXML private TableColumn<Shipment, String> courierColumn;

            private Repository<Integer, Shipment> shipmentRepository;
            private Repository<String, Courier> courierRepository;
            private Repository<Integer, Parcel> parcelRepository;
            private Shipment lastSelectedShipment = null;

            public ShipmentManagementController() {}

            public ShipmentManagementController(Repository<Integer, Shipment> shipmentRepository,
                                                Repository<String, Courier> courierRepository, Repository<Integer, Parcel> parcelRepository) {
                this.shipmentRepository = shipmentRepository;
                this.courierRepository = courierRepository;
                this.parcelRepository = parcelRepository;
            }

            @FXML
            public void initialize() {
                if (shipmentRepository == null || courierRepository == null || parcelRepository == null) {
                    throw new IllegalStateException("Repositories were not injected!");
                }
                shipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
                setupColumns();
                setupComboBoxes();
                loadData();
                setupRowSelection();

                searchField.setOnAction(e -> applyFilters());
                statusFilter.setOnAction(e -> applyFilters());
                typeFilter.setOnAction(e -> applyFilters());
            }

            private void setupColumns() {
                idColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getShipmentID())
                );

                typeColumn.setCellValueFactory(cellData -> {
                    Shipment shipment = cellData.getValue();
                    if (shipment instanceof DomesticShipment) {
                        return new SimpleObjectProperty<>(ShipmentType.Domestic);
                    } else if (shipment instanceof InternationalShipment) {
                        return new SimpleObjectProperty<>(ShipmentType.International);
                    } else {
                        return null;
                    }
                });

                originColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getOrigin().getCity())
                );

                destinationColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getDestination().getCity())
                );

                statusColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getStatus())
                );

                senderColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getSenderName())
                );

                receiverColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getReceiverName())
                );

                courierColumn.setCellValueFactory(cellData ->
                        new SimpleObjectProperty<>(cellData.getValue().getCourier() == null ? "No Courier" : cellData.getValue().getCourier().getFullName())
                );
            }

            private void setupComboBoxes() {
                statusFilter.setItems(FXCollections.observableArrayList(ShipmentStatus.values()));
                statusFilter.getItems().add(0, null);
                statusFilter.setPromptText("-");

                typeFilter.setItems(FXCollections.observableArrayList(ShipmentType.values()));
                typeFilter.getItems().add(0, null);
                typeFilter.setPromptText("-");
            }

            private void loadData() {
                List<Shipment> shipments = shipmentRepository.getAllAsList();
                shipmentTable.getItems().clear(); // Clear existing items
                shipmentTable.getItems().addAll(shipments);
    //            System.out.println("Loaded shipments:");
    //            for (Shipment shipment : shipments) {
    //                shipment.print();
    //            }
                shipmentTable.setItems(FXCollections.observableArrayList(shipments));
            }

            private void setupRowSelection() {
                shipmentTable.setRowFactory(tv -> {
                    TableRow<Shipment> row = new TableRow<>();
                    row.setOnMouseClicked(event -> {
                        if (!row.isEmpty()) {
                            lastSelectedShipment = row.getItem();
                        }
                    });
                    return row;
                });
            }

            private Collection<? extends Shipment> search(SearchCriteria criteria) {
                List<SearchStrategy> strategies = List.of(
                        new KeywordSearchStrategy(criteria.getKeyword()),
                        new StatusSearchStrategy(criteria.getStatus()),
                        new TypeSearchStrategy(criteria.getType())
                );

                return shipmentRepository.getAllAsList().stream()
                        .filter(shipment -> strategies.stream().allMatch(s -> s.matches(shipment)))
                        .toList();
            }

            private void applyFilters() {
                String keyword = searchField.getText() != null ? searchField.getText().toLowerCase() : "";
                ShipmentStatus selectedStatus = statusFilter.getValue();
                ShipmentType selectedType = typeFilter.getValue();

                SearchCriteria criteria = new SearchCriteria();
                criteria.setKeyword(keyword);
                criteria.setStatus(selectedStatus);
                criteria.setType(selectedType);

                Collection<? extends Shipment> filtered = search(criteria);
                shipmentTable.setItems(FXCollections.observableArrayList(filtered));
            }

            @FXML
            private void deleteShipment(ActionEvent e) {
                try {
                    if (lastSelectedShipment != null) {
                        ShipmentStatus status = lastSelectedShipment.getStatus();
                        if (status == ShipmentStatus.BeingSent ||
                                status == ShipmentStatus.ArrivedToDestination ||
                                status == ShipmentStatus.Failed) {
                            throw new IllegalStateException("Tidak bisa menghapus shipment yang sedang dikirim, sudah tiba, atau gagal.");
                        }

                        // Unregister parcels from this shipment
                        for (Parcel parcel : parcelRepository.getAllAsList()) {
                            parcel.setParcelStatus(ParcelStatus.Unregistered);
                            parcelRepository.upsert(parcel);
                        }

                        shipmentRepository.deleteById(lastSelectedShipment.getShipmentID());
                        loadData();
                        save();
                    }
                } catch (IllegalStateException ex) {
                    showAlert(ex.getMessage());
                }
            }

            @FXML
            private void handleAddShipment(ActionEvent event) {
                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/admin/shipment-form.fxml"));
                    ShipmentFormController shipmentForm = new ShipmentFormController(this.shipmentRepository, this.courierRepository, this.parcelRepository);
                    fxmlLoader.setController(shipmentForm);
                    Parent addForm = fxmlLoader.load();

                    Stage stage = new Stage();
                    stage.setTitle("Tambah Pengiriman");
                    // stage.setScene(new Scene(addForm));

                    Scene scene = new Scene(addForm);
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                    stage.setScene(scene);

                    stage.initModality(Modality.APPLICATION_MODAL); // makes it a modal window
                    stage.showAndWait();

                    // Optionally refresh the table after the form is closed
                    loadData();
                    save();

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @FXML
            private void handleEditShipment(ActionEvent event) {
                Shipment selectedShipment = shipmentTable.getSelectionModel().getSelectedItem();
                if (selectedShipment == null) {
                    // You can also show an alert here if no shipment is selected
                    return;
                }

                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/admin/edit-shipment-form.fxml"));
                    EditShipmentFormController editShipmentFormController = new EditShipmentFormController(
                            this.shipmentRepository,
                            this.courierRepository,
                            selectedShipment
                    );
                    fxmlLoader.setController(editShipmentFormController);
                    Parent editForm = fxmlLoader.load();

                    Stage stage = new Stage();
                    stage.setTitle("Edit Pengiriman");
                    Scene scene = new Scene(editForm);
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

                    stage.setScene(scene);  // Only set the scene once
                    stage.initModality(Modality.APPLICATION_MODAL);
                    stage.showAndWait();

                    loadData(); // Refresh table after editing
                    save();

                } catch (IOException e) {
                    e.printStackTrace();
                    showAlert("Gagal memuat form edit pengiriman.");
                }
            }

            @FXML
            private void handleTrackShipment(ActionEvent event) {
                Shipment selectedShipment = shipmentTable.getSelectionModel().getSelectedItem();
                if (selectedShipment == null) {
                    // Optionally show an alert if no shipment is selected
                    return;
                }

                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/admin/track-shipment.fxml"));
                    TrackShipmentController trackShipment = new TrackShipmentController(parcelRepository, selectedShipment);
                    fxmlLoader.setController(trackShipment);
                    Parent detailView = fxmlLoader.load();

                    Stage stage = new Stage();
                    stage.setTitle("Detail Pengiriman");
                    Scene scene = new Scene(detailView);
                    scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                    stage.setScene(scene);
                    // stage.setScene(new Scene(detailView));
                    stage.initModality(Modality.APPLICATION_MODAL);
                    stage.showAndWait();

                    // Optional: reload data or perform any updates after closing detail view
                    loadData();
                    save();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            @FXML
            private void clearFilters() {
                searchField.clear();
                statusFilter.getSelectionModel().clearSelection();
                typeFilter.getSelectionModel().clearSelection();
                loadData();
            }

            @FXML
            private void refreshTable() {
                loadData();
            }

            @FXML
            private void handleExport(){
                File file = FileHandler.saveLocationChooser("shipment_report.pdf", null);

                if (file != null) {
                    PDFHandler.saveShipmentReport(DataStore.shipmentRepository.getAllAsList(), file.getAbsolutePath());
                    System.out.println("Successfully saved shipment-test.pdf to " + file.getAbsolutePath());
                } else {
                    System.out.println("Location is null (user may have cancelled)");
                }
            }

            private void save(){
                DataStore.saveShipmentToDatabase(DataStore.setting.getDataPath() + "/shipments." + DataStore.setting.getFileFormat());
                DataStore.saveParcelToDatabase(DataStore.setting.getDataPath() + "/parcels." + DataStore.setting.getFileFormat());
                DataStore.saveCourierToDatabase(DataStore.setting.getDataPath() + "/couriers." + DataStore.setting.getFileFormat());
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

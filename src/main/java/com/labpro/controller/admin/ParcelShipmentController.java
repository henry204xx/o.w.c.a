package com.labpro.controller.admin;

import com.labpro.controller.Parcel;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ParcelStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.util.List;

public class ParcelShipmentController {

    @FXML private Button addBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;
    @FXML private Button saveBtn;
    @FXML private Button cancelBtn;

    @FXML private TableView<Parcel> possibleParcelsTable;
    @FXML private TableColumn<Parcel, Integer> possibleIdColumn;
    @FXML private TableColumn<Parcel, String> possibleDimensionColumn;
    @FXML private TableColumn<Parcel, Double> possibleWeightColumn;
    @FXML private TableColumn<Parcel, Double> possibleVolumeColumn;
    @FXML private TableColumn<Parcel, String> possibleItemTypeColumn;

    @FXML private TableView<Parcel> shipmentParcelsTable;
    @FXML private TableColumn<Parcel, Integer> shipmentIdColumn;
    @FXML private TableColumn<Parcel, String> shipmentDimensionColumn;
    @FXML private TableColumn<Parcel, Double> shipmentWeightColumn;
    @FXML private TableColumn<Parcel, Double> shipmentVolumeColumn;
    @FXML private TableColumn<Parcel, String> shipmentItemTypeColumn;

    private final Repository<Integer, Parcel> parcelRepository;
    private ObservableList<Parcel> unassignedParcels = FXCollections.observableArrayList();
    private ObservableList<Parcel> selectedParcels = FXCollections.observableArrayList();

    // Callback interface to communicate with parent controller
    private ParcelSelectionCallback callback;

    // Store initial parcels to pre-populate
    private List<Parcel> initialSelectedParcels;

    public interface ParcelSelectionCallback {
        void onParcelsSelected(List<Parcel> parcels);
    }

    // Original constructor
    public ParcelShipmentController(Repository<Integer, Parcel> parcelRepository) {
        this.parcelRepository = parcelRepository;
    }

    // Constructor with callback
    public ParcelShipmentController(Repository<Integer, Parcel> parcelRepository, ParcelSelectionCallback callback) {
        this.parcelRepository = parcelRepository;
        this.callback = callback;
    }

    public ParcelShipmentController(Repository<Integer, Parcel> parcelRepository,
                                    List<Parcel> initialParcels) {
        this.parcelRepository = parcelRepository;
        this.initialSelectedParcels = initialParcels;
    }

    public ParcelShipmentController(Repository<Integer, Parcel> parcelRepository,
                                    ParcelSelectionCallback callback,
                                    List<Parcel> initialParcels) {
        this.parcelRepository = parcelRepository;
        this.callback = callback;
        this.initialSelectedParcels = initialParcels;
    }

    public void setCallback(ParcelSelectionCallback callback) {
        this.callback = callback;
    }

    public void setInitialSelectedParcels(List<Parcel> parcels) {
        this.initialSelectedParcels = parcels;
    }

    @FXML
    public void initialize() {
        // Initialize table columns
        setupTableColumns();

        // Set data sources
        possibleParcelsTable.setItems(unassignedParcels);
        shipmentParcelsTable.setItems(selectedParcels);

        // Load initial data
        refreshData();

        // Pre-populate with initial parcels if provided
        if (initialSelectedParcels != null && !initialSelectedParcels.isEmpty()) {
            prePopulateSelectedParcels();
        }

        // Set up button actions
        addBtn.setOnAction(e -> addSelectedParcel());
        deleteBtn.setOnAction(e -> removeSelectedParcel());
        refreshBtn.setOnAction(e -> refreshData());

        if (saveBtn != null) {
            saveBtn.setOnAction(e -> saveParcels());
        }
        if (cancelBtn != null) {
            cancelBtn.setOnAction(e -> closeWindow());
        }
    }

    private void prePopulateSelectedParcels() {
        for (Parcel parcel : initialSelectedParcels) {
            // Remove from unassigned if it exists there
            unassignedParcels.remove(parcel);
            // Add to selected if not already there
            if (!selectedParcels.contains(parcel)) {
                selectedParcels.add(parcel);
            }
        }
    }

    private void setupTableColumns() {
        // Configure columns for possible parcels table (unregistered parcels)
        possibleIdColumn.setCellValueFactory(new PropertyValueFactory<>("parcelID"));
        possibleDimensionColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() ->
                    String.format("%d x %d x %d",
                            parcel.getDimension().getLength(),
                            parcel.getDimension().getWidth(),
                            parcel.getDimension().getHeight()
                    )
            );
        });
        possibleWeightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        possibleVolumeColumn.setCellValueFactory(new PropertyValueFactory<>("volume"));
        possibleItemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));

        // Configure columns for selected parcels table (parcels to be added to shipment)
        shipmentIdColumn.setCellValueFactory(new PropertyValueFactory<>("parcelID"));
        shipmentDimensionColumn.setCellValueFactory(cellData -> {
            Parcel parcel = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() ->
                    String.format("%d x %d x %d",
                            parcel.getDimension().getLength(),
                            parcel.getDimension().getWidth(),
                            parcel.getDimension().getHeight()
                    )
            );
        });
        shipmentWeightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        shipmentVolumeColumn.setCellValueFactory(new PropertyValueFactory<>("volume"));
        shipmentItemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
    }

    private void refreshData() {
        if (parcelRepository == null) return;

        // Clear current lists
        unassignedParcels.clear();

        // Get all unregistered parcels for the top table
        parcelRepository.getAllAsList().forEach(parcel -> {
            if (parcel.getParcelStatus() == ParcelStatus.Unregistered) {
                unassignedParcels.add(parcel);
            }
        });

        // Re-populate selected parcels if they were set initially
        if (initialSelectedParcels != null && !initialSelectedParcels.isEmpty()) {
            prePopulateSelectedParcels();
        }
    }

    private void addSelectedParcel() {
        Parcel selected = possibleParcelsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // Move from unregistered to selected
            unassignedParcels.remove(selected);
            selectedParcels.add(selected);
        }
    }

    private void removeSelectedParcel() {
        Parcel selected = shipmentParcelsTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // Move from selected back to unregistered
            selectedParcels.remove(selected);
            unassignedParcels.add(selected);
        }
    }

    private void saveParcels() {
        // Communicate selected parcels back to the parent controller
        if (callback != null) {
            callback.onParcelsSelected(FXCollections.unmodifiableObservableList(selectedParcels));
        }
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) possibleParcelsTable.getScene().getWindow();
        stage.close();
    }

    public ObservableList<Parcel> getSelectedParcels() {
        return selectedParcels;
    }
}
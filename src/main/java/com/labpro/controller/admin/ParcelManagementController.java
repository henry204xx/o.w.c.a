package com.labpro.controller.admin;

import com.labpro.controller.Parcel;
import com.labpro.controller.components.Dimension;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ParcelStatus;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

public class ParcelManagementController {

    @FXML private Label totalParcelsLabel;
    @FXML private Label unassignedParcelsLabel;
    @FXML private Label totalWeightLabel;
    @FXML private Label totalVolumeLabel;

    @FXML private TextField searchField;
    @FXML private ComboBox<ParcelStatus> statusFilter;
    @FXML private ComboBox<String> itemTypeFilter;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button viewBtn;
    @FXML private Button deleteBtn;
    @FXML private Button statusFilterButton;

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, Integer> idColumn;
    @FXML private TableColumn<Parcel, Dimension> dimensionColumn;
    @FXML private TableColumn<Parcel, Integer> weightColumn;
    @FXML private TableColumn<Parcel, Integer> volumeColumn;
    @FXML private TableColumn<Parcel, String> itemTypeColumn;
    @FXML private TableColumn<Parcel, ParcelStatus> statusColumn;

    private Repository<Integer, Parcel> parcelRepository;
    private Parcel lastClickedParcel = null;

    // Konstruktor
    public ParcelManagementController(){}

    public ParcelManagementController(Repository<Integer, Parcel> parcelRepository){
        this.parcelRepository = parcelRepository;
    }

    // General Methods
    @FXML
    private void refreshTable() {
        clearFilters();
        parcelTable.refresh();
        setupComboboxes();
    }

    @FXML
    private void showUnassignedOnly() {
        // sudah dihandle filter
    }

    @FXML
    private void clearFilters() {
        searchField.clear();
        itemTypeFilter.getSelectionModel().clearSelection();
        statusFilter.getSelectionModel().clearSelection();
        loadData();
    }

    private void searchAndFilter(){
        String query = searchField.getText().toLowerCase();
        String itemType = itemTypeFilter.getValue();
        ParcelStatus parcelStatus = statusFilter.getValue();

        List<Parcel> parcelList = parcelRepository.getAllAsList();
        List<Parcel> filteredList = parcelList.stream().filter(c ->{
            boolean isQueryMatch = true;
            if(query!=null && !query.isBlank()){
                String id = c.getParcelID().toString().toLowerCase();
                String type = c.getItemType().toLowerCase();
                isQueryMatch = id.equals(query) || type.contains(query);
            }

            boolean isItemTypeMatch = true;
            if(itemType!=null){
                isItemTypeMatch = (c.getItemType().equals(itemType));
            }

            boolean isStatusMatch = true;
            if(parcelStatus!=null){
                isStatusMatch = (c.getParcelStatus()==parcelStatus);
            }

            return isQueryMatch && isItemTypeMatch && isStatusMatch;
        }).toList();

        parcelTable.setItems(FXCollections.observableArrayList(filteredList));
        updateStatistics(filteredList);
    }

    // Initialize-Related Methods
    private void setupColumns(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("parcelID"));
        dimensionColumn.setCellValueFactory(new PropertyValueFactory<>("dimension"));
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        volumeColumn.setCellValueFactory(new PropertyValueFactory<>("volume"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("parcelStatus"));
    }

    private void setupComboboxes(){
        List<Parcel> parcelList = parcelRepository.getAllAsList();

        Set<String> itemTypes = parcelList.stream()
                .map(Parcel::getItemType)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(TreeSet::new));

        List<String> options = new ArrayList<>();
        options.addAll(itemTypes);

        itemTypeFilter.setItems(FXCollections.observableArrayList(options));
        itemTypeFilter.getItems().add(0, null);
        itemTypeFilter.setPromptText("-");

        statusFilter.setItems(FXCollections.observableArrayList(ParcelStatus.values()));
        statusFilter.getItems().add(0, null);
        statusFilter.setPromptText("-");
    }

    private void loadData(){
        List<Parcel> parcelList = parcelRepository.getAllAsList();
        parcelTable.setItems(FXCollections.observableArrayList(parcelList));
        updateStatistics(parcelList);
    }

    private void updateStatistics(List<Parcel> parcelList){
        Integer unassignedCount = 0;
        Integer totalWeight = 0;
        Integer totalVolume = 0;

        for(Parcel p : parcelList){
            if(p.getParcelStatus() == ParcelStatus.Unregistered){
                unassignedCount++;
            }
            totalWeight += p.getWeight();
            totalVolume += p.getVolume();
        }

        totalParcelsLabel.setText(Integer.valueOf(parcelList.size()).toString());
        unassignedParcelsLabel.setText(unassignedCount.toString());
        totalWeightLabel.setText(totalWeight  + " g");
        totalVolumeLabel.setText(totalVolume.toString());
    }


    // Event-Related Methods
    private void setupClickOnRow(Consumer<Parcel> onClick){
        parcelTable.setRowFactory(tv ->{
            TableRow<Parcel> row = new TableRow<>();
            row.setOnMouseClicked(event ->{
                if(event.getClickCount() == 1 && (!row.isEmpty())){
                    Parcel clickedParcel = row.getItem();
                    onClick.accept(clickedParcel);
                }
            });
            return row;
        });
    }

    @FXML
    private void handleAddButton(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/parcel-form.fxml"));
            loader.setController(new ParcelFormController(parcelRepository));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Tambah Parsel");
            // stage.setScene(new Scene(root));

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refreshTable();
            save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditButton(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/parcel-form.fxml"));

            Stage stage = new Stage();
            if(lastClickedParcel==null){
                stage.setTitle("Tambah Parsel");
                loader.setController(new ParcelFormController(parcelRepository));
            } else{
                if(lastClickedParcel.getParcelStatus()==ParcelStatus.Unregistered){
                    stage.setTitle("Edit Parsel");
                    loader.setController(new ParcelFormController(parcelRepository, lastClickedParcel));
                } else{
                    stage.setTitle("Detail Parsel");
                    loader.setController(new ParcelFormController(lastClickedParcel));
                }
            }

            Parent root = loader.load();

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            stage.setScene(scene);

            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
            refreshTable();
            save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDetailsButton(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/parcel-form.fxml"));

            Stage stage = new Stage();
            if(lastClickedParcel!=null){
                stage.setTitle("Detail Parsel");
                loader.setController(new ParcelFormController(lastClickedParcel));
                
                Parent root = loader.load();

                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                stage.setScene(scene);

                stage.initModality(Modality.APPLICATION_MODAL);
                stage.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pilih parsel terlebih dahulu.");
                alert.showAndWait();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteButton(ActionEvent event){
        if(lastClickedParcel!=null){
            if(lastClickedParcel.getParcelStatus()==ParcelStatus.Registered){
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Parsel terdaftar dalam pengiriman. Tidak dapat dihapus.");
                alert.showAndWait();
                return;
            }
            parcelRepository.deleteById((lastClickedParcel.getPrimaryKey()));
            loadData();
            save();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pilih parsel terlebih dahulu.");
            alert.showAndWait();
        }
    }

    private void save(){
        DataStore.saveParcelToDatabase(DataStore.setting.getDataPath() + "/parcels." + DataStore.setting.getFileFormat());
        System.out.println(DataStore.setting.getDataPath() + "/parcels." + DataStore.setting.getFileFormat());
    }

    @FXML
    public void initialize() {
        parcelTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        parcelTable.setEditable(true);
        setupColumns();
        setupComboboxes();
        loadData();

        statusFilterButton.setVisible(false);

        setupClickOnRow(parcel->{
            lastClickedParcel = parcel;
        });

        searchField.setOnKeyPressed(event->{
            if(event.getCode()== KeyCode.ENTER){
                String query = searchField.getText();
                System.out.println(query);
            }
        });

        searchField.setOnAction(event -> searchAndFilter());
        itemTypeFilter.setOnAction(event -> searchAndFilter());
        statusFilter.setOnAction(event -> searchAndFilter());
    }
}

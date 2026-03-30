package com.labpro.controller.admin;

import com.labpro.controller.Account;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.Repository;
import com.labpro.controller.Courier;
import com.labpro.controller.components.Date;
import com.labpro.datahandler.filehandler.FileHandler;
import com.labpro.datahandler.filehandler.PDFHandler;
import com.labpro.enumeration.Gender;
import com.labpro.controller.admin.CourierFormController;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

public class CourierManagementController {

    @FXML private TextField searchField;
    @FXML private ComboBox<Gender> genderFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Button addBtn;
    @FXML private Button editBtn;
    @FXML private Button viewBtn;
    @FXML private Button toggleStatusBtn;
    @FXML private Button deleteBtn;
    @FXML private Button ExportPDF;
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> usernameColumn;
    @FXML private TableColumn<Courier, String> fullNameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, Date> birthDateColumn;
    @FXML private TableColumn<Courier, Date> joinDateColumn;
    @FXML private TableColumn<Courier, Boolean> activeColumn;

    private Repository<String, Courier> courierRepository;
    private Repository<String, Account> accountRepository;
    private Courier lastClickedCourier = null;

    // Konstruktor
    public CourierManagementController(){}

    public CourierManagementController(Repository<String, Courier> courierRepository){
        this.courierRepository = courierRepository;
        this.accountRepository = DataStore.accountRepository;
    }

    // General Methods
    @FXML
    private void refreshTable() {
        clearFilters();
        courierTable.refresh();
    }

    @FXML
    private void clearFilters() {
        searchField.clear();
        genderFilter.getSelectionModel().clearSelection();
        statusFilter.getSelectionModel().clearSelection();
        loadData();
    }

    private void searchAndFilter(){
        String query = searchField.getText().toLowerCase();
        Gender gender = genderFilter.getValue();
        String statusString = statusFilter.getValue();
        boolean status;

        if(statusString!=null && statusString!="-"){
            if(statusString=="Aktif"){status=true;}
            else{status=false;}
        }

        List<Courier> courierList = courierRepository.getAllAsList();
        List<Courier> filteredList = courierList.stream().filter(c ->{
            boolean isQueryMatch = true;
            if(query!=null && !query.isBlank()){
                String username = c.getUsername().toLowerCase();
                String fullname = c.getFullName().toLowerCase();
                isQueryMatch = username.contains(query) || fullname.contains(query);
            }

            boolean isGenderMatch = true;
            if(gender!=null){
                isGenderMatch = (c.getGender()==gender);
            }

            boolean isStatusMatch = true;
            if(statusString!=null){
                isStatusMatch = (c.getStatus().equals(statusString));
            }

            return isQueryMatch && isGenderMatch && isStatusMatch;
        }).toList();

        courierTable.setItems(FXCollections.observableArrayList(filteredList));
    }

    // Initialize-Related Methods
    private void setupColumns(){
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        birthDateColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        joinDateColumn.setCellValueFactory(new PropertyValueFactory<>("joinDate"));
        activeColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    private void setupComboboxes(){
        genderFilter.setItems(FXCollections.observableArrayList(Gender.values()));
        genderFilter.getItems().add(0, null);
        genderFilter.setPromptText("-");

        statusFilter.setItems(FXCollections.observableArrayList("Aktif", "Tidak Aktif"));
        statusFilter.getItems().add(0, null);
        statusFilter.setPromptText("-");
    }

    public void loadData(){
        List<Courier> courierList = courierRepository.getAllAsList();
        courierTable.setItems(FXCollections.observableArrayList(courierList));
    }


    // Event-Related Methods
    private void setupClickOnRow(Consumer<Courier> onClick){
        courierTable.setRowFactory(tv ->{
            TableRow<Courier> row = new TableRow<>();
            row.setOnMouseClicked(event ->{
                if(event.getClickCount() == 1 && (!row.isEmpty())){
                    Courier clickedCourier = row.getItem();
                    onClick.accept(clickedCourier);
                }
            });
            return row;
        });
    }

    @FXML
    private void handleAddButton(){
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/courier-form.fxml"));
            loader.setController(new CourierFormController(courierRepository));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Tambah Kurir");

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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/courier-form.fxml"));

            Stage stage = new Stage();
            if(lastClickedCourier==null){
                loader.setController(new CourierFormController(courierRepository));
                stage.setTitle("Tambah Kurir");
            } else {
                loader.setController(new CourierFormController(courierRepository, lastClickedCourier));
                stage.setTitle("Edit Kurir");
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin/courier-form.fxml"));

            Stage stage = new Stage();
            if(lastClickedCourier!=null) {
                loader.setController(new CourierFormController(lastClickedCourier));
                stage.setTitle("Detail Kurir");

                Parent root = loader.load();
                // stage.setScene(new Scene(root));

                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
                stage.setScene(scene);

                stage.initModality(Modality.APPLICATION_MODAL); // Block interaction with other windows
                stage.showAndWait(); // Optional: wait until the form is closed
            } else{
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pilih kurir terlebih dahulu.");
                alert.showAndWait();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleDeleteButton(ActionEvent event){
        if(lastClickedCourier!=null){
            String oldImagePath = DataStore.setting.getDataPath() + "/images/" + lastClickedCourier.getPhoto();
            deleteImageFromFileSystem(oldImagePath);
            accountRepository.deleteById(lastClickedCourier.getUsername());
            courierRepository.deleteById((lastClickedCourier.getPrimaryKey()));
            loadData();
            save();
        } else{
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pilih kurir terlebih dahulu.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleToggleStatusButton(ActionEvent event){
        if(lastClickedCourier!=null){
            lastClickedCourier.setActive(!lastClickedCourier.isActive());
            loadData();
            courierTable.refresh();
            save();
        } else{
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Pilih kurir terlebih dahulu.");
            alert.showAndWait();
        }
    }

    private void save(){
        DataStore.saveCourierToDatabase(DataStore.setting.getDataPath() + "/couriers." + DataStore.setting.getFileFormat());
        DataStore.saveAccountToDatabase(DataStore.setting.getDataPath() + "/accounts." + DataStore.setting.getFileFormat());
    }

    @FXML
    private void handleExport(){
        File file = FileHandler.saveLocationChooser("courier_report.pdf", null);

        if (file != null) {
            PDFHandler.saveCourierReport(DataStore.courierRepository.getAllAsList(), file.getAbsolutePath());
            System.out.println("Successfully saved courier-test.pdf to " + file.getAbsolutePath());
        } else {
            System.out.println("Location is null (user may have cancelled)");
        }
    }

    public void deleteImageFromFileSystem(String path){
        File oldFile = new File(path);
        if (oldFile.exists()) {
            oldFile.delete();
        }
    }

    @FXML
    private void initialize(){
        courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        courierTable.setEditable(true);

        setupColumns();
        setupComboboxes();
        loadData();

        ObservableList<Courier> couriers = courierTable.getItems();

        setupClickOnRow(courier->{
            lastClickedCourier = courier;
        });

        searchField.setOnKeyPressed(event->{
            if(event.getCode()== KeyCode.ENTER){
                String query = searchField.getText();
                System.out.println(query);
            }
        });

        searchField.setOnAction(event -> searchAndFilter());
        genderFilter.setOnAction(event -> searchAndFilter());
        statusFilter.setOnAction(event -> searchAndFilter());
    }
}
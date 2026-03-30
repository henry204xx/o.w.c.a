package com.labpro.controller.admin;

import com.labpro.controller.Parcel;
import com.labpro.controller.components.Dimension;
import com.labpro.controller.factory.ParcelFactory;
import com.labpro.datahandler.Repository;
import com.labpro.datahandler.barcode.BarcodeScanner;
import com.labpro.enumeration.ParcelStatus;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.*;
import java.util.stream.Collectors;

public class ParcelFormController {
    @FXML private Label textLabel;
    @FXML private TextField idField;
    @FXML private TextField lengthField;
    @FXML private TextField widthField;
    @FXML private TextField heightField;
    @FXML private TextField weightField;
    @FXML private TextField volumeField;
    @FXML private TextField itemTypeField;
    @FXML private ComboBox<ParcelStatus> statusField;
    @FXML private Button cancelBtn;
    @FXML private Button webcamBtn;
    @FXML private Button saveBtn;

    private final Repository<Integer, Parcel> parcelRepository;
    private Parcel currentParcel = null;


    public ParcelFormController(Parcel currentParcel){
        this.parcelRepository = null;
        this.currentParcel = currentParcel;
    }

    public ParcelFormController(Repository<Integer, Parcel> parcelRepository){
        this.parcelRepository = parcelRepository;
        this.currentParcel = null;
    }

    public ParcelFormController(Repository<Integer, Parcel> parcelRepository, Parcel currentParcel){
        this.parcelRepository = parcelRepository;
        this.currentParcel = currentParcel;
    }

    private TextFormatter<String> dimensionFormatter(){
        return new TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d*")) {
                return change;
            }
            return null;
        });
    }

    private void setupDimensionField(TextField field){
        field.setTextFormatter(dimensionFormatter());
        field.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused && field.getText().isEmpty()) {
                field.setText("0");
            }
        });
    }

    private void setupVolume(){
        lengthField.textProperty().addListener((obs, oldVal, newVal) -> updateVolume());
        widthField.textProperty().addListener((obs, oldVal, newVal) -> updateVolume());
        heightField.textProperty().addListener((obs, oldVal, newVal) -> updateVolume());
    }

    private void updateVolume(){
        try{
            int l = Integer.parseInt(lengthField.getText());
            int w = Integer.parseInt(widthField.getText());
            int h = Integer.parseInt(heightField.getText());
            int volume = l * w * h;
            volumeField.setText(String.valueOf(volume));
        } catch(Exception e){
            volumeField.setText("0");
        }
    }

    private void setupCombobox(){
        statusField.setItems(FXCollections.observableArrayList(ParcelStatus.values()));
        statusField.setValue(ParcelStatus.Unregistered);

        statusField.setVisible(false);
    }

    private void fillFields(){
        idField.setText(currentParcel.getParcelID().toString());
        lengthField.setText(currentParcel.getDimension().getLength().toString());
        widthField.setText(currentParcel.getDimension().getWidth().toString());
        heightField.setText(currentParcel.getDimension().getHeight().toString());
        weightField.setText(currentParcel.getWeight().toString());
        volumeField.setText(currentParcel.getVolume().toString());
        itemTypeField.setText(currentParcel.getItemType());
        statusField.setValue(currentParcel.getParcelStatus());
    }

    private void setupNumbers(){
        lengthField.setText("0");
        widthField.setText("0");
        heightField.setText("0");
        weightField.setText("0");
    }

    private void setupView(){
        idField.setEditable(false);
        lengthField.setEditable(false);
        widthField.setEditable(false);
        heightField.setEditable(false);
        weightField.setEditable(false);
        volumeField.setEditable(false);
        itemTypeField.setEditable(false);
        statusField.setDisable(true);
        cancelBtn.setVisible(false);
        saveBtn.setVisible(false);
        webcamBtn.setVisible(false);
    }

    @FXML
    public void initialize() {
        if(currentParcel == null && parcelRepository!=null){
            idField.setText("ID akan terisi secara otomatis.");
            setupNumbers();
        } else if(currentParcel != null && parcelRepository==null){
            textLabel.setText("Detail Parsel");
            fillFields();
            setupView();
        }else{
            textLabel.setText("Edit Parsel");
            webcamBtn.setVisible(false);
            fillFields();
        }
        idField.setEditable(false);
        volumeField.setEditable(false);

        setupDimensionField(lengthField);
        setupDimensionField(widthField);
        setupDimensionField(heightField);
        setupDimensionField(weightField);

        setupCombobox();
        setupVolume();
        
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleSave() {
        try{
            Integer length = Integer.parseInt(lengthField.getText());
            Integer width = Integer.parseInt(widthField.getText());
            Integer height = Integer.parseInt(heightField.getText());
            Integer weight = Integer.parseInt(weightField.getText());
            Integer volume = Integer.parseInt(volumeField.getText());
            String itemType = itemTypeField.getText();
            ParcelStatus status = statusField.getValue();

            if (length <= 0 || width <= 0 || height <= 0 || weight <= 0 || volume <= 0 || itemType == null || itemType.trim().isEmpty() || status == null){
                throw new IllegalArgumentException("Semua field harus diisi!");
            }

            Dimension d = new Dimension(length, width, height);
            if(currentParcel==null){
                currentParcel = ParcelFactory.createParcelFromRepo(parcelRepository, d, weight, itemType, status);
                parcelRepository.upsert(currentParcel);
            } else{
                currentParcel.setDimension(d);
                currentParcel.setWeight(weight);
                currentParcel.setItemType(itemType);
                currentParcel.setParcelStatus(status);
            }

            Stage stage = (Stage) cancelBtn.getScene().getWindow();
            stage.close();
        } catch(IllegalArgumentException e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION, e.getMessage());
            alert.showAndWait();
        } catch (Exception e){
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Invalid data.");
            alert.showAndWait();
        }
    }

    @FXML
    private void handleAddFromBarcode(){
        try {
            currentParcel = BarcodeScanner.scanParcelFromBarcode2(parcelRepository, null);

            if (currentParcel != null) {
                currentParcel.print();
                parcelRepository.upsert(currentParcel);

                Stage stage = (Stage) cancelBtn.getScene().getWindow();
                stage.close();
            } else {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Parsel tidak valid!");
                alert.showAndWait();
            }
        } catch (Exception e) {
        }
    }

}

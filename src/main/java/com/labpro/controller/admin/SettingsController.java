package com.labpro.controller.admin;

import com.labpro.controller.Parcel;
import com.labpro.controller.Setting;
import com.labpro.datahandler.DataStore;

import com.labpro.utils.FXMLUtils;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.collections.FXCollections;

import javax.xml.crypto.Data;

import java.io.File;

import com.labpro.App;
import com.labpro.controller.plugin.HairuNaraSekininTotteNe;

import static com.labpro.utils.FXMLUtils.initializeDependencies;

public class SettingsController {

    // Data Storage Settings
    @FXML private TextField dataPathField;
    @FXML private Button browseDataPathBtn;
    @FXML private ComboBox<String> fileFormatCombo;
    @FXML private Label dataLocationLabel;
    @FXML private Button saveDataSettingsBtn;
    @FXML private Button loadDataBtn;
    @FXML private Button exportDataBtn;

    // Plugin Management
    @FXML private ListView<String> loadedPluginsList;
    @FXML private Button loadPluginBtn;
    @FXML private Button removePluginBtn;
    @FXML private Label selectedPluginLabel;
    @FXML private TextArea pluginDescriptionArea;

    // Application Settings
    @FXML private CheckBox autoSaveCheckBox;
    @FXML private Spinner<Integer> autoSaveIntervalSpinner;
    @FXML private CheckBox enableLoggingCheckBox;
    @FXML private ComboBox<String> themeCombo;

    // System Information
    @FXML private Label javaVersionLabel;
    @FXML private Label javafxVersionLabel;
    @FXML private Label memoryUsageLabel;

    private Setting currentSetting;
    public SettingsController(){}
    
    public SettingsController(Setting currentSetting){
        this.currentSetting = currentSetting;
    }

    @FXML
    public void initialize() {
        if (currentSetting == null){
            throw new IllegalStateException("Repositories were not injected!");
        }
        setupDataStorageSettings();
        setupPluginManagement();
        setupApplicationSettings();
        setupSystemInformation();
        loadCurrentSettings();
    }

    private void setupDataStorageSettings() {
        if (fileFormatCombo != null) {
            fileFormatCombo.setItems(FXCollections.observableArrayList("json", "xml"));
            fileFormatCombo.setValue(currentSetting.getFileFormat());
        }
        if (browseDataPathBtn != null) {
            browseDataPathBtn.setOnAction(e -> browseDataPath());
        }
        if (saveDataSettingsBtn != null) {
            saveDataSettingsBtn.setOnAction(e -> saveDataSettings());
        }
        if (loadDataBtn != null) {
            loadDataBtn.setOnAction(e -> loadData());
        }
        if (exportDataBtn != null) {
            exportDataBtn.setOnAction(e -> exportData());
        }
    }

    private void setupPluginManagement() {
        if (loadedPluginsList != null) {
            loadedPluginsList.setItems(FXCollections.observableArrayList(currentSetting.getPlugins()));
            loadedPluginsList.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> onPluginSelected(newVal)
            );
        }
        if (loadPluginBtn != null) {
            loadPluginBtn.setOnAction(e -> loadPlugin());
        }
        if (removePluginBtn != null) {
            removePluginBtn.setOnAction(e -> removePlugin());
        }
    }

    private void setupApplicationSettings() {
        if (autoSaveCheckBox != null) {
            autoSaveCheckBox.setSelected(true);
        }
        if (autoSaveIntervalSpinner != null) {
            autoSaveIntervalSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 60, 5)
            );
        }
        enableLoggingCheckBox.setVisible(false);

        if (themeCombo != null) {
            themeCombo.setItems(FXCollections.observableArrayList(
                "Quantum Dark", "Quantum Light", "System Default"
            ));
            themeCombo.setValue(currentSetting.getTheme());
        }
    }

    private void setupSystemInformation() {
        updateSystemInformation();
    }

    private void loadCurrentSettings() {
        dataPathField.setText(currentSetting.getDataPath());
        dataLocationLabel.setText(currentSetting.getDataPath());
    }

    // --- THEME SWITCHING LOGIC ---
    private void applyTheme(String themeName) {
        // Dapatkan scene dari themeCombo (atau dari komponen lain jika themeCombo null)
        Scene scene = null;
        if (themeCombo != null && themeCombo.getScene() != null) {
            scene = themeCombo.getScene();
        } else if (dataPathField != null && dataPathField.getScene() != null) {
            scene = dataPathField.getScene();
        }
        if (scene == null) return;

        // Hapus semua styleClass tema khusus pada root
        scene.getRoot().getStyleClass().removeAll("light-theme");

        // Apply class sesuai tema
        if ("Quantum Light".equals(themeName)) {
            scene.getRoot().getStyleClass().add("light-theme");
            currentSetting.setTheme("Quantum Light");
        } else{
            currentSetting.setTheme("Quantum Dark");
        }
        // Untuk tema lain ("Quantum Dark" atau "System Default"), stay dark (tidak perlu aksi tambahan)
    }

    @FXML
    private void browseDataPath() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Pilih Folder Data");

        File currentDir = new File(dataPathField.getText());
        if (currentDir.exists()) {
            directoryChooser.setInitialDirectory(currentDir);
        }

        Stage stage = (Stage) browseDataPathBtn.getScene().getWindow();
        File selectedDirectory = directoryChooser.showDialog(stage);

        if (selectedDirectory != null) {
            dataPathField.setText(selectedDirectory.getAbsolutePath());
            dataLocationLabel.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    private void saveDataSettings() {
        String oldFormat = currentSetting.getFileFormat();
        String oldDataPath = currentSetting.getDataPath();

        try {
            String dataPath = dataPathField.getText();
            String format = fileFormatCombo.getValue();

            if(dataPath == null || dataPath.isBlank()){
                throw new IllegalArgumentException("Path kosong.");
            }
            if(format == null || (!format.equalsIgnoreCase("json") && !format.equalsIgnoreCase("xml"))){
                throw new IllegalArgumentException("Format file tidak valid");
            }

            loadNewSetting(format, dataPath);

            System.out.println("Using new config: ");
            System.out.println("Data Path: " + dataPath);
            System.out.println("Format: " + format);
            showAlert("Sukses", "berganti ke konfigurasi baru...", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("Error", "Gagal menyimpan pengaturan: " + e.getMessage(), Alert.AlertType.ERROR);

            // rollback setting
            DataStore.configureAdapter(oldFormat);
            DataStore.loadAll(oldDataPath);
            currentSetting = DataStore.setting;
        }
    }

    private void loadNewSetting(String format, String dataPath){
        DataStore.configureAdapter(format);
        DataStore.loadAll(dataPath);
        currentSetting = DataStore.setting;

        setupDataStorageSettings();
        setupPluginManagement();

        if (autoSaveCheckBox != null) {
            autoSaveCheckBox.setSelected(true);
        }
        if (autoSaveIntervalSpinner != null) {
            autoSaveIntervalSpinner.setValueFactory(
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 60, 5)
            );
        }
        enableLoggingCheckBox.setVisible(false);

        setupSystemInformation();
        loadCurrentSettings();
        applyTheme(currentSetting.getTheme());

        FXMLUtils.initializeDependencies();
    }

    @FXML
    private void loadData() {
        try{
            loadNewSetting(currentSetting.getFileFormat(), currentSetting.getDataPath());
            showAlert("Sukses", "Data berhasil di-load!", Alert.AlertType.INFORMATION);
        } catch(Exception e){
            showAlert("Error", "Gagal menyimpan pengaturan: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void exportData() {
        String oldFormat = currentSetting.getFileFormat();
        String oldDataPath = currentSetting.getDataPath();
        try{
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Folder Lokasi Ekspor");

            File initialDir = new File(System.getProperty("user.dir"));
            if (initialDir.exists() && initialDir.isDirectory()) {
                directoryChooser.setInitialDirectory(initialDir);
            }

            Stage stage = (Stage) exportDataBtn.getScene().getWindow();
            File selectedDirectory = directoryChooser.showDialog(stage);

            if (selectedDirectory != null) {
                String folderPath = selectedDirectory.getAbsolutePath();
                DataStore.setting.setDataPath(folderPath);
                DataStore.setting.setFileFormat(fileFormatCombo.getValue());
                DataStore.configureAdapter(fileFormatCombo.getValue());
                DataStore.saveAll(folderPath);

                showAlert("Sukses", "Data akan diekspor ke folder:\n" + selectedDirectory.getName(), Alert.AlertType.INFORMATION);
            } else {
                showAlert("Batal", "Tidak ada folder yang dipilih.", Alert.AlertType.WARNING);
            }

            DataStore.configureAdapter(oldFormat);
            DataStore.loadAll(oldDataPath);
            currentSetting = DataStore.setting;
        } catch(Exception e){
            showAlert("Error", "Gagal menerapkan pengaturan: " + e.getMessage(), Alert.AlertType.ERROR);

            DataStore.configureAdapter(oldFormat);
            DataStore.loadAll(oldDataPath);
            currentSetting = DataStore.setting;
        }

    }

    @FXML
    private void loadPlugin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Load Plugin");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JAR files (*.jar)", "*.jar")
        );

        File initialDir = new File(System.getProperty("user.dir"));
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        Stage stage = (Stage) loadPluginBtn.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            String pluginName = file.getName().replace(".jar", "");
            loadedPluginsList.getItems().add(pluginName + " v1.0");
            currentSetting.addPlugin(pluginName + " v1.0");
            save();
            HairuNaraSekininTotteNe.loadPlugin(file);
            showAlert("Sukses", "Plugin " + pluginName + " berhasil dimuat!", Alert.AlertType.INFORMATION);
        }
    }

    @FXML
    private void removePlugin() {
        String selectedPlugin = loadedPluginsList.getSelectionModel().getSelectedItem();
        if (selectedPlugin != null) {
            loadedPluginsList.getItems().remove(selectedPlugin);
            currentSetting.removePlugin(selectedPlugin);
            save();
            String pluginName = selectedPlugin.replace(" v1.0", "");

            HairuNaraSekininTotteNe.unloadPlugin(pluginName);

            selectedPluginLabel.setText("No plugin selected");
            pluginDescriptionArea.setText("");

            showAlert("Sukses", "Plugin berhasil dihapus!", Alert.AlertType.INFORMATION);
        } else {
            showAlert("Peringatan", "Pilih plugin yang ingin dihapus!", Alert.AlertType.WARNING);
        }
    }

    private void onPluginSelected(String pluginName) {
        if (pluginName != null) {
            selectedPluginLabel.setText(pluginName);
            String description = getPluginDescription(pluginName);
            pluginDescriptionArea.setText(description);
        }
    }

    private String getPluginDescription(String pluginName) {
        if (pluginName.contains("Analytics")) {
            return "Plugin untuk menampilkan analitik dan statistik pengiriman dalam bentuk grafik dan chart. Mendukung berbagai jenis visualisasi data seperti pie chart, bar chart, dan line chart.";
        } else if (pluginName.contains("Reports")) {
            return "Plugin untuk menghasilkan laporan dalam format PDF. Dapat membuat laporan pengiriman, kurir, dan parsel dengan template yang dapat disesuaikan.";
        } else if (pluginName.contains("Barcode")) {
            return "Plugin untuk scanning barcode menggunakan kamera. Mendukung format EAN-13 dan Code 128 untuk identifikasi parsel dengan cepat.";
        } else {
            return "Deskripsi plugin tidak tersedia.";
        }
    }

    @FXML
    private void applySettings() {
        try {
            boolean autoSave = autoSaveCheckBox.isSelected();
            Integer interval = autoSaveIntervalSpinner.getValue();
            boolean logging = enableLoggingCheckBox.isSelected();
            String theme = themeCombo.getValue();

            if(interval==null || theme==null || theme.isEmpty()){
                throw new IllegalArgumentException("Isi seluruh data terlebih dahulu!");
            }
            System.out.println("Applying settings:");
            System.out.println("Auto Save: " + autoSave);
            System.out.println("Interval: " + interval + " minutes");
            System.out.println("Logging: " + logging);
            System.out.println("Theme: " + theme);

            currentSetting.setAutoSaveInterval(interval);
            currentSetting.setTheme(theme);

            DataStore.saveSettingToDatabase(currentSetting.getDataPath());

            // Optional: apply theme (kalau user klik tombol apply, bukan dari ComboBox listener)
            applyTheme(theme);

            showAlert("Sukses", "Pengaturan aplikasi berhasil diterapkan!", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            showAlert("Error", "Gagal menerapkan pengaturan: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void resetToDefaults() {
        if (autoSaveCheckBox != null) autoSaveCheckBox.setSelected(true);
        if (autoSaveIntervalSpinner != null) autoSaveIntervalSpinner.getValueFactory().setValue(5);
        if (enableLoggingCheckBox != null) enableLoggingCheckBox.setSelected(false);
        if (themeCombo != null) themeCombo.setValue("Quantum Dark");
        if (fileFormatCombo != null) fileFormatCombo.setValue("JSON");
        if (dataPathField != null) dataPathField.setText("data/");
        showAlert("Sukses", "Pengaturan berhasil direset ke default!", Alert.AlertType.INFORMATION);
    }

    @FXML
    private void refreshSystemInfo() {
        updateSystemInformation();
        showAlert("Sukses", "Informasi sistem berhasil diperbarui!", Alert.AlertType.INFORMATION);
    }

    private void updateSystemInformation() {
        if (javaVersionLabel != null) {
            javaVersionLabel.setText(System.getProperty("java.version"));
        }
        if (javafxVersionLabel != null) {
            String fxVersion = System.getProperty("javafx.version");
            javafxVersionLabel.setText(fxVersion != null ? fxVersion : "Unknown");
        }
        if (memoryUsageLabel != null) {
            Runtime runtime = Runtime.getRuntime();
            long usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
            long totalMemory = runtime.totalMemory() / 1024 / 1024;
            memoryUsageLabel.setText(usedMemory + " MB / " + totalMemory + " MB");
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void save(){
        DataStore.saveSettingToDatabase(currentSetting.getDataPath() + "/setting." + currentSetting.getFileFormat());
    }
}

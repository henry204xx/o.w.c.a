package com.labpro.datahandler;
import com.labpro.controller.*;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.interfaces.adapter.DataManagerAdapter;

// DO NOT USE THIS CLASS IN CONTROLLER CLASSES
// Should you need to use Repositories, make parameters to accept Repositories in general, do not hard code DataStore in the classes
// This will only be used in main OR test functions
public final class DataStore {
    // Static repositories attribute
    public static Account currentAccount = new Account();
    public static Repository<String, Account> accountRepository = new Repository<>();
    public static Repository<Integer, ShipmentRaw> rawShipmentRepository = new Repository<>();
    public static Repository<Integer, Shipment> shipmentRepository = new Repository<>();
    public static Repository<Integer, Parcel> parcelRepository = new Repository<>();
    public static Repository<String, Courier> courierRepository = new Repository<>();
    public static Setting setting;

    private static DataManagerAdapter adapter = new JSONHandler();

    // Private constructor to prevent instantiation
    private DataStore() {
        throw new UnsupportedOperationException("DataStore is a static utility class and cannot be instantiated.");
    }

    public static void configureAdapter(String format) {
        switch (format.toLowerCase()) {
            case "json": adapter = new JSONHandler(); break;
            case "xml": adapter = new XMLHandler(); break;
            default: throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }

    /*
     * ==========================================
     * === SECTION: DATABASE LOADER AND SAVER ===
     * ==========================================
     */
    // Method to load everything from database
    public static void loadAll(String path){
        loadRawShipment( path + "/shipments");
        loadAccount(path + "/accounts");
        loadCourier(path + "/couriers");
        loadParcel(path + "/parcels");
        loadSetting(path + "/setting");
        ShipmentSyncing();
    }

    // Method to save everything to database
    public static boolean saveAll(String path){
        boolean res1 = saveShipmentToDatabase(path + "/shipments");
        boolean res2 = saveAccountToDatabase(path + "/accounts");
        boolean res3 = saveCourierToDatabase(path + "/couriers");
        boolean res4 = saveParcelToDatabase(path + "/parcels");
        boolean res5 = saveSettingToDatabase(path + "/setting");
        return (res1 && res2 && res3 && res4 && res5);
    }

    /*
     * ========================
     * === SECTION: LOADERS ===
     * ========================
     */
    // Method to load raw shipment from database
    public static void loadRawShipment(String path) {
        try {
            rawShipmentRepository = adapter.importShipments(path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load shipment: ", e);
        }
    }

    // Method to load account from database
    public static void loadAccount(String path) {
        try {
            accountRepository = adapter.importAccounts(path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load account: ", e);
        }
    }

    // Method to load parcel from database
    public static void loadParcel(String path) {
        try {
            parcelRepository = adapter.importParcels(path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load parcel: ", e);
        }
    }

    // Method to load courier from database
    public static void loadCourier(String path) {
        try {
            courierRepository = adapter.importCouriers(path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load courier: ", e);
        }
    }

    // Method to load setting from database
    public static void loadSetting(String path) {
        try {
            setting = adapter.importSetting(path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load courier: ", e);
        }
    }

    // Method to load actual Shipment by syncing with Parcel and Courier
    public static void ShipmentSyncing(){
        Repository<Integer, Shipment> result = new Repository<>();

        for (ShipmentRaw sr : rawShipmentRepository.getAllAsList()){
            Shipment entry;

            // Make Shipment Object
            if (sr.getTaxCode() != null || sr.getTaxDocument() != null){
                entry = new InternationalShipment(sr.getShipmentID(), sr.getReceiptNumber(), sr.getOrigin(), sr.getDestination(), sr.getStatus(), sr.getCreationDate(), sr.getUpdateDate(),
                                                                        sr.getSenderName(), sr.getSenderPhoneNumber(), sr.getReceiverName(), sr.getReceiverPhoneNumber(), new CustomsInformation(sr.getTaxCode(), sr.getTaxDocument()));
                entry.setLogEntries(sr.getLogEntries());
            } else {
                entry = new DomesticShipment(sr.getShipmentID(), sr.getReceiptNumber(), sr.getOrigin(), sr.getDestination(), sr.getStatus(), sr.getCreationDate(), sr.getUpdateDate(),
                                            sr.getSenderName(), sr.getSenderPhoneNumber(), sr.getReceiverName(), sr.getReceiverPhoneNumber());
                entry.setLogEntries(sr.getLogEntries());
            }

            // Get Shipment Courier
            if (sr.getCourier() != null){
                entry.setCourier(courierRepository.findById(sr.getCourier()));
            }

            // Get Parcels
            for (Integer par : sr.getParcels()){
                entry.addParcelToList(parcelRepository.findById(par));
            }

            result.upsert(entry);
        }

        shipmentRepository = result;
    }

    /*
     * ======================
     * === SECTION: SAVES ===
     * ======================
     */
    // Method to save shipments to database
    public static boolean saveShipmentToDatabase(String path){
        try {
            return adapter.saveShipments(shipmentRepository, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save shipments: " + e);
        }
    }

    // Method to save accounts to database
    public static boolean saveAccountToDatabase(String path){
        try {
            return adapter.saveAccounts(accountRepository, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save account: " + e);
        }
    }

    // Method to save parcels to database
    public static boolean saveParcelToDatabase(String path){
        try {
            return adapter.saveParcels(parcelRepository, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save parcels: " + e);
        }
    }

    // Method to save couriers to database
    public static boolean saveCourierToDatabase(String path){
        try {
            return adapter.saveCouriers(courierRepository, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save couriers: " + e);
        }
    }

    // Method to save setting to database
    public static boolean saveSettingToDatabase(String path){
        try {
            return adapter.saveSetting(setting, path);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save setting: " + e);
        }
    }
}


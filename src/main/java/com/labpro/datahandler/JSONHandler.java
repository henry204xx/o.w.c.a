package com.labpro.datahandler;
import com.labpro.controller.components.*;
import com.labpro.controller.components.Date;
import com.labpro.enumeration.*;
import com.labpro.controller.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.time.LocalDateTime;
import java.util.*;

import com.labpro.interfaces.adapter.DataManagerAdapter;
import org.json.*;
import java.nio.file.*;
import java.io.*;

import static com.labpro.controller.components.TimeFormatter.DATE_TIME_FORMATTER;

public class JSONHandler implements DataManagerAdapter {
    public Repository<String, Account> importAccounts(String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        Repository<String, Account> repo = new Repository<>();

        try {
            // Read the JSON file content
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));

            // Parse the JSON array
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                String username = obj.getString("username");
                String password = obj.getString("password");
                String profilePicture = obj.getString("profilePicture");
                String typeStr = obj.getString("accountType");

                // Case-insensitive enum parsing
                AccountType accountType = null;
                for (AccountType type : AccountType.values()) {
                    if (type.name().equalsIgnoreCase(typeStr)) {
                        accountType = type;
                        break;
                    }
                }

                if (accountType == null) {
                    throw new IllegalArgumentException("Invalid accountType: " + typeStr);
                }

                Account account = new Account(username, password, profilePicture, accountType);
                repo.upsert(account);
            }

        } catch (Exception e) {
            System.out.println("Exception in account parsing: " + e.getMessage());
        }

        return repo;
    }

    public Repository<Integer, ShipmentRaw> importShipments(String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        Repository<Integer, ShipmentRaw> repo = new Repository<>();

        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                Integer shipmentID = obj.getInt("shipmentID");
                String receiptNumber = obj.getString("receiptNumber");

                JSONObject originObj = obj.getJSONObject("origin");
                Address origin = new Address(
                        originObj.getString("country"),
                        originObj.getString("postalCode"),
                        originObj.getString("city"),
                        originObj.getString("street")
                );

                JSONObject destinationObj = obj.getJSONObject("destination");
                Address destination = new Address(
                        destinationObj.getString("country"),
                        destinationObj.getString("postalCode"),
                        destinationObj.getString("city"),
                        destinationObj.getString("street")
                );

                ShipmentStatus status = ShipmentStatus.valueOf(obj.getString("status"));

                LocalDateTime creationDate = TimeFormatter.DEFAULT_TIME;
                LocalDateTime updateDate = TimeFormatter.DEFAULT_TIME;
                try {
                    String creationStr = obj.getString("creationDate");
                    creationDate = LocalDateTime.parse(creationStr, DATE_TIME_FORMATTER);
                } catch (Exception ignored) {}

                try {
                    String updateStr = obj.getString("updateDate");
                    updateDate = LocalDateTime.parse(updateStr, DATE_TIME_FORMATTER);
                } catch (Exception ignored) {}

                String senderName = obj.getString("senderName");
                String senderPhoneNumber = obj.getString("senderPhoneNumber");
                String receiverName = obj.getString("receiverName");
                String receiverPhoneNumber = obj.getString("receiverPhoneNumber");

                JSONArray parcelsArray = obj.optJSONArray("parcels");
                List<Integer> parcels = new ArrayList<>();
                if (parcelsArray != null) {
                    for (int j = 0; j < parcelsArray.length(); j++) {
                        parcels.add(parcelsArray.getInt(j));
                    }
                }

                String courier = obj.optString("courier", null);
                JSONObject customsObj = obj.optJSONObject("customsInformation");
                String taxCode = null;
                String taxDocument = null;

                if (customsObj != null) {
                    taxCode = customsObj.optString("taxCode", null);
                    taxDocument = customsObj.optString("taxDocument", null);
                }

                JSONArray logsArray = obj.optJSONArray("logEntries");
                List<ShipmentLogEntry> logEntries = new ArrayList<>();
                if (logsArray != null) {
                    for (int j = 0; j < logsArray.length(); j++) {
                        JSONObject logObj = logsArray.getJSONObject(j);
                        LocalDateTime time = TimeFormatter.DEFAULT_TIME;
                        try {
                            String timeStr = logObj.getString("time");
                            time = LocalDateTime.parse(timeStr, DATE_TIME_FORMATTER);
                        } catch (Exception ignored) {}

                        ShipmentStatus entryStatus = ShipmentStatus.valueOf(logObj.getString("entryStatus"));
                        String message = logObj.optString("message", "No message");

                        logEntries.add(new ShipmentLogEntry(time, entryStatus, message));
                    }
                }

                ShipmentRaw shipment = new ShipmentRaw(
                        shipmentID, receiptNumber, origin, destination, status,
                        creationDate, updateDate,
                        senderName, senderPhoneNumber,
                        receiverName, receiverPhoneNumber,
                        parcels, courier, taxCode, taxDocument
                );
                shipment.setLogEntries(logEntries);

                repo.upsert(shipment);
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Failed to parse shipment data: " + e.getMessage());
        }

        return repo;
    }

    public Repository<Integer, Parcel> importParcels(String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        Repository<Integer, Parcel> repo = new Repository<>();

        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                Integer parcelID = obj.getInt("parcelID");

                JSONObject dimObj = obj.getJSONObject("dimension");
                Dimension dimension = new Dimension(
                        dimObj.getInt("length"),
                        dimObj.getInt("width"),
                        dimObj.getInt("height")
                );

                Integer weight = obj.getInt("weight");
                String itemType = obj.getString("itemType");
                ParcelStatus status = ParcelStatus.valueOf(obj.getString("status"));

                Parcel parcel = new Parcel();
                parcel.setParcelID(parcelID);
                parcel.setDimension(dimension);
                parcel.setWeight(weight);
                parcel.setItemType(itemType);
                parcel.setParcelStatus(status);

                repo.upsert(parcel);
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Failed to parse parcel data: " + e.getMessage());
        }

        return repo;
    }

    public Repository<String, Courier> importCouriers(String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        Repository<String, Courier> repo = new Repository<>();

        try {
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));
            JSONArray array = new JSONArray(content);

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);

                String username = obj.getString("username");
                String fullName = obj.getString("fullName");

                JSONObject birthDateObj = obj.getJSONObject("birthDate");
                Date birthDate = new Date(
                        birthDateObj.getInt("day"),
                        birthDateObj.getInt("month"),
                        birthDateObj.getInt("year")
                );

                Gender gender = Gender.valueOf(obj.getString("gender"));

                String photo = obj.optString("photo", "");  // Optional field with default
                boolean isActive = obj.getBoolean("isActive");

                JSONObject joinDateObj = obj.getJSONObject("joinDate");
                Date joinDate = new Date(
                        joinDateObj.getInt("day"),
                        joinDateObj.getInt("month"),
                        joinDateObj.getInt("year")
                );

                Courier courier = new Courier();
                courier.setUsername(username);
                courier.setFullName(fullName);
                courier.setBirthDate(birthDate);
                courier.setGender(gender);
                courier.setPhoto(photo);
                courier.setActive(isActive);
                courier.setJoinDate(joinDate);

                repo.upsert(courier);
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Failed to parse courier data: " + e.getMessage());
        }

        return repo;
    }

    public Setting importSetting(String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        try {
            // Read the JSON file content
            String content = new String(Files.readAllBytes(Paths.get(jsonPath)));

            // Parse the JSON object
            JSONObject obj = new JSONObject(content);

            String dataPath = obj.getString("dataPath");
            String fileFormat = obj.getString("fileFormat");
            String theme = obj.getString("theme");
            int autoSaveInterval = obj.getInt("autoSaveInterval");

            // Read plugins as a List<String>
            JSONArray pluginArray = obj.getJSONArray("plugins");
            List<String> plugins = new ArrayList<>();
            for (int i = 0; i < pluginArray.length(); i++) {
                plugins.add(pluginArray.getString(i));
            }

            return new Setting(dataPath, fileFormat, plugins, autoSaveInterval, theme);

        } catch (Exception e) {
            System.out.println("Exception in setting parsing: " + e.getMessage());
            return null;
        }
    }

    public boolean saveAccounts(Repository<String, Account> rep, String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        List<Map<String, Object>> accountsData = new ArrayList<>();

        for (Account account : rep.getAllAsList()) {
            Map<String, Object> orderedMap = new LinkedHashMap<>();
            orderedMap.put("username", account.getUsername());
            orderedMap.put("password", account.getPassword());
            orderedMap.put("profilePicture", account.getProfilePicture());
            orderedMap.put("accountType", account.getAccountType().name());

            accountsData.add(orderedMap);
        }

        try (FileWriter writer = new FileWriter(Paths.get(jsonPath).toFile())) {
            mapper.writeValue(writer, accountsData);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing accounts JSON: " + e.getMessage());
            return false;
        }
    }

    public boolean saveShipments(Repository<Integer, Shipment> rep, String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        List<Map<String, Object>> shipmentsData = new ArrayList<>();

        for (Shipment s : rep.getAllAsList()) {
            Map<String, Object> shipmentMap = new LinkedHashMap<>();
            shipmentMap.put("shipmentID", s.getShipmentID());
            shipmentMap.put("receiptNumber", s.getReceiptNumber());

            shipmentMap.put("origin", mapAddress(s.getOrigin()));
            shipmentMap.put("destination", mapAddress(s.getDestination()));
            shipmentMap.put("status", s.getStatus().name());
            shipmentMap.put("creationDate", s.getCreationDate().format(DATE_TIME_FORMATTER));
            shipmentMap.put("updateDate", s.getUpdateDate().format(DATE_TIME_FORMATTER));
            shipmentMap.put("senderName", s.getSenderName());
            shipmentMap.put("senderPhoneNumber", s.getSenderPhoneNumber());
            shipmentMap.put("receiverName", s.getReceiverName());
            shipmentMap.put("receiverPhoneNumber", s.getReceiverPhoneNumber());

            List<Integer> parcelIds = new ArrayList<>();
            if (s.getParcels() != null) {
                for (Parcel p : s.getParcels()) {
                    parcelIds.add(p.getParcelID());
                }
            }
            shipmentMap.put("parcels", parcelIds);

            shipmentMap.put("courier", s.getCourier() != null ? s.getCourier().getUsername() : null);

            if (s instanceof InternationalShipment international) {
                CustomsInformation customs = international.getCustomsInformation();
                if (customs != null) {
                    Map<String, Object> customsMap = new LinkedHashMap<>();
                    customsMap.put("taxCode", customs.getTaxCode());
                    customsMap.put("taxDocument", customs.getTaxDocument());
                    shipmentMap.put("customsInformation", customsMap);
                } else {
                    shipmentMap.put("customsInformation", null);
                }
            } else {
                shipmentMap.put("customsInformation", null);
            }

            List<Map<String, Object>> logs = new ArrayList<>();
            if (s.getLogEntries() != null) {
                for (ShipmentLogEntry entry : s.getLogEntries()) {
                    Map<String, Object> logMap = new LinkedHashMap<>();
                    logMap.put("time", entry.getTime().format(DATE_TIME_FORMATTER));
                    logMap.put("entryStatus", entry.getEntryStatus().name());
                    logMap.put("message", entry.getMessage());
                    logs.add(logMap);
                }
            }
            shipmentMap.put("logEntries", logs);

            shipmentsData.add(shipmentMap);
        }

        try (FileWriter writer = new FileWriter(Paths.get(jsonPath).toFile())) {
            mapper.writeValue(writer, shipmentsData);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing shipments JSON: " + e.getMessage());
            return false;
        }
    }

    public boolean saveParcels(Repository<Integer, Parcel> rep, String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        List<Map<String, Object>> parcelsData = new ArrayList<>();

        for (Parcel p : rep.getAllAsList()) {
            Map<String, Object> parcelMap = new LinkedHashMap<>();
            parcelMap.put("parcelID", p.getParcelID());
            parcelMap.put("dimension", mapDimension(p.getDimension()));
            parcelMap.put("weight", p.getWeight());
            parcelMap.put("itemType", p.getItemType());
            parcelMap.put("status", p.getParcelStatus().name());
            parcelsData.add(parcelMap);
        }

        try (FileWriter writer = new FileWriter(Paths.get(jsonPath).toFile())) {
            mapper.writeValue(writer, parcelsData);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing parcels JSON: " + e.getMessage());
            return false;
        }
    }

    public boolean saveCouriers(Repository<String, Courier> rep, String jsonPath) {
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        List<Map<String, Object>> couriersData = new ArrayList<>();

        for (Courier c : rep.getAllAsList()) {
            Map<String, Object> courierMap = new LinkedHashMap<>();
            courierMap.put("username", c.getUsername());
            courierMap.put("fullName", c.getFullName());
            courierMap.put("birthDate", mapDate(c.getBirthDate()));
            courierMap.put("gender", c.getGender().name());
            courierMap.put("photo", c.getPhoto());
            courierMap.put("isActive", c.isActive());
            courierMap.put("joinDate", mapDate(c.getJoinDate()));
            couriersData.add(courierMap);
        }

        try (FileWriter writer = new FileWriter(Paths.get(jsonPath).toFile())) {
            mapper.writeValue(writer, couriersData);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing couriers JSON: " + e.getMessage());
            return false;
        }
    }

    public boolean saveSetting(Setting setting, String jsonPath){
        if (!jsonPath.endsWith(".json")) {
            jsonPath += ".json";
        }

        ObjectMapper mapper = new ObjectMapper();
        mapper.enable(SerializationFeature.INDENT_OUTPUT);

        Map<String, Object> settingData = new LinkedHashMap<>();
        settingData.put("dataPath", setting.getDataPath());
        settingData.put("fileFormat", setting.getFileFormat());
        settingData.put("plugins", setting.getPlugins());
        settingData.put("autoSaveInterval", setting.getAutoSaveInterval());
        settingData.put("theme", setting.getTheme());

        try (FileWriter writer = new FileWriter(Paths.get(jsonPath).toFile())) {
            mapper.writeValue(writer, settingData);
            return true;
        } catch (IOException e) {
            System.err.println("Error writing setting JSON: " + e.getMessage());
            return false;
        }
    }

    private static Map<String, Object> mapAddress(Address address) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("country", address.getCountry());
        map.put("postalCode", address.getPostalCode());
        map.put("city", address.getCity());
        map.put("street", address.getStreet());
        return map;
    }

    private static Map<String, Object> mapDate(Date date) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("day", date.getDay());
        map.put("month", date.getMonth());
        map.put("year", date.getYear());
        return map;
    }

    private static Map<String, Object> mapDimension(Dimension d) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("length", d.getLength());
        map.put("width", d.getWidth());
        map.put("height", d.getHeight());
        return map;
    }
}

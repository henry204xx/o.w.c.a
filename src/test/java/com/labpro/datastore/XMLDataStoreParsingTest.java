package com.labpro.datastore;

import com.labpro.controller.*;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.datahandler.DataStore;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDateTime;
import java.util.List;

public class XMLDataStoreParsingTest {
    @Test
    public void testParseToDataStore() {
        System.out.println("=== DATA STORE PARSE XML TEST ===");
        DataStore.configureAdapter("xml");
        // Parse Using XML
        DataStore.loadAll("testdata");

        // === Accounts ===
        System.out.println("===== Accounts =====");
        List<Account> accounts = DataStore.accountRepository.getAllAsList();
        for (Account a : accounts) {
            a.print();
            System.out.println();
        }
        assertEquals(3, accounts.size());

        Account a1 = DataStore.accountRepository.findById("admin01");
        assertEquals("admin01", a1.getUsername());
        assertEquals("vhfxuh123", a1.getPassword());
        assertEquals("admin01.png", a1.getProfilePicture());
        assertEquals("Admin", a1.getAccountType().name());

        Account a2 = DataStore.accountRepository.findById("Snowyy46");
        assertEquals("Snowyy46", a2.getUsername());
        assertEquals("Courier", a2.getAccountType().name());

        Account a3 = DataStore.accountRepository.findById("Kirakuin");
        assertEquals("Kirakuin", a3.getUsername());

        // === Couriers ===
        System.out.println("===== Couriers =====");
        List<Courier> couriers = DataStore.courierRepository.getAllAsList();
        for (Courier c : couriers) {
            c.print();
            System.out.println();
        }
        assertEquals(2, couriers.size());

        Courier c1 = DataStore.courierRepository.findById("Snowyy46");
        assertEquals("Rafi Izan Dermawan", c1.getFullName());

        Courier c2 = DataStore.courierRepository.findById("Kirakuin");
        assertFalse(c2.isActive());

        // === Parcels ===
        System.out.println("===== Parcels =====");
        List<Parcel> parcels = DataStore.parcelRepository.getAllAsList();
        for (Parcel p : parcels) {
            p.print();
            System.out.println();
        }
        assertEquals(3, parcels.size());

        Parcel p101 = DataStore.parcelRepository.findById(101);
        assertEquals("Books", p101.getItemType());
        assertEquals("Registered", p101.getParcelStatus().name());

        // === ShipmentRaw ===
        System.out.println("===== ShipmentRaw =====");
        List<ShipmentRaw> rawShipments = DataStore.rawShipmentRepository.getAllAsList();
        for (ShipmentRaw sr : rawShipments) {
            sr.printComplete();
            System.out.println();
        }
        assertEquals(2, rawShipments.size());

        ShipmentRaw sraw1 = DataStore.rawShipmentRepository.findById(1);
        assertEquals("P1234567899876", sraw1.getReceiptNumber());
        assertEquals("Alice", sraw1.getSenderName());
        assertEquals("Bob", sraw1.getReceiverName());
        assertEquals("Processing", sraw1.getStatus().name());
        assertEquals(2, sraw1.getParcels().size());

        // === Synced Shipments ===
        System.out.println("===== Synced Shipments =====");
        List<Shipment> syncedShipments = DataStore.shipmentRepository.getAllAsList();
        for (Shipment s : syncedShipments) {
            s.print();
            System.out.println();
        }
        assertEquals(2, syncedShipments.size());

        InternationalShipment synced2 = (InternationalShipment) DataStore.shipmentRepository.findById(2);
        assertEquals("P9876543211234", synced2.getReceiptNumber());
        assertEquals("Charlie", synced2.getSenderName());
        assertEquals("Diana", synced2.getReceiverName());
        assertEquals("Kirakuin", synced2.getCourier().getUsername());
        assertEquals("423084208829", synced2.getCustomsInformation().getTaxCode());

        List<ShipmentLogEntry> logs = synced2.getLogEntries();
        assertEquals(3, logs.size());
        assertEquals(LocalDateTime.of(2024, 12, 29, 0, 0, 0), logs.get(0).getTime());
        assertEquals("Processing", logs.get(0).getEntryStatus().name());
    }
}

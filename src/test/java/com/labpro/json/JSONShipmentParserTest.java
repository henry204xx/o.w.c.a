package com.labpro.json;

import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.controller.ShipmentRaw;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDateTime;
import java.util.List;

public class JSONShipmentParserTest {
    @Test
    public void testParseShipment() {
        System.out.println("=== JSON SHIPMENT PARSE TEST ===");
        JSONHandler handler = new JSONHandler();
        Repository<Integer, ShipmentRaw> repo = handler.importShipments("testdata/shipments.json");

        System.out.println("===== Shipments Loaded =====");
        int i = 0;
        for (ShipmentRaw sr : repo.getAllAsList()) {
            System.out.println("SHIPMENT " + ++i);
            sr.printComplete();
            System.out.println();
        }

        System.out.println(i + " SHIPMENTS SUCCESSFULLY PRINTED");

        // === ASSERTIONS ===
        assertEquals(2, repo.getAllAsList().size());

        // Shipment 1
        ShipmentRaw s1 = repo.findById(1);
        assertEquals(1, s1.getShipmentID());
        assertEquals("P1234567899876", s1.getReceiptNumber());

        assertEquals("Indonesia", s1.getOrigin().getCountry());
        assertEquals("10110", s1.getOrigin().getPostalCode());
        assertEquals("Jakarta", s1.getOrigin().getCity());
        assertEquals("Jl. Merdeka No.1", s1.getOrigin().getStreet());

        assertEquals("Indonesia", s1.getDestination().getCountry());
        assertEquals("40222", s1.getDestination().getPostalCode());
        assertEquals("Bandung", s1.getDestination().getCity());
        assertEquals("Jl. Asia Afrika No.10", s1.getDestination().getStreet());

        assertEquals("Processing", s1.getStatus().name());

        assertEquals("Alice", s1.getSenderName());
        assertEquals("081234567890", s1.getSenderPhoneNumber());
        assertEquals("Bob", s1.getReceiverName());
        assertEquals("089876543210", s1.getReceiverPhoneNumber());

        assertEquals("Snowyy46", s1.getCourier());
        assertNull(s1.getTaxCode());
        assertNull(s1.getTaxDocument());

        List<Integer> parcels1 = s1.getParcels();
        assertTrue(parcels1.contains(101));
        assertTrue(parcels1.contains(102));

        List<ShipmentLogEntry> logs1 = s1.getLogEntries();
        assertEquals(1, logs1.size());
        ShipmentLogEntry l1 = logs1.get(0);
        assertEquals(LocalDateTime.of(2025, 5, 29, 0, 0, 0), l1.getTime());
        assertEquals("Processing", l1.getEntryStatus().name());
        assertEquals("Paperwork processing", l1.getMessage());

        // Shipment 2
        ShipmentRaw s2 = repo.findById(2);
        assertEquals(2, s2.getShipmentID());
        assertEquals("P9876543211234", s2.getReceiptNumber());

        assertEquals("Indonesia", s2.getOrigin().getCountry());
        assertEquals("12345", s2.getOrigin().getPostalCode());
        assertEquals("Surabaya", s2.getOrigin().getCity());
        assertEquals("Jl. Pahlawan No.5", s2.getOrigin().getStreet());

        assertEquals("Japan", s2.getDestination().getCountry());
        assertEquals("54321", s2.getDestination().getPostalCode());
        assertEquals("Tokyo", s2.getDestination().getCity());
        assertEquals("St. Jean 123", s2.getDestination().getStreet());

        assertEquals("AwaitingCourier", s2.getStatus().name());

        assertEquals("Charlie", s2.getSenderName());
        assertEquals("081298765432", s2.getSenderPhoneNumber());
        assertEquals("Diana", s2.getReceiverName());
        assertEquals("082212345678", s2.getReceiverPhoneNumber());

        assertEquals("Kirakuin", s2.getCourier());
        assertEquals("423084208829", s2.getTaxCode());
        assertEquals("sus.pdf", s2.getTaxDocument());

        List<Integer> parcels2 = s2.getParcels();
        assertTrue(parcels2.contains(201));
        assertEquals(1, parcels2.size());

        List<ShipmentLogEntry> logs2 = s2.getLogEntries();
        assertEquals(3, logs2.size());

        assertEquals(LocalDateTime.of(2024, 12, 29, 0, 0, 0), logs2.get(0).getTime());
        assertEquals("Processing", logs2.get(0).getEntryStatus().name());
        assertEquals("International paperwork completed", logs2.get(0).getMessage());

        assertEquals(LocalDateTime.of(2024, 12, 31, 0, 0, 0), logs2.get(1).getTime());
        assertEquals("BeingSent", logs2.get(1).getEntryStatus().name());
        assertEquals("Shipped to destination country", logs2.get(1).getMessage());

        assertEquals(LocalDateTime.of(2024, 1, 1, 0, 0, 0), logs2.get(2).getTime());
        assertEquals("ArrivedToDestination", logs2.get(2).getEntryStatus().name());
        assertEquals("Delivered to recipient", logs2.get(2).getMessage());
    }
}

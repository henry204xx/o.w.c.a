//package com.labpro.Shipment;
//
//import com.labpro.controller.*;
//import com.labpro.controller.components.*;
//import com.labpro.enumeration.*;
//import com.labpro.controller.components.*;
//import java.util.ArrayList;
//import java.util.List;
//
//import java.time.LocalDateTime;
//
//public class ShipmentManagementTest {
//    public static void main(String[] args) {
//        ShipmentManagement manager = new ShipmentManagement();
//
//        Courier courier2 = new Courier();
//        // Test: Create Domestic Shipment
//        Shipment domestic = new DomesticShipment(
//                1,
//                "RCPT123",
//                new Address("City A", "Pos A", "ZipA", "StreetA"),
//                new Address("City B", "Street B", "ZipB", "StreetB"),
//                ShipmentStatus.WaitingConfirmation,
//                LocalDateTime.now(),
//                LocalDateTime.now(),
//                "Alice", "1234567890",
//                "Bob", "0987654321"
//        );
//
//        domestic.setCourier(courier2);
//        ShipmentLogEntry logEntry = new ShipmentLogEntry();
//        List<ShipmentLogEntry> logEntries = new ArrayList<>();
//        logEntries.add(logEntry);
//        domestic.setLogEntries(logEntries);
//
//        manager.addShipment(domestic);
//        System.out.println("Added Domestic Shipment:");
//        domestic.printComplete();
//
//
//        Courier courier1 = new Courier();
//        // Test: Create International Shipment
//        Shipment international = new InternationalShipment(
//                2,
//                "RCPT456",
//                new Address("City C", "Street C", "ZipC", "StreetC"),
//                new Address("City D", "Street D", "ZipD", "StreetD"),
//                ShipmentStatus.AwaitingCourier,
//                LocalDateTime.now(),
//                LocalDateTime.now(),
//                "Carlos", "111222333",
//                "Diana", "444555666",
//                new CustomsInformation("TAX123", "tax_doc.pdf")
//        );
//        international.setCourier(courier1);
//
//        ShipmentLogEntry logEntry1 = new ShipmentLogEntry();
//        List<ShipmentLogEntry> logEntries1 = new ArrayList<>();
//        logEntries1.add(logEntry1);
//        international.setLogEntries(logEntries1);
//
//        manager.addShipment(international);
//        System.out.println("\nAdded International Shipment:");
//        international.printComplete();
//
//        // Test: Get All Shipments
//        System.out.println("\n--- All Shipments ---");
//        for (Shipment s : manager.getShipments()) {
//            s.printComplete();
//        }
//
//
//        manager.deleteShipment(international);
//        System.out.println("\n--- All Shipments after deletion ---");
//        for (Shipment s : manager.getShipments()) {
//            s.printComplete();
//        }
//
//    }
//}

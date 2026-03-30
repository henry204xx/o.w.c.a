package com.labpro.controller;

import com.labpro.controller.components.Address;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.enumeration.*;
import com.labpro.interfaces.Identifiable;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import static com.labpro.controller.components.TimeFormatter.DATE_TIME_FORMATTER;
import static com.labpro.controller.components.TimeFormatter.DEFAULT_TIME;

// ONLY USED FOR PARSING DATA
// DO NOT USE FOR CONTROLLER
public class ShipmentRaw implements Identifiable<Integer> {
        private Integer shipmentID;
        private String receiptNumber;
        private Address origin;
        private Address destination;
        private ShipmentStatus status;
        private LocalDateTime creationDate;
        private LocalDateTime updateDate;
        private String senderName;
        private String senderPhoneNumber;
        private String receiverName;
        private String receiverPhoneNumber;
        private List<Integer> parcels;
        private String courier;
        private String taxCode;
        private String taxDocument;
        private List<ShipmentLogEntry> logEntries;

        // Default constructor
        public ShipmentRaw() {
                shipmentID = -1;
                receiptNumber = "No receipt number";
                origin = new Address();
                destination = new Address();
                status = ShipmentStatus.WaitingConfirmation;
                creationDate = DEFAULT_TIME;
                updateDate = DEFAULT_TIME;
                senderName = "No sender name";
                senderPhoneNumber = "42069";
                receiverName = "No receiver name";
                receiverPhoneNumber = "69420";
                parcels = new ArrayList<>();
                courier = null;
                taxCode = null;
                taxDocument = null;
                logEntries = new ArrayList<>();
        }

        // Parameterized constructor
        public ShipmentRaw(Integer id, String rn,  Address ori, Address dest, ShipmentStatus s, LocalDateTime cdate, LocalDateTime udate,
                           String sname, String sphone, String rname, String rphone,
                           List<Integer> parcels, String courier, String tc, String td) {
                this.shipmentID = id;
                this.receiptNumber = rn;
                this.origin = ori;
                this.destination = dest;
                this.status = s;
                this.creationDate = cdate;
                this.updateDate = udate;
                this.senderName = sname;
                this.senderPhoneNumber = sphone;
                this.receiverName = rname;
                this.receiverPhoneNumber = rphone;
                this.parcels = parcels;
                this.courier = courier;
                this.taxCode = tc;
                this.taxDocument = td;
        }

        // Getters
        public Integer getShipmentID() { return shipmentID; }
        public Integer getPrimaryKey(){ return getShipmentID(); }
        public String getReceiptNumber() { return receiptNumber; }
        public Address getOrigin() { return origin; }
        public Address getDestination() { return destination; }
        public ShipmentStatus getStatus() { return status; }
        public LocalDateTime getCreationDate() { return creationDate; }
        public LocalDateTime getUpdateDate() { return updateDate; }
        public String getSenderName() { return senderName; }
        public String getSenderPhoneNumber() { return senderPhoneNumber; }
        public String getReceiverName() { return receiverName; }
        public String getReceiverPhoneNumber() { return receiverPhoneNumber; }
        public List<Integer> getParcels() { return parcels; }
        public String getCourier() { return courier; }
        public String getTaxCode() { return taxCode; }
        public String getTaxDocument() { return taxDocument; }
        public List<ShipmentLogEntry> getLogEntries() { return logEntries; }

        // Setters
        public void setShipmentID(Integer shipmentID) { this.shipmentID = shipmentID; }
        public void setReceiptNumber(String receiptNumber) { this.receiptNumber = receiptNumber; }
        public void setOrigin(Address origin) { this.origin = origin; }
        public void setDestination(Address destination) { this.destination = destination; }
        public void setStatus(ShipmentStatus status) { this.status = status; }
        public void setCreationDate(LocalDateTime creationDate) { this.creationDate = creationDate; }
        public void setUpdateDate(LocalDateTime updateDate) { this.updateDate = updateDate; }
        public void setSenderName(String senderName) { this.senderName = senderName; }
        public void setSenderPhoneNumber(String senderPhoneNumber) { this.senderPhoneNumber = senderPhoneNumber; }
        public void setReceiverName(String receiverName) { this.receiverName = receiverName; }
        public void setReceiverPhoneNumber(String receiverPhoneNumber) { this.receiverPhoneNumber = receiverPhoneNumber; }
        public void setParcels(List<Integer> parcels) { this.parcels = parcels; }
        public void setCourier(String courier) { this.courier = courier; }
        public void setTaxCode(String tc) { taxCode = tc; }
        public void setTaxDocument(String td) { taxDocument = td; }
        public void setLogEntries(List<ShipmentLogEntry> sle){ logEntries = sle; }

        // Print
        public void print(){
                System.out.println("=== Shipment ===");
                System.out.println("Shipment ID: " + shipmentID);
                System.out.println("Receipt number: " + receiptNumber);
                System.out.println("Origin: ");
                origin.print();
                System.out.println("Destination: ");
                destination.print();
                System.out.println("Shipment Status: " + status);
                System.out.println("Creation Date: " + creationDate.format(DATE_TIME_FORMATTER));
                System.out.println("Update Date: " + updateDate.format(DATE_TIME_FORMATTER));
                System.out.println("Sender Name: " + senderName);
                System.out.println("Sender Phone: " + senderPhoneNumber);
                System.out.println("Receiver Name: " + receiverName);
                System.out.println("Receiver Phone: " + receiverPhoneNumber);
                System.out.println("Courier: " + courier);
                System.out.println("Tax Code: " + taxCode);
                System.out.println("Tax Document: " + taxDocument);
                System.out.println("Parcels: [" + parcels.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(", ")) + "]");
        }

        public void printComplete(){
                this.print();
                System.out.println("-- Log Entries --");
                int i = 0;
                for (ShipmentLogEntry le : logEntries){
                        System.out.print("Entry " + ++i + ": ");
                        le.print();
                }
        }

        public boolean isDefault() {
                return shipmentID == -1 &&
                        "No receipt number".equals(receiptNumber) &&
                        origin != null && origin.isDefault() &&
                        destination != null && destination.isDefault() &&
                        status == ShipmentStatus.WaitingConfirmation &&
                        creationDate.equals(DEFAULT_TIME) &&
                        updateDate.equals(DEFAULT_TIME) &&
                        "No sender name".equals(senderName) &&
                        "42069".equals(senderPhoneNumber) &&
                        "No receiver name".equals(receiverName) &&
                        "69420".equals(receiverPhoneNumber) &&
                        (parcels == null || parcels.isEmpty()) &&
                        courier == null &&
                        taxCode == null &&
                        taxDocument == null &&
                        (logEntries == null || logEntries.isEmpty());
        }
}

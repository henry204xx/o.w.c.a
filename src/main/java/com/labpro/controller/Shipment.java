package com.labpro.controller;

import java.time.LocalDateTime;
import java.util.*;

import com.labpro.controller.components.Address;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.enumeration.*;
import com.labpro.interfaces.*;
import static com.labpro.controller.components.TimeFormatter.*;

// Abstract Class for Shipments
public abstract class Shipment implements Identifiable<Integer> {
    protected Integer shipmentID;
    protected String receiptNumber;
    protected Address origin;
    protected Address destination;
    protected ShipmentStatus status;
    protected LocalDateTime creationDate;
    protected LocalDateTime updateDate;
    protected String senderName;
    protected String senderPhoneNumber;
    protected String receiverName;
    protected String receiverPhoneNumber;
    protected List<Parcel> parcels;
    protected Courier courier = null;
    protected List<ShipmentLogEntry> logEntries;

    public Shipment(){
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
        parcels = new ArrayList<Parcel>();
        courier = null;
        logEntries = new ArrayList<ShipmentLogEntry>();
    }

    public Shipment(Integer id, String rn, Address ori, Address dest, ShipmentStatus s, LocalDateTime cdate, LocalDateTime udate, String sname, String sphone, String rname, String rphone){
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
        this.parcels = new ArrayList<Parcel>();
        this.courier = null;
        this.logEntries = new ArrayList<ShipmentLogEntry>();
    }

    // Getters
    public Integer getShipmentID() { return shipmentID; }
    public Integer getPrimaryKey() { return getShipmentID(); }
    public String getReceiptNumber() { return receiptNumber; }
    public Address getOrigin() { return origin; }
    public Address getDestination() { return destination; }
    public ShipmentStatus getStatus() { return status; }
    public LocalDateTime getCreationDate() { return creationDate; }
    public LocalDateTime getUpdateDate() { return updateDate; }
    public String getSenderName() { return senderName;}
    public String getSenderPhoneNumber() { return senderPhoneNumber; }
    public String getReceiverName() { return receiverName; }
    public String getReceiverPhoneNumber() { return receiverPhoneNumber; }
    public List<Parcel> getParcels() { return parcels; }
    public Courier getCourier() { return courier; }
    public List<ShipmentLogEntry> getLogEntries() { return logEntries; }

    public Integer getParcelCount() {return parcels.size();}

    // Setter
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
    public void setParcels(List<Parcel> parcels) { this.parcels = parcels; }
    public void setCourier(Courier courier) { this.courier = courier; }
    public void setLogEntries(List<ShipmentLogEntry> logEntries) { this.logEntries = logEntries; }

    // Additional helper method
    public void addParcelToList(Parcel parcel) {
        this.parcels.add(parcel);
    }
    public void addLogEntryToList(ShipmentLogEntry entry){
        this.logEntries.add(entry);
    }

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
        System.out.println("Courier: ");
        courier.print();
    }

    public void printComplete(){
        this.print();
        // Printing lists
        System.out.println("-- Parcel List --");
        int i = 0;
        for (Parcel p : parcels){
            System.out.println("Parcel " + ++i + ": ");
            p.print();
        }
        System.out.println("-- Log Entries --");
        i = 0;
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
                (logEntries == null || logEntries.isEmpty());
    }
}

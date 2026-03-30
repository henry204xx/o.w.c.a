package com.labpro.controller;

import com.labpro.controller.components.Address;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.enumeration.ShipmentStatus;

import java.time.LocalDateTime;

    public class InternationalShipment extends Shipment{
        private CustomsInformation customsInformation;

    public InternationalShipment(){
        super();
        customsInformation = new CustomsInformation();
    }

    public InternationalShipment(Integer id, String rn, Address ori, Address dest, ShipmentStatus s, LocalDateTime cdate, LocalDateTime udate, String sname, String sphone, String rname, String rphone, CustomsInformation ci){
        super(id, rn, ori, dest, s, cdate, udate, sname, sphone, rname, rphone);
        customsInformation = ci;
    }

    // Getter
    public CustomsInformation getCustomsInformation(){
        return customsInformation;
    }

    // Setter
    public void setCustomsInformation(CustomsInformation ci){
        customsInformation = ci;
    }

    // Print
    public void print(){
        super.print();
        customsInformation.print();
    }

    @Override
    public void printComplete() {
        this.print();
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

    @Override
    public boolean isDefault() {
        return super.isDefault() &&
                customsInformation != null && customsInformation.isDefault();
    }
}

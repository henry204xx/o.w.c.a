package com.labpro.controller;

import com.labpro.controller.components.Address;
import com.labpro.enumeration.ShipmentStatus;

import java.time.LocalDateTime;

//
public class DomesticShipment extends Shipment {
    public DomesticShipment(){ super(); }
    public DomesticShipment(Integer id, String rn, Address ori, Address dest, ShipmentStatus s, LocalDateTime cdate, LocalDateTime udate, String sname, String sphone, String rname, String rphone){ super(id, rn, ori, dest, s, cdate, udate, sname, sphone, rname, rphone); }
    public void print(){
        super.print();
    }
    public void printComplete() { super.printComplete(); }
}

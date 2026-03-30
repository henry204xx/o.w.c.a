package com.labpro.interfaces.saver;

import com.labpro.controller.Shipment;
import com.labpro.datahandler.Repository;

public interface ShipmentSaver {
    boolean saveShipments(Repository<Integer, Shipment> rep, String path);
}

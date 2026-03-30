package com.labpro.interfaces.importer;

import com.labpro.controller.ShipmentRaw;
import com.labpro.datahandler.Repository;

public interface ShipmentImporter {
    Repository<Integer, ShipmentRaw> importShipments(String path);
}

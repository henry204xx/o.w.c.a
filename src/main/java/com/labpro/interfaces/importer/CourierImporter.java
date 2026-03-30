package com.labpro.interfaces.importer;

import com.labpro.controller.Courier;
import com.labpro.datahandler.Repository;

public interface CourierImporter {
    Repository<String, Courier> importCouriers(String path);
}

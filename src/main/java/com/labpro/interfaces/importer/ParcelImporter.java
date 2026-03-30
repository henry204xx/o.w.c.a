package com.labpro.interfaces.importer;

import com.labpro.controller.Parcel;
import com.labpro.datahandler.Repository;

public interface ParcelImporter {
    Repository<Integer, Parcel> importParcels(String path);
}

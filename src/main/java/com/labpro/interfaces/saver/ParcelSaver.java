package com.labpro.interfaces.saver;

import com.labpro.controller.Parcel;
import com.labpro.datahandler.Repository;

public interface ParcelSaver {
    boolean saveParcels(Repository<Integer, Parcel> rep, String path);
}

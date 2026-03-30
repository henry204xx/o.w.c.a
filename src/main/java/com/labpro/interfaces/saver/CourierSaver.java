package com.labpro.interfaces.saver;

import com.labpro.controller.Courier;
import com.labpro.datahandler.Repository;

public interface CourierSaver {
    boolean saveCouriers(Repository<String, Courier> rep, String path);
}

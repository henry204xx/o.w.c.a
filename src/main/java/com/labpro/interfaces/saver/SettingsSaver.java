package com.labpro.interfaces.saver;

import com.labpro.controller.Setting;

public interface SettingsSaver {
    boolean saveSetting(Setting setting, String path);
}

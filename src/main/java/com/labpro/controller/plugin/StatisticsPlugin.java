package com.labpro.controller.plugin;

import com.labpro.interfaces.plugin.*;

public class StatisticsPlugin implements Plugin {
    @Override
    public String getName() {
        return "Statistics";
    }

    @Override
    public String getFXMLPath() {
        return "com/plugin/statistics/statistics.fxml";
    }

    @Override
    public String getControllerClass() {
        return "com.plugin.statistics.StatisticsController";
    }
}

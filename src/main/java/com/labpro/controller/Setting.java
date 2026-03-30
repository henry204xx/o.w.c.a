package com.labpro.controller;

import java.util.List;

public class Setting {
    private String dataPath;
    private String fileFormat;
    private List<String> plugins;
    private Integer autoSaveInterval;
    private String theme;

    // Constructor
    public Setting(String dataPath, String fileFormat, List<String> plugins, Integer autoSaveInterval, String theme) {
        this.dataPath = dataPath;
        this.fileFormat = fileFormat;
        this.plugins = plugins;
        this.autoSaveInterval = autoSaveInterval;
        this.theme = theme;
    }

    // Getters
    public String getDataPath(){return dataPath;}
    public String getFileFormat(){return fileFormat;}
    public List<String> getPlugins(){return plugins;}
    public Integer getAutoSaveInterval(){return autoSaveInterval;}
    public String getTheme(){return theme;}

    // Setters
    public void setDataPath(String dataPath){this.dataPath = dataPath;}
    public void setFileFormat(String fileFormat){this.fileFormat = fileFormat;}
    public void setPlugins(List<String> plugins){this.plugins = plugins;}
    public void setAutoSaveInterval(Integer autoSaveInterval){this.autoSaveInterval = autoSaveInterval;}
    public void setTheme(String theme){this.theme = theme;}

    public void addPlugin(String plugin){plugins.add(plugin);}
    public void removePlugin(String plugin){plugins.remove(plugin);}

    public void print(){
        System.out.println("===== Setting Information =====");
        System.out.println("Data Path         : " + getDataPath());
        System.out.println("File Format       : " + getFileFormat());
        System.out.println("Auto-Save Interval: " + getAutoSaveInterval() + " minutes");
        System.out.println("Theme             : " + getTheme());

        System.out.println("Plugins           :");
        if (plugins == null || plugins.isEmpty()) {
            System.out.println("  (No plugins loaded)");
        } else {
            for (String plugin : plugins) {
                System.out.println("  - " + plugin);
            }
        }
        System.out.println("================================");
    }
}

package com.labpro.interfaces.plugin;

public interface Plugin {
    String getName(); // Button label
    String getFXMLPath(); // Relative path inside JAR, e.g., "com/plugin/statistics/statistics.fxml"
    String getControllerClass(); // Fully qualified controller class name
}

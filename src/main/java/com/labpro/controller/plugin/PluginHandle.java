package com.labpro.controller.plugin;

import com.labpro.interfaces.plugin.Plugin;
import javafx.scene.Node;

import java.net.URLClassLoader;

public class PluginHandle {
    public String name;
    public Plugin pluginInstance;
    public Object controller;
    public URLClassLoader classLoader;

    public PluginHandle(String name, Plugin pluginInstance, Object controller, URLClassLoader classLoader) {
        this.name = name;
        this.pluginInstance = pluginInstance;
        this.controller = controller;
        this.classLoader = classLoader;
    }
}



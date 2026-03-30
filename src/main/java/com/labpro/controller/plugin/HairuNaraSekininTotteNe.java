package com.labpro.controller.plugin;

import java.io.File;

public class HairuNaraSekininTotteNe {
    public static PluginLoader pluginLoader = null;

    private HairuNaraSekininTotteNe() {
        throw new UnsupportedOperationException("HairuNaraSekininTotteNe is a static utility class and cannot be instantiated.");
    }

    public static void loadPlugin(File jarfile){
        if (pluginLoader != null){
            pluginLoader.loadPlugin(jarfile);
        } else {
            System.out.println("Plugin loader null!");
        }
    }

    public static void unloadPlugin(String pluginName) {
        if (pluginLoader != null) {
            pluginLoader.unloadPlugin(pluginName);
        } else {
            System.out.println("Plugin loader null!");
        }
    }
}

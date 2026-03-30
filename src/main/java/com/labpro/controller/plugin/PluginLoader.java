package com.labpro.controller.plugin;

import com.labpro.controller.admin.AdminMainLayout;
import com.labpro.interfaces.plugin.Plugin;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.Pane;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import java.util.ServiceLoader;

public class PluginLoader {
    private final AdminMainLayout adminMainLayoutController;
    private final List<PluginHandle> loadedPlugins = new ArrayList<>();

    public PluginLoader(AdminMainLayout controller) {
        this.adminMainLayoutController = controller;
    }

    public void loadPlugin(File pluginJar) {
        try {
            URL[] urls = { pluginJar.toURI().toURL() };
            URLClassLoader classLoader = new URLClassLoader(urls, this.getClass().getClassLoader());
            ServiceLoader<Plugin> loader = ServiceLoader.load(Plugin.class, classLoader);

            for (Plugin plugin : loader) {
                System.out.println("Loading plugin: " + plugin.getName());

                Class<?> controllerClass = classLoader.loadClass(plugin.getControllerClass());
                Object controllerInstance = controllerClass.getDeclaredConstructor().newInstance();

                adminMainLayoutController.addPluginButton(plugin.getName(), plugin.getFXMLPath(), controllerInstance);
                loadedPlugins.add(new PluginHandle(
                        plugin.getName(),
                        plugin,
                        controllerInstance,
                        classLoader
                ));
            }

        } catch (Exception e) {
            System.err.println("Failed to load plugin from: " + pluginJar.getName());
            e.printStackTrace();
        }
    }

    public void unloadPlugin(String pluginName){
        Iterator<PluginHandle> it = loadedPlugins.iterator();
        while (it.hasNext()) {
            PluginHandle handle = it.next();
            if (handle.name.equals(pluginName)) {
                adminMainLayoutController.removePluginButton(pluginName);

                handle.controller = null;
                handle.pluginInstance = null;

                try {
                    handle.classLoader.close(); // Java 9+
                } catch (IOException e) {
                    e.printStackTrace();
                }

                it.remove();
                System.gc();
                break;
            }
        }
    }
}

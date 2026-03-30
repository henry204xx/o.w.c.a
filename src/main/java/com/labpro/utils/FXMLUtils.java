package com.labpro.utils;

import com.labpro.controller.*;
import com.labpro.controller.courier.CourierMainLayout;
import com.labpro.controller.courier.CourierProfileController;
import com.labpro.controller.courier.StatusUpdateController;
import com.labpro.datahandler.DataStore;

import com.labpro.datahandler.Repository;
import com.labpro.datahandler.RepositoryKey;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.lang.reflect.*;
import java.net.URL;
import java.util.*;

public class FXMLUtils {
    private static final Map<RepositoryKey<?>, Object> DEPENDENCY_MAP = new HashMap<>();
    private static final Map<Class<?>, Object> SIMPLE_DEPENDENCY_MAP = new HashMap<>();

    public static void initializeDependencies() {
        DEPENDENCY_MAP.put(new RepositoryKey<>(Shipment.class), DataStore.shipmentRepository);
        DEPENDENCY_MAP.put(new RepositoryKey<>(Courier.class), DataStore.courierRepository);
        DEPENDENCY_MAP.put(new RepositoryKey<>(Parcel.class), DataStore.parcelRepository);
        DEPENDENCY_MAP.put(new RepositoryKey<>(Account.class), DataStore.accountRepository);

        SIMPLE_DEPENDENCY_MAP.put(Setting.class, DataStore.setting);
        SIMPLE_DEPENDENCY_MAP.put(Account.class, DataStore.currentAccount);
    }

     public static void loadViewCourier(VBox contentArea, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(FXMLUtils.class.getResource(fxmlPath));
            setControllerForPath(loader, fxmlPath);
            
            Parent view = loader.load();
            
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
            
        } catch (Exception e) {
            System.err.println("Error loading FXML: " + fxmlPath);
            e.printStackTrace();
            
            contentArea.getChildren().clear();
            javafx.scene.control.Label errorLabel = new javafx.scene.control.Label(
                "Error loading page: " + fxmlPath.substring(fxmlPath.lastIndexOf("/") + 1)
            );
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-padding: 20px;");
            contentArea.getChildren().add(errorLabel);
        }
    }

    private static void setControllerForPath(FXMLLoader loader, String fxmlPath) {
        switch (fxmlPath) {
            // Courier Controllers
            case "/fxml/courier/courier-dashboard.fxml":
                loader.setController(new CourierMainLayout(DataStore.shipmentRepository, DataStore.courierRepository, DataStore.currentAccount));
                break;
            case "/fxml/courier/status-update.fxml":
                loader.setController(new StatusUpdateController(DataStore.shipmentRepository, DataStore.courierRepository, DataStore.currentAccount));
                break;
            case "/fxml/courier/courier-profile.fxml":
                loader.setController(new CourierProfileController(DataStore.courierRepository, DataStore.currentAccount));
                break;

            default:
                break;
        }
    }

    public static void loadView(VBox contentArea, String fxmlPath, Object controller) {
        try {
            Class<?> source = controller.getClass();
            URL fxmlUrl = source.getResource(fxmlPath);
            if (fxmlUrl == null) {
                throw new IOException("FXML not found at: " + fxmlPath);
            }
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            loader.setController(controller);
            injectRepositories(controller);
            
            Parent view = loader.load();
            
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (Exception e) {
            System.err.println("Error loading FXML: " + fxmlPath);
            e.printStackTrace();
            
            contentArea.getChildren().clear();
            javafx.scene.control.Label errorLabel = new javafx.scene.control.Label(
                "Error loading page: " + fxmlPath.substring(fxmlPath.lastIndexOf("/") + 1)
            );
            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-padding: 20px;");
            contentArea.getChildren().add(errorLabel);
        }
    }

    private static void injectRepositories(Object controller) {
        if (controller == null){
            System.out.println("Controller is null");
            return;
        }

        Class<?> controllerClass = controller.getClass();
        System.out.println("Controller class: " + controllerClass.getSimpleName());

        for (Field field : controllerClass.getDeclaredFields()) {
            // Try to extract the second generic parameter
            Type genericType = field.getGenericType();
            if (genericType instanceof ParameterizedType pt) {
                if (!Repository.class.isAssignableFrom(field.getType())) continue;
                Type[] typeArgs = pt.getActualTypeArguments();
                if (typeArgs.length == 2 && typeArgs[1] instanceof Class<?> entityClass) {
                    System.out.println("Injecting Repository: " + field.getName() + " for entity " + entityClass.getSimpleName());
                    RepositoryKey<?> key = new RepositoryKey<>(entityClass);
                    Object repo = DEPENDENCY_MAP.get(key);
                    if (repo != null) {
                        try {
                            field.setAccessible(true);
                            field.set(controller, repo);
                        } catch (IllegalAccessException e) {
                            System.err.println("Failed to inject " + field.getName() + ": " + e.getMessage());
                        }
                    } else {
                        System.err.println("No repository found for: " + entityClass.getSimpleName());
                    }
                }
            } else {
                for (Class<?> clazz : SIMPLE_DEPENDENCY_MAP.keySet()){
                    if (!clazz.isAssignableFrom(field.getType())) continue;
                }

                Object dependency = SIMPLE_DEPENDENCY_MAP.get(field.getType());
                if (dependency != null) {
                    System.out.println("Injecting Simple: " + field.getName());
                    try {
                        field.setAccessible(true);
                        field.set(controller, dependency);
                    } catch (IllegalAccessException e) {
                        System.err.println("Failed to inject dependency " + field.getName() + ": " + e.getMessage());
                    }
                }
            }
        }
    }
}
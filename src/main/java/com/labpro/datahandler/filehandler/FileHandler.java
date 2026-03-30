package com.labpro.datahandler.filehandler;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.*;

import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;

public class FileHandler {
    public static boolean saveFileInDatabase(String path, String newFileName) throws Exception {
        if (path == null || path.isEmpty()){
            throw new Exception("Save file error: invalid path");
        }

        String subfolder = "";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg") || path.endsWith(".png") || path.endsWith(".svg")) {
            subfolder = "profiles";
        } else if (path.endsWith(".pdf")) {
            subfolder = "taxdocs";
        } else {
            throw new Exception("Save file error: invalid input extension");
        }

        Path destinationDir = Paths.get("uploads", subfolder);
        if (!Files.exists(destinationDir)) {
            Files.createDirectories(destinationDir);
        }

        Path destinationPath = destinationDir.resolve(newFileName);

        try (InputStream in = Files.newInputStream(Paths.get(path))) {
            Files.copy(in, destinationPath, StandardCopyOption.REPLACE_EXISTING);
        }

        return true;
    }

    public static void downloadFileFromDatabase(String sourceFileName, String destinationPath) throws Exception {
        if (sourceFileName == null || sourceFileName.isEmpty()) {
            throw new IllegalArgumentException("Source file name cannot be null or empty");
        }
        if (destinationPath == null || destinationPath.isEmpty()) {
            throw new IllegalArgumentException("Destination path cannot be null or empty");
        }

        String lowerName = sourceFileName.toLowerCase();
        Path sourceDir;

        if (lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".png") || lowerName.endsWith(".svg")) {
            sourceDir = Paths.get("uploads", "profiles");
        } else if (lowerName.endsWith(".pdf")) {
            sourceDir = Paths.get("uploads", "taxdocs");
        } else {
            throw new Exception("Invalid file extension for source file: " + sourceFileName);
        }

        Path source = sourceDir.resolve(sourceFileName);

        if (!Files.exists(source) || !Files.isRegularFile(source)) {
            throw new Exception("Source file not found at " + source.toAbsolutePath());
        }

        Path destination = Paths.get(destinationPath);

        Path parentDir = destination.getParent();
        if (parentDir != null && !Files.exists(parentDir)) {
            Files.createDirectories(parentDir);
        }

        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveFileWithChooser(Stage stage, String newFileName){
        try{
            File selectedFile = FileHandler.fileChooser(stage);
            if (selectedFile != null) {
//               System.out.println("Selected file: " + selectedFile.getAbsolutePath());
                FileHandler.saveFileInDatabase(selectedFile.getAbsolutePath(), newFileName);
            } else {
                System.out.println("No file selected.");
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    public static void downloadFileWithChooser(Stage stage, String sourceFileName){
        try {
            File selectedFile = saveLocationChooser(sourceFileName, stage);
            if (selectedFile != null) {
                // System.out.println("Selected file: " + selectedFile.getAbsolutePath());
                downloadFileFromDatabase(sourceFileName, selectedFile.getAbsolutePath());
            } else {
                throw new Exception("File can not be null");
            }
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    public static File fileChooser(Stage stage){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select a File to Upload");

        File initialDir = new File(System.getProperty("user.dir"));
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.svg"),
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf"),
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        return fileChooser.showOpenDialog(stage);
    }

    public static File saveLocationChooser(String fileName, Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Destination and Enter New File Name");

        File initialDir = new File(System.getProperty("user.dir"));
        if (initialDir.exists() && initialDir.isDirectory()) {
            fileChooser.setInitialDirectory(initialDir);
        }

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("All Files", "*.*")
        );

        fileChooser.setInitialFileName(fileName);
        File chosenFile = fileChooser.showSaveDialog(stage);

        if (chosenFile != null) {
            String expectedExtension = fileName.substring(fileName.lastIndexOf('.'));
            String chosenPath = chosenFile.getAbsolutePath();

            if (!chosenPath.toLowerCase().endsWith(expectedExtension.toLowerCase())) {
                chosenFile = new File(chosenPath + expectedExtension);
            }
        }

        return chosenFile;
    }

    public static void main(String[] args){
        try{
//            boolean res = saveFileInDatabase(filepath, "NewOne.png");
//            System.out.println("Save file to database: " + res);
//            res = downloadFileFromDatabase(filepath, destinationpath);
//            System.out.println("Download file from database: " + res);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

package com.labpro.controller.plugin;

import com.labpro.controller.*;
import com.labpro.controller.plugin.*;
import com.labpro.datahandler.Repository;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.scene.chart.*;

import java.awt.*;
import java.util.*;
import java.util.List;

public class StatisticsController {
    // ===== Fixed Buttons =====
    @FXML private Button refreshBtn;
    @FXML private Button shipmentBtn;
    @FXML private Button courierBtn;
    @FXML private Button parcelBtn;

    // ===== Diagram Buttons =====
    @FXML private VBox chooseDiagramPanel;

    // ==== Diagram ====
    @FXML private Pane diagramPanel;

    // ==== Numeric Statistics
    @FXML private ListView fieldList;
    @FXML private ListView valueList;

    private Repository<Integer, Shipment> shipmentRepository;
    private Repository<String, Courier> courierRepository;
    private Repository<Integer, Parcel> parcelRepository;

    private Button currentActiveButton;
    private Statistics statistics;
    private StatisticsSection currentSection = StatisticsSection.Shipment;

    @FXML
    public void initialize() {
        if (shipmentRepository == null || courierRepository == null || parcelRepository == null) {
            throw new IllegalStateException("Repositories were not injected!");
        }
        setStatistics(new Statistics(shipmentRepository.getAllAsList(), courierRepository.getAllAsList(), parcelRepository.getAllAsList()));
    }

    public void setStatistics(Statistics stats) {
        this.statistics = stats;
    }

    public void refresh(List<Shipment> s, List<Courier> c, List<Parcel> p){
        statistics.setShipmentList(s);
        statistics.setCourierList(c);
        statistics.setParcelList(p);

        if (currentSection == StatisticsSection.Shipment){
            loadShipmentStatistics();
        } else if (currentSection == StatisticsSection.Courier){
            loadCourierStatistics();
        } else if (currentSection == StatisticsSection.Parcel){
            loadParcelStatistics();
        } else { // Default just in case
            loadShipmentStatistics();
        }
    }

    @FXML
    private void onStatisticsSectionBtn(ActionEvent event){
        Object source = event.getSource();

        if (source == shipmentBtn){
            loadShipmentStatistics();
            setActiveButton(shipmentBtn);
        } else if (source == courierBtn){
            loadCourierStatistics();
            setActiveButton(courierBtn);
        } else if (source == parcelBtn){
            loadParcelStatistics();
            setActiveButton(parcelBtn);
        }
    }

    private void loadShipmentStatistics(){
        setDiagramSelectionPanel(StatisticsSection.Shipment);
        loadShipmentStatusChart();
        System.out.println("Shipment statistics loaded");
    }

    private void loadCourierStatistics(){
        setDiagramSelectionPanel(StatisticsSection.Courier);
        loadCourierGenderChart();
        System.out.println("Courier statistics loaded");
    }

    private void loadParcelStatistics(){
        setDiagramSelectionPanel(StatisticsSection.Parcel);
        loadParcelWeightChart();
        System.out.println("Parcel statistics loaded");
    }

    private void setDiagramSelectionPanel(StatisticsSection section) {
        chooseDiagramPanel.getChildren().clear(); // Clear existing buttons

        Button btn1 = new Button();
        btn1.setAlignment(Pos.CENTER);
        btn1.setContentDisplay(ContentDisplay.CENTER);
        btn1.setMnemonicParsing(false);

        Button btn2 = new Button();
        btn2.setAlignment(Pos.CENTER);
        btn2.setContentDisplay(ContentDisplay.CENTER);
        btn2.setMnemonicParsing(false);

        switch (section) {
            case Shipment -> {
                btn1.setText("Shipment Status (Pie)");
                btn1.setOnAction(e -> loadShipmentStatusChart());
                btn2.setText("Yearly Shipment Count (Bar)");
                btn2.setOnAction(e -> loadShipmentYearChart());
            }
            case Courier -> {
                btn1.setText("Courier Gender (Pie)");
                btn1.setOnAction(e -> loadCourierGenderChart());
                btn2.setText("Courier Age Count (Bar)");
                btn2.setOnAction(e -> loadCourierAgeChart());
            }
            case Parcel -> {
                btn1.setText("Weight Distribution (Bar)");
                btn1.setOnAction(e -> loadParcelWeightChart());
                btn2.setText("Volume Distribution (Bar)");
                btn2.setOnAction(e -> loadParcelVolumeChart());
            }
        }

        // Add some margin for visual spacing (optional)
        VBox.setMargin(btn1, new Insets(5, 0, 5, 0));
        VBox.setMargin(btn2, new Insets(5, 0, 5, 0));

        // Add the buttons to the panel
        chooseDiagramPanel.getChildren().addAll(btn1, btn2);
    }

    private void setActiveButton(Button button) {
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("active");
        }

        currentActiveButton = button;
        if (currentActiveButton != null && !currentActiveButton.getStyleClass().contains("active")) {
            currentActiveButton.getStyleClass().add("active");
        }
    }

    private void loadShipmentStatusChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Map<String, Integer> statusCount = statistics.countShipmentStatus();
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Shipment Status Distribution");

        for (Map.Entry<String, Integer> entry : statusCount.entrySet()) {
            PieChart.Data slice = new PieChart.Data(entry.getKey(), entry.getValue());
            pieChart.getData().add(slice);
        }

        pieChart.setLabelsVisible(true);
        pieChart.setLegendVisible(true);
        pieChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        pieChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        pieChart.prefHeightProperty().bind(diagramPanel.heightProperty());


        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(pieChart);
    }

    private void loadShipmentYearChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Map<Integer, Integer> yearlyCounts = statistics.getYearlyShipmentCount();

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Year");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of Shipments");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Yearly Shipment Count");
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(10);
        barChart.setBarGap(5);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<Integer, Integer> entry : yearlyCounts.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
        }

        barChart.getData().add(series);

        // Bind to diagramPanel size
        barChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        barChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        barChart.prefHeightProperty().bind(diagramPanel.heightProperty());

        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(barChart);
    }

    private void loadCourierGenderChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Map<String, Integer> genderCount = statistics.getCourierGenderCount();
        PieChart pieChart = new PieChart();
        pieChart.setTitle("Courier Gender Distribution");

        for (Map.Entry<String, Integer> entry : genderCount.entrySet()) {
            pieChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        pieChart.setLabelsVisible(true);
        pieChart.setLegendVisible(true);
        pieChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        pieChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        pieChart.prefHeightProperty().bind(diagramPanel.heightProperty());

        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(pieChart);
    }

    private void loadCourierAgeChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        Map<Integer, Integer> ageCount = statistics.getCourierAgeCount();

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Age");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of Couriers");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Courier Age Distribution");
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(10);
        barChart.setBarGap(5);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<Integer, Integer> entry : ageCount.entrySet()) {
            series.getData().add(new XYChart.Data<>(entry.getKey().toString(), entry.getValue()));
        }

        barChart.getData().add(series);

        barChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        barChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        barChart.prefHeightProperty().bind(diagramPanel.heightProperty());

        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(barChart);
    }

    private void loadParcelWeightChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        List<Integer> weights = statistics.getParcelWeight();
        Map<Integer, Integer> weightFrequency = new TreeMap<>();

        // Build frequency map
        for (int w : weights) {
            weightFrequency.put(w, weightFrequency.getOrDefault(w, 0) + 1);
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Weight");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Frequency");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Parcel Weight Distribution");
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(5);
        barChart.setBarGap(2);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<Integer, Integer> entry : weightFrequency.entrySet()) {
            series.getData().add(new XYChart.Data<>(String.valueOf(entry.getKey()), entry.getValue()));
        }

        barChart.getData().add(series);

        barChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        barChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        barChart.prefHeightProperty().bind(diagramPanel.heightProperty());

        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(barChart);
    }

    private void loadParcelVolumeChart(){
        diagramPanel.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        List<Integer> volumes = statistics.getParcelVolume();
        Map<Integer, Integer> volumeFrequency = new TreeMap<>();

        for (int v : volumes) {
            volumeFrequency.put(v, volumeFrequency.getOrDefault(v, 0) + 1);
        }

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Volume");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Frequency");

        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Parcel Volume Distribution");
        barChart.setLegendVisible(false);
        barChart.setCategoryGap(5);
        barChart.setBarGap(2);

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        for (Map.Entry<Integer, Integer> entry : volumeFrequency.entrySet()) {
            series.getData().add(new XYChart.Data<>(String.valueOf(entry.getKey()), entry.getValue()));
        }

        barChart.getData().add(series);

        barChart.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        barChart.prefWidthProperty().bind(diagramPanel.widthProperty());
        barChart.prefHeightProperty().bind(diagramPanel.heightProperty());

        diagramPanel.getChildren().clear();
        diagramPanel.getChildren().add(barChart);
    }


}

enum StatisticsSection {
    Shipment,
    Courier,
    Parcel
}

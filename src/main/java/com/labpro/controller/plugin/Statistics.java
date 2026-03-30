package com.labpro.controller.plugin;

import com.labpro.controller.*;
import java.time.LocalDateTime;
import java.util.*;

public class Statistics {
    private List<Shipment> shipmentList;
    private List<Courier> courierList;
    private List<Parcel> parcelList;

    public Statistics(List<Shipment> shipments, List<Courier> couriers, List<Parcel> parcels) {
        this.shipmentList = shipments;
        this.courierList = couriers;
        this.parcelList = parcels;
    }

    public void setShipmentList(List<Shipment> shipments){ this.shipmentList = shipments; }
    public void setCourierList(List<Courier> couriers){ this.courierList = couriers; }
    public void setParcelList(List<Parcel> parcels){ this.parcelList = parcels; }

    public Map<String, Integer> countShipmentStatus(){
        HashMap<String, Integer> result = new HashMap<>();
        for (Shipment s : shipmentList){
            String status = s.getStatus().toString();
            if (result.containsKey(status)) {
                Integer value = result.get(status);
                result.replace(status, value + 1);
            } else {
                result.put(status, 1);
            }
        }
        return result;
    }

    public Map<Integer, Integer> getYearlyShipmentCount(){
        HashMap<Integer, Integer> result = new HashMap<>();
        for (Shipment s : shipmentList){
            Integer year = s.getCreationDate().getYear();
            if (result.containsKey(year)) {
                Integer value = result.get(year);
                result.replace(year, value + 1);
            } else {
                result.put(year, 1);
            }
        }
        return result;
    }

    public Map<String, Integer> getCourierGenderCount(){
        HashMap<String, Integer> result = new HashMap<>();
        for (Courier c : courierList){
            String gender = c.getGender().toString();
            if (result.containsKey(gender)) {
                Integer value = result.get(gender);
                result.replace(gender, value + 1);
            } else {
                result.put(gender, 1);
            }
        }
        return result;
    }

    public Map<Integer, Integer> getCourierAgeCount(){
        HashMap<Integer, Integer> result = new HashMap<>();
        for (Courier c : courierList){
            Integer age = LocalDateTime.now().getYear() - c.getBirthDate().getYear();
            if (result.containsKey(age)) {
                Integer value = result.get(age);
                result.replace(age, value + 1);
            } else {
                result.put(age, 1);
            }
        }
        return result;
    }

    public List<Integer> getParcelWeight(){
        List<Integer> result = new ArrayList<>();
        for (Parcel p : parcelList){
            result.add(p.getWeight());
        }
        return result;
    }

    public List<Integer> getParcelVolume(){
        List<Integer> result = new ArrayList<>();
        for (Parcel p : parcelList){
            result.add(p.getVolume());
        }
        return result;
    }
}

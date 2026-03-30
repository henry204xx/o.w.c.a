package com.labpro.controller;
import com.labpro.controller.components.Dimension;
import com.labpro.enumeration.*;
import com.labpro.interfaces.*;

public class Parcel implements Identifiable<Integer> {
    private Integer parcelID;
    private Dimension dimension;
    private Integer weight;
    private String itemType;
    private ParcelStatus status;

    public Parcel(){
        parcelID = -1;
        dimension = new Dimension();
        weight = 0;
        itemType = "Invalid item type";
        status = ParcelStatus.Unregistered;
    }

    public Parcel(Integer id, Dimension d, Integer w, String it, ParcelStatus s){
        parcelID = id;
        dimension = d;
        weight = w;
        itemType = it;
        status = s;
    }

    // Getter
    public Integer getParcelID(){ return parcelID; }
    public Integer getPrimaryKey(){ return getParcelID(); }
    public Dimension getDimension(){ return dimension; }
    public Integer getVolume(){return dimension.getVolume();}
    public Integer getWeight(){ return weight; }
    public String getItemType(){ return itemType; }
    public ParcelStatus getParcelStatus(){ return status; }

    // Setter
    public void setParcelID(Integer id){ parcelID = id; }
    public void setDimension(Dimension d){ dimension = d; }
    public void setWeight(Integer w){ weight = w; }
    public void setItemType(String it){ itemType = it; }
    public void setParcelStatus(ParcelStatus ps){ status = ps; };

    public void print(){
        System.out.println("=== Parcel ===");
        System.out.println("Parcel ID: " + parcelID);
        System.out.print("Dimension: ");
        dimension.print();
        System.out.println("Weight: " + weight);
        System.out.println("Item Type: " + itemType);
        System.out.println(("Parcel Status: " + status));
    }

    public boolean isDefault() {
        return parcelID == -1 &&
                dimension != null && dimension.isDefault() &&
                weight == 0 &&
                "Invalid item type".equals(itemType) &&
                status == ParcelStatus.Unregistered;
    }
}

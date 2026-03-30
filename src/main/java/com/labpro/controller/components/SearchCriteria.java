package com.labpro.controller.components;

import com.labpro.enumeration.ShipmentStatus;
import com.labpro.enumeration.ShipmentType;

public class SearchCriteria {
    private String keyword;
    private ShipmentStatus status;
    private ShipmentType type;

    public SearchCriteria() {}

    public SearchCriteria(String keyword, ShipmentType type, ShipmentStatus status) {
        this.keyword = keyword;
        this.type = type;
        this.status = status;
    }

    // Getters and Setters
    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public ShipmentType getType() {
        return type;
    }

    public void setType(ShipmentType type) {
        this.type = type;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

}

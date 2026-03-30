package com.labpro.controller.admin.searcher;

import com.labpro.controller.Shipment;
import com.labpro.enumeration.ShipmentStatus;
import com.labpro.interfaces.searcher.SearchStrategy;

public class StatusSearchStrategy implements SearchStrategy {
    private final ShipmentStatus status;

    public StatusSearchStrategy(ShipmentStatus status) {
        this.status = status;
    }

    @Override
    public boolean matches(Shipment shipment) {
        return status == null || shipment.getStatus() == status;
    }
}
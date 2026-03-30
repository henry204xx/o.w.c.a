package com.labpro.controller.admin.searcher;
import com.labpro.controller.Shipment;
import com.labpro.enumeration.ShipmentStatus;
import com.labpro.interfaces.searcher.SearchStrategy;

public class KeywordSearchStrategy implements SearchStrategy {
    private final String keyword;

    public KeywordSearchStrategy(String keyword) {
        this.keyword = keyword.toLowerCase();
    }

    @Override
    public boolean matches(Shipment shipment) {
        return keyword.isBlank() ||
                (shipment.getShipmentID() != null && shipment.getShipmentID().toString().toLowerCase().contains(keyword)) ||
                (shipment.getOrigin() != null && shipment.getOrigin().getCity().toLowerCase().contains(keyword)) ||
                (shipment.getDestination() != null && shipment.getDestination().getCity().toLowerCase().contains(keyword)) ||
                (shipment.getSenderName() != null && shipment.getSenderName().toLowerCase().contains(keyword)) ||
                (shipment.getReceiverName() != null && shipment.getReceiverName().toLowerCase().contains(keyword)) ||
                (shipment.getCourier() != null && shipment.getCourier().getFullName().toLowerCase().contains(keyword));
    }
}
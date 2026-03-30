package com.labpro.controller.admin.searcher;
import com.labpro.interfaces.searcher.*;
import com.labpro.controller.*;
import com.labpro.enumeration.*;

public class TypeSearchStrategy implements SearchStrategy {
    private final ShipmentType type;

    public TypeSearchStrategy(ShipmentType type) {
        this.type = type;
    }

    @Override
    public boolean matches(Shipment shipment) {
        if (type == null) return true;
        return (type == ShipmentType.Domestic && shipment instanceof DomesticShipment) ||
                (type == ShipmentType.International && shipment instanceof InternationalShipment);
    }
}


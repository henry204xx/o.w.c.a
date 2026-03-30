package com.labpro.interfaces.searcher;
import com.labpro.controller.Shipment;

public interface SearchStrategy {
    boolean matches(Shipment shipment);
}

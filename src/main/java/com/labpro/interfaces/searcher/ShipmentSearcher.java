package com.labpro.interfaces.searcher;

import com.labpro.controller.Shipment;
import com.labpro.controller.components.SearchCriteria;
import com.labpro.enumeration.ShipmentStatus;
import java.util.Collection;
import java.util.List;


//Untuk fitur search pada halaman ini,
// implementasikan ShipmentSearcher<T extends Shipment> dengan method search(SearchCriteria.java criteria)
// yang mengembalikan Collection<? extends T> (Wildcard), memungkinkan pencarian menghasilkan
// berbagai subtipe pengiriman (seperti DomesticShipment atau InternationalShipment) sesuai dengan
// kriteria yang dimasukkan.

public interface ShipmentSearcher<T extends Shipment> {
    Collection<? extends Shipment> search(SearchCriteria criteria);
}

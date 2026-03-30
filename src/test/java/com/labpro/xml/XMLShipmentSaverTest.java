package com.labpro.xml;

import com.labpro.controller.*;
import com.labpro.controller.components.Address;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.controller.components.ShipmentLogEntry;
import com.labpro.datahandler.Repository;
import com.labpro.datahandler.XMLHandler;
import com.labpro.enumeration.ShipmentStatus;
import org.junit.jupiter.api.*;

import java.util.Arrays;
import java.util.List;

import static com.labpro.controller.components.TimeFormatter.DEFAULT_TIME;

public class XMLShipmentSaverTest {
    @Test
    public void testSaveShipments() {
        System.out.println("=== XML SHIPMENT SAVE TEST ===");
        Repository<Integer, Shipment> repo = new Repository<>();
        Shipment a = new DomesticShipment(1, "J42424124312", new Address(), new Address(), ShipmentStatus.AwaitingCourier, DEFAULT_TIME, DEFAULT_TIME, "John Wick", "0234324223", "Jane Doe", "043243252");
        Shipment b = new DomesticShipment(2, "P23423432432", new Address(), new Address(), ShipmentStatus.Processing, DEFAULT_TIME, DEFAULT_TIME, "Deris Nou", "065433232", "Velis", "07923492");
        Shipment c = new InternationalShipment(3, "K23124350533", new Address(), new Address(), ShipmentStatus.Processing, DEFAULT_TIME, DEFAULT_TIME, "Demina", "4276556", "Goren", "3214321421", new CustomsInformation("5430539", "henry.pdf"));

        List<ShipmentLogEntry> logsA = Arrays.asList(
                new ShipmentLogEntry(DEFAULT_TIME.minusDays(2), ShipmentStatus.AwaitingCourier, "Created shipment record"),
                new ShipmentLogEntry(DEFAULT_TIME.minusDays(1), ShipmentStatus.Processing, "Assigned to courier")
        );
        a.setLogEntries(logsA);

        List<ShipmentLogEntry> logsB = Arrays.asList(
                new ShipmentLogEntry(DEFAULT_TIME.minusHours(5), ShipmentStatus.Processing, "Processing at facility"),
                new ShipmentLogEntry(DEFAULT_TIME.minusHours(2), ShipmentStatus.BeingSent, "Courier picked up package")
        );
        b.setLogEntries(logsB);

        List<ShipmentLogEntry> logsC = Arrays.asList(
                new ShipmentLogEntry(DEFAULT_TIME.minusDays(3), ShipmentStatus.Processing, "International paperwork completed"),
                new ShipmentLogEntry(DEFAULT_TIME.minusDays(1), ShipmentStatus.BeingSent, "Shipped to destination country"),
                new ShipmentLogEntry(DEFAULT_TIME, ShipmentStatus.ArrivedToDestination, "Delivered to recipient")
        );
        c.setLogEntries(logsC);

        repo.upsert(a);
        repo.upsert(b);
        repo.upsert(c);
        String dest = "testdata/saveTestShipments.xml";
        XMLHandler handler = new XMLHandler();
        boolean res = handler.saveShipments(repo, dest);

        if (res){
            System.out.println("SHIPMENTS SUCCESSFULLY SAVED\n");
        } else {
            System.out.println("FAILED TO SAVE\n");
        }
    }
}

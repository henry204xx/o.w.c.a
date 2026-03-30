package com.labpro.controller.factory;
import com.labpro.controller.components.*;
import com.labpro.enumeration.*;
import com.labpro.controller.*;
import com.labpro.datahandler.*;

import java.time.LocalDateTime;

public class ShipmentFactory {
    private static IntegerIdFactory idFactory = new IntegerIdFactory();
    private static String generateReceiptNumber(Integer id) {
        return "RCP" + String.format("%09d", id);
    }

    public static DomesticShipment createDomesticShipmentFromRepo(
            Repository<Integer, Shipment> repo,
            Address origin, Address destination,
            String senderName, String senderPhone,
            String receiverName, String receiverPhone
    ) {
        Integer newId = idFactory.generateId(repo.getAllIds());
        String receipt = generateReceiptNumber(newId);
        LocalDateTime now = LocalDateTime.now();
        ShipmentStatus status = ShipmentStatus.WaitingConfirmation;

        DomesticShipment entry = new DomesticShipment(newId, receipt, origin, destination, status,
                now, now, senderName, senderPhone, receiverName, receiverPhone);

        entry.addLogEntryToList(new ShipmentLogEntry(now, status, "Shipment order created"));
        return entry;
    }

    public static InternationalShipment createInternationalShipmentFromRepo(
            Repository<Integer, Shipment> repo,
            Address origin, Address destination,
            String senderName, String senderPhone,
            String receiverName, String receiverPhone,
            CustomsInformation customsInfo
    ) {
        Integer newId = idFactory.generateId(repo.getAllIds());
        String receipt = generateReceiptNumber(newId);
        LocalDateTime now = LocalDateTime.now();
        ShipmentStatus status = ShipmentStatus.WaitingConfirmation;

        InternationalShipment entry = new InternationalShipment(newId, receipt, origin, destination, status,
                now, now, senderName, senderPhone, receiverName, receiverPhone, customsInfo);

        entry.addLogEntryToList(new ShipmentLogEntry(now, status, "Shipment order created"));
        return entry;
    }


}

package com.labpro.pdfexport;
import com.labpro.controller.DomesticShipment;
import com.labpro.controller.InternationalShipment;
import com.labpro.controller.Shipment;
import com.labpro.controller.components.Address;
import com.labpro.controller.components.CustomsInformation;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.filehandler.PDFHandler;
import com.labpro.enumeration.ShipmentStatus;
import org.junit.jupiter.api.*;

import java.io.File;

import static com.labpro.controller.components.TimeFormatter.DEFAULT_TIME;

public class ShipmentExportTest {
    @Test
    public void testExportShipmentPDF(){
        DataStore.loadAll("testdata");

        int it = 2;
        for (int i = 0; i < 50; i++){
            DataStore.shipmentRepository.upsert(new DomesticShipment(++it, "P23423432432", new Address(), new Address(), ShipmentStatus.Processing, DEFAULT_TIME, DEFAULT_TIME, "Deris Nou", "065433232", "Velis", "07923492"));
            DataStore.shipmentRepository.upsert(new InternationalShipment(++it, "K23124350533", new Address(), new Address(), ShipmentStatus.Processing, DEFAULT_TIME, DEFAULT_TIME, "Demina", "4276556", "Goren", "3214321421", new CustomsInformation("5430539", "henry.pdf")));
        }

        File file = new File("testdata/pdf/shipment-test.pdf");

        if (file != null) {
            PDFHandler.saveShipmentReport(DataStore.shipmentRepository.getAllAsList(), file.getAbsolutePath());
            System.out.println("Successfully saved shipment-test.pdf to " + file.getAbsolutePath());
        } else {
            System.out.println("Location is null (user may have cancelled)");
        }
    }
}

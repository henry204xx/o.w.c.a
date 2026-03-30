package com.labpro.pdfexport;

import com.labpro.controller.Courier;
import com.labpro.datahandler.DataStore;
import com.labpro.datahandler.filehandler.PDFHandler;
import org.junit.jupiter.api.*;

import java.io.File;

public class CourierExportTest {
    @Test
    public void testExportCourierPDF() {
        DataStore.loadAll("testdata");
        Courier x = DataStore.courierRepository.findById("Snowyy46");
        int it = 0;
        for (int i = 0 ;i < 10000; i++){
            DataStore.courierRepository.upsert(new Courier(x.getUsername() + ++it, x.getFullName(), x.getBirthDate(), x.getGender(), x.getPhoto(), x.isActive(), x.getJoinDate()));
        }

        File file = new File("testdata/pdf/courier-test.pdf");

        if (file != null) {
            PDFHandler.saveCourierReport(DataStore.courierRepository.getAllAsList(), file.getAbsolutePath());
            System.out.println("Successfully saved courier-test.pdf to " + file.getAbsolutePath());
        } else {
            System.out.println("Location is null (user may have cancelled)");
        }
    }
}

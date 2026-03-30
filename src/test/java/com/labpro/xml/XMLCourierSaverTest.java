package com.labpro.xml;

import com.labpro.controller.Courier;
import com.labpro.controller.components.Date;
import com.labpro.datahandler.Repository;
import com.labpro.datahandler.XMLHandler;
import com.labpro.enumeration.Gender;
import org.junit.jupiter.api.*;

public class XMLCourierSaverTest {
    @Test
    public void testSaveCouriers() {
        System.out.println("=== XML COURIER SAVE TEST ===");
        Repository<String, Courier> repo = new Repository<>();
        Courier a = new Courier("zanezane", "Tung Tung Tung Sahur", new Date(10, 10, 2000), Gender.Female, "sem.png", true, new Date(20, 5, 2024));
        Courier b = new Courier("durdur", "Bombardilo Crocodilo", new Date(20, 4, 1969), Gender.Male, "bom.png", true, new Date(31, 2, 2010));

        repo.upsert(a);
        repo.upsert(b);
        String dest = "testdata/saveTestCouriers.xml";
        XMLHandler handler = new XMLHandler();
        boolean res = handler.saveCouriers(repo, dest);

        if (res){
            System.out.println("COURIERS SUCCESSFULLY SAVED\n");
        } else {
            System.out.println("FAILED TO SAVE\n");
        }
    }
}

package com.labpro.json;

import com.labpro.controller.Courier;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


public class JSONCourierParserTest {
    @Test
    public void testParseCourier() {
        System.out.println("=== JSON COURIER PARSE TEST ===");
        JSONHandler handler = new JSONHandler();
        Repository<String, Courier> repo = handler.importCouriers("testdata/couriers.json");

        System.out.println("===== Courier Loaded =====");
        int i = 0;
        for (Courier c : repo.getAllAsList()) {
            System.out.println("COURIER " + ++i);
            c.print();
            System.out.println();
        }

        System.out.println(i + " COURIERS SUCCESSFULLY PRINTED");

        // === ASSERTIONS ===
        assertEquals(2, repo.getAllAsList().size());

        Courier c1 = repo.findById("Snowyy46");
        assertEquals("Snowyy46", c1.getUsername());
        assertEquals("Rafi Izan Dermawan", c1.getFullName());
        assertEquals(1999, c1.getBirthDate().getYear());
        assertEquals(2, c1.getBirthDate().getMonth());
        assertEquals(4, c1.getBirthDate().getDay());
        assertEquals("Male", c1.getGender().name()); // assuming enum
        assertEquals("snowyy46.png", c1.getPhoto());
        assertTrue(c1.isActive());
        assertEquals(2023, c1.getJoinDate().getYear());
        assertEquals(11, c1.getJoinDate().getMonth());
        assertEquals(12, c1.getJoinDate().getDay());

        Courier c2 = repo.findById("Kirakuin");
        assertEquals("Kirakuin", c2.getUsername());
        assertEquals("Fajar Burmawan", c2.getFullName());
        assertEquals(1995, c2.getBirthDate().getYear());
        assertEquals(9, c2.getBirthDate().getMonth());
        assertEquals(17, c2.getBirthDate().getDay());
        assertEquals("Female", c2.getGender().name()); // assuming enum
        assertEquals("kirakuin.jpg", c2.getPhoto());
        assertFalse(c2.isActive());
        assertEquals(2022, c2.getJoinDate().getYear());
        assertEquals(1, c2.getJoinDate().getMonth());
        assertEquals(25, c2.getJoinDate().getDay());
    }
}

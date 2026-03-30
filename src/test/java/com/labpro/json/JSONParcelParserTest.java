package com.labpro.json;

import com.labpro.controller.Parcel;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


public class JSONParcelParserTest {
    @Test
    public void testParseParcel() {
        System.out.println("=== JSON PARCEL PARSE TEST ===");
        JSONHandler handler = new JSONHandler();
        Repository<Integer, Parcel> repo = handler.importParcels("testdata/parcels.json");

        System.out.println("===== Parcels Loaded =====");
        int i = 0;
        for (Parcel p : repo.getAllAsList()) {
            System.out.println("PARCEL " + ++i);
            p.print();
            System.out.println();
        }

        System.out.println(i + " PARCELS SUCCESSFULLY PRINTED");

        // === ASSERTIONS ===
        assertEquals(3, repo.getAllAsList().size());

        Parcel p101 = repo.findById(101);
        assertEquals(101, p101.getParcelID());
        assertEquals(30, p101.getDimension().getLength());
        assertEquals(20, p101.getDimension().getWidth());
        assertEquals(10, p101.getDimension().getHeight());
        assertEquals(2500, p101.getWeight());
        assertEquals("Books", p101.getItemType());
        assertEquals("Registered", p101.getParcelStatus().name());

        Parcel p102 = repo.findById(102);
        assertEquals(102, p102.getParcelID());
        assertEquals(40, p102.getDimension().getLength());
        assertEquals(30, p102.getDimension().getWidth());
        assertEquals(15, p102.getDimension().getHeight());
        assertEquals(1700, p102.getWeight());
        assertEquals("Laptop", p102.getItemType());
        assertEquals("Registered", p102.getParcelStatus().name());

        Parcel p201 = repo.findById(201);
        assertEquals(201, p201.getParcelID());
        assertEquals(25, p201.getDimension().getLength());
        assertEquals(20, p201.getDimension().getWidth());
        assertEquals(12, p201.getDimension().getHeight());
        assertEquals(1000, p201.getWeight());
        assertEquals("Shoes", p201.getItemType());
        assertEquals("Unregistered", p201.getParcelStatus().name());
    }
}

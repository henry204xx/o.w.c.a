package com.labpro.json;

import com.labpro.controller.components.Dimension;
import com.labpro.controller.Parcel;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.ParcelStatus;
import org.junit.jupiter.api.*;

public class JSONParcelSaverTest {
    @Test
    public void testSaveParcels() {
        System.out.println("=== JSON PARCEL SAVE TEST ===");
        Repository<Integer, Parcel> repo = new Repository<>();
        Parcel a = new Parcel(1, new Dimension(10, 10, 10), 100, "Clothes", ParcelStatus.Registered);
        Parcel b = new Parcel(2, new Dimension(20, 30, 10), 100, "Food", ParcelStatus.Unregistered);

        repo.upsert(a);
        repo.upsert(b);
        String dest = "testdata/saveTestParcels.json";
        JSONHandler handler = new JSONHandler();
        boolean res = handler.saveParcels(repo, dest);

        if (res){
            System.out.println("PARCELS SUCCESSFULLY SAVED\n");
        } else {
            System.out.println("FAILED TO SAVE\n");
        }
    }
}

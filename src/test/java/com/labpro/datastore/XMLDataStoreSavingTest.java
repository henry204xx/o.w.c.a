package com.labpro.datastore;

import com.labpro.datahandler.DataStore;
import org.junit.*;

public class XMLDataStoreSavingTest {
    @Test
    public void testParseToDataStore() {
        System.out.println("=== DATA STORE XML SAVE TEST ===");
        DataStore.configureAdapter("xml");
        // Load from XML
        DataStore.loadAll("testdata");
        // Save to XML
        DataStore.saveAll("testdata/testsave");
        System.out.println("Saving has been processed!\n");
    }
}
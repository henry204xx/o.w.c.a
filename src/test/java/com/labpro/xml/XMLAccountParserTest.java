package com.labpro.xml;

import com.labpro.controller.Account;
import com.labpro.datahandler.Repository;
import com.labpro.datahandler.XMLHandler;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;


public class XMLAccountParserTest {
    @Test
    public void testParseAccounts() {
        System.out.println("=== XML ACCOUNT PARSE TEST ===");
        XMLHandler handler = new XMLHandler();
        Repository<String, Account> repo = handler.importAccounts("testdata/accounts.xml");

        System.out.println("===== Accounts Loaded =====");
        int i = 0;
        for (Account acc : repo.getAllAsList()) {
            System.out.println("ACCOUNT " + ++i);
            acc.print();
            System.out.println();
        }

        System.out.println(i + " ACCOUNTS SUCCESSFULLY PRINTED");

        // Assertions
        assertEquals(3, repo.getAllAsList().size());

        Account a0 = repo.findById("admin01");
        assertEquals("admin01", a0.getUsername());
        assertEquals("vhfxuh123", a0.getPassword());
        assertEquals("admin01.png", a0.getProfilePicture());
        assertEquals("Admin", a0.getAccountType().name());

        Account a1 = repo.findById("Snowyy46");
        assertEquals("Snowyy46", a1.getUsername());
        assertEquals("gholYhU1", a1.getPassword());
        assertEquals("snowyy46.png", a1.getProfilePicture());
        assertEquals("Courier", a1.getAccountType().name());

        Account a2 = repo.findById("Kirakuin");
        assertEquals("Kirakuin", a2.getUsername());
        assertEquals("h{suuhv9", a2.getPassword());
        assertEquals("kirakuin.jpg", a2.getProfilePicture());
        assertEquals("Courier", a2.getAccountType().name());
    }
}
package com.labpro.xml;

import com.labpro.controller.Account;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import com.labpro.datahandler.XMLHandler;
import com.labpro.enumeration.AccountType;
import org.junit.jupiter.api.*;

public class XMLAccountSaverTest {
    @Test
    public void testSaveAccounts() {
        System.out.println("=== XML ACCOUNT SAVE TEST ===");
        Repository<String, Account> repo = new Repository<>();
        Account a = new Account("helix", "My lord", "more.png", AccountType.Admin);
        Account b = new Account("bantingtulang", "HidupUntukKerja", "budakkorporat.png", AccountType.Courier);

        repo.upsert(a);
        repo.upsert(b);
        String dest = "testdata/saveTestAccount.xml";
        XMLHandler handler = new XMLHandler();
        boolean res = handler.saveAccounts(repo, dest);

        if (res){
            System.out.println("ACCOUNTS SUCCESSFULLY SAVED\n");
        } else {
            System.out.println("FAILED TO SAVE\n");
        }
    }
}

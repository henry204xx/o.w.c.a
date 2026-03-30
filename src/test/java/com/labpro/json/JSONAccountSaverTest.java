package com.labpro.json;

import com.labpro.controller.Account;
import com.labpro.datahandler.JSONHandler;
import com.labpro.datahandler.Repository;
import com.labpro.enumeration.AccountType;
import org.junit.jupiter.api.*;

public class JSONAccountSaverTest {
    @Test
    public void testSaveAccounts() {
        System.out.println("=== JSON ACCOUNT SAVE TEST ===");
        Repository<String, Account> repo = new Repository<>();
        Account a = new Account("helix", "My lord", "more.png", AccountType.Admin);
        Account b = new Account("bantingtulang", "HidupUntukKerja", "budakkorporat.png", AccountType.Courier);

        repo.upsert(a);
        repo.upsert(b);
        String dest = "testdata/saveTestAccount.json";
        JSONHandler handler = new JSONHandler();
        boolean res = handler.saveAccounts(repo, dest);

        if (res){
            System.out.println("ACCOUNTS SUCCESSFULLY SAVED\n");
        } else {
            System.out.println("FAILED TO SAVE\n");
        }
    }
}

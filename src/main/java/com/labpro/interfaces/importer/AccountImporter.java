package com.labpro.interfaces.importer;

import com.labpro.controller.Account;
import com.labpro.datahandler.Repository;

public interface AccountImporter {
    Repository<String, Account> importAccounts(String path);
}

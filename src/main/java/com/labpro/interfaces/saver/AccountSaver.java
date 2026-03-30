package com.labpro.interfaces.saver;

import com.labpro.controller.Account;
import com.labpro.datahandler.Repository;

public interface AccountSaver {
    boolean saveAccounts(Repository<String, Account> rep, String path);
}

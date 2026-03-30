package com.labpro.controller.auth;

import com.labpro.controller.Account;
import com.labpro.datahandler.DataStore;
import com.labpro.enumeration.AccountType;
import com.labpro.utils.TextEncryption;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

public class AccountSwitchControllerTest {

    AccountSwitchController controller;

    @BeforeEach
    void setUp() {
        // Clear repository dulu biar test selalu clean
        DataStore.accountRepository = new com.labpro.datahandler.Repository<>();
        // Siapkan 2 akun untuk test
        Account acc1 = new Account();
        acc1.setUsername("userA");
        acc1.setPassword(TextEncryption.aesEncrypt("passA"));
        acc1.setAccountType(AccountType.Admin);
        Account acc2 = new Account();
        acc2.setUsername("userB");
        acc2.setPassword(TextEncryption.aesEncrypt("passB"));
        acc2.setAccountType(AccountType.Courier);
        DataStore.accountRepository.upsert(acc1);
        DataStore.accountRepository.upsert(acc2);
        // Set current account
        DataStore.currentAccount = acc1;
        controller = new AccountSwitchController();
    }

    @Test
    void testValidSwitch() {
        // Ganti ke userB dengan password benar
        assertTrue(controller.isLoginValid("userB", "passB"));
    }

    @Test
    void testInvalidPassword() {
        assertFalse(controller.isLoginValid("userB", "salahpass"));
    }

    @Test
    void testNonExistingUser() {
        assertFalse(controller.isLoginValid("userC", "bebas"));
    }

    @Test
    void testSwitchToSameAccount() {
        // Tidak boleh switch ke user yang sama dengan yang sudah login
        assertFalse(controller.isLoginValid("userA", "passA"));
    }
}
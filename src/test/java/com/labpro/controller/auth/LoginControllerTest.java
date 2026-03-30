package com.labpro.controller.auth;

import com.labpro.controller.Account;
import com.labpro.datahandler.DataStore;
import com.labpro.utils.TextEncryption;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LoginControllerTest {

    private LoginController controller;

    @BeforeEach
    void setUp() {
        controller = new LoginController();

        // Buat akun dummy untuk test
        Account acc = new Account();
        acc.setUsername("tester");
        acc.setPassword(TextEncryption.aesEncrypt("12345")); // Simpan terenkripsi
        DataStore.accountRepository.upsert(acc);
    }

    @Test
    void testLoginSukses() {
        assertTrue(controller.isValidLogin("tester", "12345"));
    }

    @Test
    void testLoginPasswordSalah() {
        assertFalse(controller.isValidLogin("tester", "salahpw"));
    }

    @Test
    void testLoginUserTidakAda() {
        assertFalse(controller.isValidLogin("tidakada", "bebas"));
    }

    @Test
    void testLoginKosong() {
        assertFalse(controller.isValidLogin("", ""));
    }
}
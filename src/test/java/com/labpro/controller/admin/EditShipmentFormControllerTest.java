package com.labpro.controller.admin;

import com.labpro.controller.admin.EditShipmentFormController;
import com.labpro.enumeration.ShipmentStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class EditShipmentFormControllerTest {

    private EditShipmentFormController controller;

    @BeforeEach
    void setUp() {
        // Mock atau buat objek yang dibutuhkan
        controller = new EditShipmentFormController(null, null, null);
    }

    @Test
    void testValidStatusTransitionUsingReflection() throws Exception {
        // Menggunakan reflection untuk mengakses metode private
        Method method = EditShipmentFormController.class.getDeclaredMethod("isValidStatusTransition", ShipmentStatus.class, ShipmentStatus.class);

        // Mengubah akses metode agar bisa dipanggil
        method.setAccessible(true);

        // Menguji transisi yang valid
        ShipmentStatus currentStatus = ShipmentStatus.WaitingConfirmation;
        ShipmentStatus nextStatus = ShipmentStatus.Processing;

        // Memanggil metode private menggunakan reflection
        boolean result = (boolean) method.invoke(controller, currentStatus, nextStatus);
        assertTrue(result, "Transisi status harus valid.");
    }

    @Test
    void testInvalidStatusTransitionUsingReflection() throws Exception {
        // Menggunakan reflection untuk mengakses metode private
        Method method = EditShipmentFormController.class.getDeclaredMethod("isValidStatusTransition", ShipmentStatus.class, ShipmentStatus.class);

        // Mengubah akses metode agar bisa dipanggil
        method.setAccessible(true);

        // Menguji transisi yang tidak valid
        ShipmentStatus currentStatus = ShipmentStatus.Processing;
        ShipmentStatus nextStatus = ShipmentStatus.WaitingConfirmation;

        // Memanggil metode private menggunakan reflection
        boolean result = (boolean) method.invoke(controller, currentStatus, nextStatus);
        assertFalse(result, "Transisi status tidak boleh mundur.");
    }
}
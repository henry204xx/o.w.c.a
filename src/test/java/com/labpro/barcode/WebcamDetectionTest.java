package com.labpro.barcode;

import com.github.sarxos.webcam.*;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class WebcamDetectionTest {

    @Test
    @Tag("optional")
    @Tag("webcam")
    void testDetectWebcam() {
        System.out.println("=== TEST: Detect Webcam ===");

        List<Webcam> webcams = Webcam.getWebcams();

        if (webcams.isEmpty()) {
            System.out.println("No webcam detected on this system.");
        } else {
            System.out.println("Webcam(s) detected:");
            webcams.forEach(cam -> System.out.println("- " + cam.getName()));
        }

        assertFalse(webcams.isEmpty(), "No webcam found.");
    }
}

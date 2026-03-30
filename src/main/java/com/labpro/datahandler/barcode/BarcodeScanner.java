package com.labpro.datahandler.barcode;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamPanel;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.labpro.controller.*;
import com.labpro.controller.components.Dimension;
import com.labpro.controller.factory.*;
import com.labpro.datahandler.*;
import com.labpro.enumeration.ParcelStatus;

import javax.swing.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

public class BarcodeScanner {
    private static IntegerIdFactory idFactory = new IntegerIdFactory();

    public static String scanStringFromBarcode(Webcam webcamInput) {
        Webcam webcam = webcamInput;
        if (webcam == null) {
            webcam = Webcam.getDefault();
            if (webcam == null){
                System.err.println("No default webcam detected");
                return null;
            }
        }

        webcam.open();

        WebcamPanel panel = new WebcamPanel(webcam);
        panel.setFPSDisplayed(true);
        panel.setMirrored(true);
        panel.setImageSizeDisplayed(true);

        JFrame window = new JFrame("Live Webcam Preview - Point Your Barcode");
        AtomicBoolean userClosedWindow = new AtomicBoolean(false);

        window.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                userClosedWindow.set(true);
            }
        });

        window.add(panel);
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.pack();
        window.setVisible(true);

        String resultText = null;

        try {
            while (true) {
                if (userClosedWindow.get()) {
                    System.out.println("Camera window closed by user. Cancelling scan.");
                    break;
                }

                BufferedImage image = webcam.getImage();
                if (image == null) continue;

                LuminanceSource source = new BufferedImageLuminanceSource(image);
                BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                try {
                    Result result = new MultiFormatReader().decode(bitmap, getDecodeHints());
                    java.awt.Toolkit.getDefaultToolkit().beep();
                    resultText = result.getText();
                    break;
                } catch (NotFoundException e) {
                    // keep scanning
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            SwingUtilities.invokeLater(() -> {
                panel.stop();
                window.dispose();
            });

            webcam.close();

            for (Thread t : Thread.getAllStackTraces().keySet()) {
                if (t.getName().startsWith("atomic-processor") || t.getName().startsWith("SwingWorker")) {
                    try {
                        t.interrupt();
                    } catch (Exception ignored) {}
                }
            }
        }

        return resultText;
    }

    public static String scanStringFromBarcode2() {
        Webcam webcam = Webcam.getDefault();
        if (webcam == null) {
            System.err.println("No default webcam detected");
            return null;
        }

        final AtomicReference<String> resultText = new AtomicReference<>(null);
        final CountDownLatch doneLatch = new CountDownLatch(1);

        try {
            if (webcam.isOpen()) {
                webcam.close();
            }
            webcam.open();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }

        SwingUtilities.invokeLater(() -> {
            WebcamPanel panel = new WebcamPanel(webcam);
            panel.setFPSDisplayed(true);
            panel.setMirrored(true);
            panel.setImageSizeDisplayed(true);

            JFrame window = new JFrame("Live Webcam Preview - Point Your Barcode");
            AtomicBoolean closed = new AtomicBoolean(false);

            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    closed.set(true);
                }
            });

            window.add(panel);
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            window.pack();
            window.setVisible(true);

            new Thread(() -> {
                try {
                    while (!closed.get()) {
                        BufferedImage image = webcam.getImage();
                        if (image == null) continue;

                        LuminanceSource source = new BufferedImageLuminanceSource(image);
                        BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                        try {
                            Result result = new MultiFormatReader().decode(bitmap, getDecodeHints());
                            java.awt.Toolkit.getDefaultToolkit().beep();
                            resultText.set(result.getText());
                            break;
                        } catch (NotFoundException ignored) {
                        }
                    }
                } finally {
                    SwingUtilities.invokeLater(() -> {
                        panel.stop();
                        window.dispose();
                    });

                    if (webcam.isOpen()) {
                        webcam.close();
                    }
                    doneLatch.countDown();
                }
            }).start();
        });

        try {
            doneLatch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return resultText.get();
    }


    public static Parcel scanParcelFromBarcode(Repository<Integer, Parcel> repo, Webcam webcamInput){
        String result = scanStringFromBarcode(webcamInput);
        if (result == null){
            System.out.println("Failed to parse parcel from barcode");
            return null;
        }

        return extractParcelFromString(repo, result);
    }

    public static Parcel scanParcelFromBarcode2(Repository<Integer, Parcel> repo, Webcam webcamInput){
        String result = scanStringFromBarcode2();
        if (result == null){
            System.out.println("Failed to parse parcel from barcode");
            return null;
        }

        return extractParcelFromString(repo, result);
    }

    private static Parcel extractParcelFromString(Repository<Integer, Parcel> repo, String result){
        if (result == null || result.isEmpty()) return null;

        String[] parts = result.split("\\|");
        if (parts.length != 5) return null;

        try {
            String itemType = parts[0];
            Integer length = Integer.parseInt(parts[1]);
            Integer width = Integer.parseInt(parts[2]);
            Integer height = Integer.parseInt(parts[3]);
            Integer weight = Integer.parseInt(parts[4]);
            Dimension dim = new Dimension(length, width, height);

            return ParcelFactory.createParcelFromRepo(repo, dim, weight, itemType, ParcelStatus.Unregistered);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Map<DecodeHintType, Object> getDecodeHints() {
        java.util.Map<DecodeHintType, Object> hints = new java.util.EnumMap<>(DecodeHintType.class);
        hints.put(DecodeHintType.TRY_HARDER, Boolean.TRUE); // improves reliability in noisy environments
        hints.put(DecodeHintType.POSSIBLE_FORMATS, java.util.List.of(
                BarcodeFormat.CODE_128,
                BarcodeFormat.EAN_13
        ));
        return hints;
    }

    public static void main(String[] args) {
        System.out.println("=== BARCODE CAMERA SCANNER ===");
        Repository<Integer, Parcel> repo = new Repository<>();
        repo.upsert(new Parcel(1, new Dimension(), 10, "Lamp", ParcelStatus.Unregistered));
        repo.upsert(new Parcel(2, new Dimension(), 10000, "T-rex", ParcelStatus.Unregistered));
        // String result = BarcodeScanner.scanStringFromBarcode(null);
        // Parcel result = BarcodeScanner.extractParcelFromString(repo, "Book|10|30|20|9009");
        Parcel result = BarcodeScanner.scanParcelFromBarcode(repo, null);
        if (result != null) {
            System.out.println("Scanned barcode: ");
            result.print();
        } else {
            System.out.println("No barcode detected or operation canceled.");
        }

        System.exit(0);
    }
}




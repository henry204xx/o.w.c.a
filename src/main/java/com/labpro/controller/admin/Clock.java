package com.labpro.controller.admin;

import javafx.application.Platform;
import javafx.scene.control.Label;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Clock implements Runnable {
    private final Label digitalClock;
    private volatile boolean running = true;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public Clock(Label digitalClock) {
        this.digitalClock = digitalClock;
        digitalClock.getStyleClass().add("digital-clock");
    }

    @Override
    public void run() {
        while (running) {
            String timeText = LocalDateTime.now().format(FORMATTER);
            Platform.runLater(() -> digitalClock.setText(timeText));

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    public void stopClock() {
        running = false;
    }
}

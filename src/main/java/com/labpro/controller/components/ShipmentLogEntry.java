package com.labpro.controller.components;

import com.labpro.enumeration.ShipmentStatus;

import java.time.LocalDateTime;

import static com.labpro.controller.components.TimeFormatter.*;

public class ShipmentLogEntry {
    private LocalDateTime time;
    private ShipmentStatus entryStatus;
    private String message;

    public ShipmentLogEntry(){
        time = DEFAULT_TIME;
        entryStatus = ShipmentStatus.WaitingConfirmation;
        message = "No message";
    }

    public ShipmentLogEntry(LocalDateTime t, ShipmentStatus ss, String m){
        time = t;
        entryStatus = ss;
        message = m;
    }

    // Getter
    public LocalDateTime getTime() { return time; }
    public ShipmentStatus getEntryStatus() { return entryStatus; }
    public String getMessage() { return message; }

    // Setter
    public void setTime(LocalDateTime time) { this.time = time; }
    public void setEntryStatus(ShipmentStatus entryStatus) { this.entryStatus = entryStatus; }
    public void setMessage(String message) { this.message = message; }

    // Print
    public void print(){
        System.out.println(time.format(DATE_TIME_FORMATTER) + " - " + entryStatus + " - " + message);
    }

    public boolean isDefault() {
        return time.equals(DEFAULT_TIME) &&
                entryStatus == ShipmentStatus.WaitingConfirmation &&
                "No message".equals(message);
    }
}

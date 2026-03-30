package com.labpro.controller.components;

import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

// LocalDateTime.of(int year, int month, int dayOfMonth, int hour, int minute, int second)
public class TimeFormatter {
    public static final LocalDateTime DEFAULT_TIME = LocalDateTime.of(2000, 1, 1, 0, 0, 0);
    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
}

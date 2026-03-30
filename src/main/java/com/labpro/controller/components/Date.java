package com.labpro.controller.components;

import java.util.Objects;

    public class Date {
        private Integer day;
        private Integer month;
        private Integer year;

    public Date(){
        day = 0;
        month = 0;
        year = 0;
    }

    public Date(Integer d, Integer m, Integer y){
        day = d;
        month = m;
        year = y;
    }

    // Getter
    public Integer getDay(){ return day; }
    public Integer getMonth(){ return month; }
    public String getMonthName() {
        try {
            return Month.fromNumber(month).getFormattedName();
        } catch (IllegalArgumentException e) {
            return "Invalid";
        }
    }
    public Integer getYear(){ return year; }

    // Setter
    public void setDay(Integer d){ day = d; } // TO DO: validate negative
    public void setMonth(Integer m){ month = m; }
    public void setMonthByName(String m) {
        try {
            Month enumMonth = Month.fromName(m);
            this.month = enumMonth.getNumber();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid month name: " + m);
        }
    }
    public void setYear(Integer y){ year = y; }

    // Print
    public void print(){
        System.out.println("DD-MM(M)-YYYY: " + day + "-" + month + "(" + Month.fromNumber(month) + ")-" + year);
    }

    @Override
    public String toString(){
        return (day + " " + getMonthName() + " " + year);
    }

    public boolean isDefault() {
        return day == 0 &&
                month == 0 &&
                year == 0;
    }

    private enum Month {
        JANUARY(1), FEBRUARY(2), MARCH(3), APRIL(4),
        MAY(5), JUNE(6), JULY(7), AUGUST(8),
        SEPTEMBER(9), OCTOBER(10), NOVEMBER(11), DECEMBER(12);

        private final Integer number;

        Month(Integer number) {
            this.number = number;
        }

        public Integer getNumber() {
            return number;
        }

        public String getFormattedName() {
            // Capitalize only the first letter
            String lowercase = name().toLowerCase();
            return Character.toUpperCase(lowercase.charAt(0)) + lowercase.substring(1);
        }

        public static Month fromNumber(Integer number) {
            for (Month m : values()) {
                if (Objects.equals(m.number, number)) return m;
            }
            throw new IllegalArgumentException("Invalid month number: " + number);
        }

        public static Month fromName(String name) {
            if (name == null || name.isEmpty()) {
                throw new IllegalArgumentException("Month name cannot be null or empty");
            }

            String cleaned = name.trim().toLowerCase();

            for (Month m : values()) {
                if (m.name().toLowerCase().startsWith(cleaned)) {
                    return m;
                }
            }

            throw new IllegalArgumentException("Invalid month name: " + name);
        }
    }
}
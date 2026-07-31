package com.transport.co2.domain.enums;

public enum Shift {
    DAY("Day", "0700", "1500", 480, "Heure de pointe (matin)"),
    EVENING("Evening", "1500", "2300", 480, "Trafic de l'apres-midi"),
    NIGHT("Night", "2300", "1500", 480, "Circulation fluide");

    private final String label;
    private final String shiftStart;
    private final String shiftEnd;
    private final int durationMinutes;
    private final String trafficCondition;

    Shift(String label, String shiftStart, String shiftEnd, int durationMinutes, String trafficCondition) {
        this.label = label;
        this.shiftStart = shiftStart;
        this.shiftEnd = shiftEnd;
        this.durationMinutes = durationMinutes;
        this.trafficCondition = trafficCondition;
    }

    public String getLabel() {
        return label;
    }

    public String getShiftStart() {
        return shiftStart;
    }

    public String getShiftEnd() {
        return shiftEnd;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public String getTrafficCondition() {
        return trafficCondition;
    }

    public static Shift fromWindow(String shiftStart, String shiftEnd) {
        for (Shift shift : values()) {
            if (shift.shiftStart.equals(shiftStart) && shift.shiftEnd.equals(shiftEnd)) {
                return shift;
            }
        }
        return null;
    }
}

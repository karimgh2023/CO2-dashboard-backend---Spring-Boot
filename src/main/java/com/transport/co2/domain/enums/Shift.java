package com.transport.co2.domain.enums;

public enum Shift {
    NIGHT("Night", "Circulation fluide"),
    AFTERNOON("Afternoon", "Trafic de l'apres-midi"),
    MORNING("Morning", "Heure de pointe (matin)");

    private final String label;
    private final String trafficCondition;

    Shift(String label, String trafficCondition) {
        this.label = label;
        this.trafficCondition = trafficCondition;
    }

    public String getLabel() {
        return label;
    }

    public String getTrafficCondition() {
        return trafficCondition;
    }
}

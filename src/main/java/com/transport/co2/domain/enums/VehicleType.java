package com.transport.co2.domain.enums;

public enum VehicleType {
    STANDARD_BUS("Bus standard", 50),
    MINI_BUS("Minibus", 20);

    private final String label;
    private final int defaultCapacity;

    VehicleType(String label, int defaultCapacity) {
        this.label = label;
        this.defaultCapacity = defaultCapacity;
    }

    public String getLabel() {
        return label;
    }

    public int getDefaultCapacity() {
        return defaultCapacity;
    }
}

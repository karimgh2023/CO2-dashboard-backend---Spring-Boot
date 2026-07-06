package com.transport.co2.domain.enums;

public enum VehicleType {
    BUS_35("Bus 35 places", 35),
    BUS_50("Bus 50 places", 50);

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

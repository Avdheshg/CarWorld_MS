package com.carworld.catalog.model;

public enum VehicleCondition {
    NEW, USED;

    public static VehicleCondition fromPath(String value) {
        try {
            return valueOf(value.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Condition must be 'new' or 'used'");
        }
    }
}

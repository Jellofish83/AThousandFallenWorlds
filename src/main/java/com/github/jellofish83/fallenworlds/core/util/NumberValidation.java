package com.github.jellofish83.fallenworlds.core.util;

public final class NumberValidation {
    private NumberValidation() {}

    public static void requireNonNegative(double value, String name) {
        if(!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + " must be finite and non negative");
        }
    }

    public static void requirePositive(double value, String name) {
        if(!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and positive");
        }
    }

    public static void requireFraction(double value, String name) {
        requireRange(value, 0.0, 1.0, name);
    }

    public static void requireRange(double value, double min, double max, String name) {
        if(!Double.isFinite(min) || !Double.isFinite(max) || min > max) {
            throw new IllegalArgumentException(name + " is out of range");
        }

        if(!Double.isFinite(value) || value < min || value > max) {
            throw new IllegalArgumentException(name + " need to be between " + min + " and " + max);
        }
    }
}

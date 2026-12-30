package com.github.jellofish83.fallenworlds.combat.defense;

public class DefenseCalculator {
    /*
    This class uses some formulas to calculate for defense and uses a balancing constant rather than hardcoding it

    ED = D(1 - min(P, Pm))
    DR = ED / (ED + K)
    Df = Dr(1 - DR)
    EHP = HP(1 + (ED / K))

    Where
    ED - effective defense
    D - Defense
    P - penetration
    Pm - max penetration
    DR - damage reduction
    Df - final defense
    Dr - raw defense
    EHP - effective HP
    K - a constant
     */
    private DefenseCalculator() {

    }

    public static double effectiveDefense(double defense, double penetration, double penetrationCap) {
        requireNonNegative(defense, "Defense");
        requireNonNegative(penetration, "Penetration");
        requireNonFraction(penetrationCap, "Penetration cap");

        double cappedPenetration = Math.min(penetration, penetrationCap);

        return defense * (1.0 - cappedPenetration);
    }

    public static double damageReduction(double effectiveDefense, double balancingConstant) {
        requireNonNegative(effectiveDefense, "Effective defense");
        requirePositive(balancingConstant, "Balancing constant");

        return effectiveDefense / (effectiveDefense + balancingConstant);
    }

    public static double applyDefense(double damage, double effectiveDefense, double balancingConstant) {
        requireNonNegative(damage, "Damage");

        double reduction = damageReduction(effectiveDefense, balancingConstant);

        return damage * (1.0 - reduction);
    }

    public static double effectiveHealth(double health, double effectiveDefense, double balancingConstant) {
        requireNonNegative(health, "Health");
        requireNonNegative(effectiveDefense, "Effective defense");
        requirePositive(balancingConstant, "Balancing constant");

        return health * (1.0 + effectiveDefense / balancingConstant);
    }

    // A helper method checking whether the value is finite or negative. It cannot be infinite or negative
    public static void requireNonNegative(double value, String name) {
        if(!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException(name + "must be finite and positive");
        }
    }

    // Same thing as requireNonNegative, but that one checks for negative and this one check for whether the value is positive (cannot be less than or equal to 0)
    public static void requirePositive(double value, String name) {
        if(!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + "must be finite and positive");
        }
    }

    // Check if value is finite and whether it's between 0 and 1
    public static void requireNonFraction(double value, String name) {
        if(!Double.isFinite(value) || value < 0.0 || value > 1.0) {
            throw new IllegalArgumentException(name + "must between 0.0 and 1.0");
        }
    }
}

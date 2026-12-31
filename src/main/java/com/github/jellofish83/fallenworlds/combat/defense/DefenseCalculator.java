package com.github.jellofish83.fallenworlds.combat.defense;

import static com.github.jellofish83.fallenworlds.core.util.NumberValidation.*;

public final class DefenseCalculator {
    /*
    This class uses some formulas to calculate for defense and uses a balancing constant rather than hardcoding it

    ED = D(1 - min(P, Pm))
    DR = ED / (ED + K)
    Df = Dr(1 - DR)
    EHP = HP(1 + (ED / K))

    Where
    ED - Effective defense
    D - Original defense
    P - Total armor penetration
    Pm - Maximum permitted penetration
    DR - Damage reduction
    Df - Final damage
    Dr - Raw incoming damage
    EHP - Effective health
    HP - Original health
    K - Defense balancing constant
     */
    private DefenseCalculator() {

    }

    public static double effectiveDefense(double defense, double penetration, double penetrationCap) {
        requireNonNegative(defense, "Defense");
        requireNonNegative(penetration, "Penetration");
        requireFraction(penetrationCap, "Penetration cap");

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
}

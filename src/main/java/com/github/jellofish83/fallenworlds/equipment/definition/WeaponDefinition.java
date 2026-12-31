package com.github.jellofish83.fallenworlds.equipment.definition;

import static com.github.jellofish83.fallenworlds.core.util.NumberValidation.*;

public record WeaponDefinition(double attackDamage, double attackSpeed, double armorPenetration, double criticalChance, double criticalMultiplier) {
    public WeaponDefinition {
        requireNonNegative(attackDamage, "Attack damage");
        requirePositive(attackSpeed, "Attack speed");
        requireFraction(armorPenetration, "Armor penetration");
        requireFraction(criticalChance, "Critical chance");
        requirePositive(criticalMultiplier, "Critical multiplier");

        if(criticalMultiplier < 1.0) {
            throw new IllegalArgumentException("Crit mult cannot be lower than 1");
        }
    }
}

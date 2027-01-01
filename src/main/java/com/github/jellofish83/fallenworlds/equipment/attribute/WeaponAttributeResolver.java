package com.github.jellofish83.fallenworlds.equipment.attribute;

import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;

// Turns the weapon's baseline stats to Minecraft modifiers
public class WeaponAttributeResolver {
    // The following constants are player base stats
    private static final double BASE_ATTACK_DAMAGE = 1.0;
    private static final double BASE_ATTACK_SPEED = 4.0;

    private WeaponAttributeResolver() {}

    // Calculate additive damage modifier. Ex: base = 1, desired damage = 10 -> modifier = 9
    public static double attackDamageModifier(WeaponDefinition definition) {
        return definition.attackDamage() - BASE_ATTACK_DAMAGE;
    }

    // Calculate additive attack speed modifier
    public static double attackSpeedModifier(WeaponDefinition definition) {
        return definition.attackSpeed() - BASE_ATTACK_SPEED;
    }
}

package com.github.jellofish83.fallenworlds.combat.defense;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class DefenseCalculatorTest {
    private static final double EPSILON = 0.000001;

    @Test
    void zeroDefenseDoesNotReduceDamage() {
        double result = DefenseCalculator.applyDefense(100.0, 0.0, 100.0);
        assertEquals(100.0, result, EPSILON);
    }

    @Test
    void equalDefenseAndConstantReduceDamageByHalf() {
        double result = DefenseCalculator.applyDefense(100.0, 100.0, 100.0);
        assertEquals(50.0, result, EPSILON);
    }

    @Test
    void penetrationReducesDefense() {
        double result = DefenseCalculator.effectiveDefense(200.0, 0.25, 0.5);
        assertEquals(150.0, result, EPSILON);
    }

    @Test
    void penetrationCannotExceedCap() {
        double result = DefenseCalculator.effectiveDefense(200.0, 0.8, 0.3);
        assertEquals(140.0, result, EPSILON);
    }

    @Test
    void documentedExampleDamageIsCorrect() {
        double defense = DefenseCalculator.effectiveDefense(200.0, 0.25, 0.5);
        double damage = DefenseCalculator.applyDefense(234.0, defense, 100.0);
        assertEquals(93.6, damage, EPSILON);
    }

    @Test
    void effectiveHealthMatchesDesignDocument() {
        double result = DefenseCalculator.effectiveHealth(200.0, 150.0, 100.0);
        assertEquals(500.0, result, EPSILON);
    }

    @Test
    void negativeDefenseIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> DefenseCalculator.damageReduction(-10.0, 100.0));
    }

    @Test
    void zeroBalancingConstantIsRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                DefenseCalculator.damageReduction(100.0, 0.0));
    }

    @Test
    void invalidNumericalInputsAreRejected() {
        assertThrows(IllegalArgumentException.class, () ->
                        DefenseCalculator.applyDefense(Double.NaN, 100.0, 100.0));
    }
}

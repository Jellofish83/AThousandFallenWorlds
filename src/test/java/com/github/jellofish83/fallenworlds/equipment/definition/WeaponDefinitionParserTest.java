package com.github.jellofish83.fallenworlds.equipment.definition;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeaponDefinitionParserTest {

    @Test
    void validWeaponLoadsCorrectly() {

        String json = """
                {
                  "format_version": 1,
                  "attributes": {
                    "attack_damage": 25.0,
                    "attack_speed": 0.8,
                    "armor_penetration": 0.2
                  }
                }
                """;

        WeaponDefinition weapon =
                WeaponDefinitionParser.parse(
                        JsonParser.parseString(json)
                );

        assertEquals(25.0, weapon.attackDamage());
        assertEquals(0.8, weapon.attackSpeed());
        assertEquals(0.2, weapon.armorPenetration());
    }

    @Test
    void optionalPropertiesReceiveDefaults() {

        String json = """
                {
                  "format_version": 1,
                  "attributes": {
                    "attack_damage": 10.0,
                    "attack_speed": 1.0
                  }
                }
                """;

        WeaponDefinition weapon =
                WeaponDefinitionParser.parse(
                        JsonParser.parseString(json)
                );

        assertEquals(0.0, weapon.armorPenetration());
        assertEquals(0.0, weapon.criticalChance());
        assertEquals(1.5, weapon.criticalMultiplier());
    }

    @Test
    void negativeDamageIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new WeaponDefinition(
                        -10.0,
                        1.0,
                        0.0,
                        0.0,
                        1.5
                )
        );
    }

    @Test
    void criticalChanceAboveOneIsRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new WeaponDefinition(
                        10.0,
                        1.0,
                        0.0,
                        1.5,
                        1.5
                )
        );
    }

    @Test
    void missingDamageIsRejected() {

        String json = """
                {
                  "format_version": 1,
                  "attributes": {
                    "attack_speed": 1.0
                  }
                }
                """;

        assertThrows(
                JsonParseException.class,
                () -> WeaponDefinitionParser.parse(
                        JsonParser.parseString(json)
                )
        );
    }

    @Test
    void unknownPropertyIsRejected() {

        String json = """
                {
                  "format_version": 1,
                  "attributes": {
                    "attack_damage": 10.0,
                    "attack_speed": 1.0,
                    "armor_penatration": 0.2
                  }
                }
                """;

        assertThrows(
                JsonParseException.class,
                () -> WeaponDefinitionParser.parse(
                        JsonParser.parseString(json)
                )
        );
    }

    @Test
    void unsupportedVersionIsRejected() {

        String json = """
                {
                  "format_version": 999,
                  "attributes": {
                    "attack_damage": 10.0,
                    "attack_speed": 1.0
                  }
                }
                """;

        assertThrows(
                JsonParseException.class,
                () -> WeaponDefinitionParser.parse(
                        JsonParser.parseString(json)
                )
        );
    }
}
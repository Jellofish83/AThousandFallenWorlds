package com.github.jellofish83.fallenworlds.equipment.definition;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

import java.util.Set;

public class WeaponDefinitionParser {
    /*
    A JSON deserializer that turns weapon data files into a WeaponDefinition record
    A valid JSON file looks like this:

            {
                "format_version": 1.0,

                "attributes": {
                    "attack_damage": 12.0,
                    "attack_speed": 1.6,
                    "armor_penetration": 0.01, <- Optional (defaults to 0.0)
                    "critical_chance": 0.288, <- Optional (defaults to 0.0)
                    "critical_multiplier": 2.541 <- Optional (defaults to 1.5)
                }
            }
     */

    // Allowed top level keys in the JSON file
    private static final Set<String> ROOT_FIELDS = Set.of("format_version", "attributes");
    // Allowed keys inside attributes object
    private static final Set<String> ATTRIBUTE_FIELDS =
            Set.of("attack_damage", "attack_speed", "armor_penetration", "critical_chance", "critical_multiplier");

    private WeaponDefinitionParser() {}

    // Exceptions are for me to make my life easier
    // For instance, if armor_penatration was accidentally typed instead of armor_penetration, an exception can be thrown
    public static WeaponDefinition parse(JsonElement element) {
        if(element == null || !element.isJsonObject()) {
            throw new JsonParseException("Weapon definition must be JSON format");
        }

        JsonObject root = element.getAsJsonObject();
        validateFields(root, ROOT_FIELDS);

        double formatVersion = requiredNumber(root, "format_version");

        if(formatVersion != 1.0) {
            throw new JsonParseException("Unsupported weapon format version: " + formatVersion);
        }

        JsonElement attributesElement = root.get("attributes");

        if(attributesElement == null || !attributesElement.isJsonObject()) {
            throw new JsonParseException("Weapon definition need attribute object");
        }

        JsonObject attributes = attributesElement.getAsJsonObject();
        validateFields(attributes, ATTRIBUTE_FIELDS);

        return new WeaponDefinition(requiredNumber(attributes, "attack_damage"),
                requiredNumber(attributes, "attack_speed"), optionalNumber(attributes, "armor_penetration", 0.0),
                optionalNumber(attributes, "critical_chance", 0.0), optionalNumber(attributes, "critical_multiplier", 1.5));
    }

    private static double requiredNumber(JsonObject object, String key) {
        JsonElement element = object.get(key);

        if(element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
            throw new JsonParseException("Missing/invalid number: " + key);
        }

        double value = element.getAsDouble();

        if(!Double.isFinite(value)) {
            throw new JsonParseException("Value need to be finite: " + key);
        }

        return value;
    }

    private static double optionalNumber(JsonObject object, String key, double defaultValue) {
        if(!object.has(key)) {
            return defaultValue;
        }

        return requiredNumber(object, key);
    }

    private static void validateFields(JsonObject object, Set<String> allowedFields) {
        for(String key : object.keySet()) {
            if(!allowedFields.contains(key)) {
                throw new JsonParseException("Unknown property: " + key);
            }
        }
    }
}

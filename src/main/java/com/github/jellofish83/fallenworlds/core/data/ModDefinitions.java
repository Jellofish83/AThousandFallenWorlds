package com.github.jellofish83.fallenworlds.core.data;

import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinitionParser;
import net.minecraftforge.event.AddReloadListenerEvent;

public final class ModDefinitions {
    public static final JsonDefinitionLoader<WeaponDefinition> WEAPONS =
            new JsonDefinitionLoader<>("atfw/weapons", WeaponDefinitionParser::parse);

    private ModDefinitions() {}

    public static void registerReloadListeners(AddReloadListenerEvent event) {
        event.addListener(WEAPONS);
    }
}

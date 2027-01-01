package com.github.jellofish83.fallenworlds.core.registry;

import com.github.jellofish83.fallenworlds.FallenWorlds;
import com.github.jellofish83.fallenworlds.player.classsystem.PlayerClass;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.EnumMap;
import java.util.Map;

public class ModItemTags {
    // Assigning tags to the weapons, armor, and other things so that it's easier to identify
    // This just creates tags, but to add items to that tag, JSON will be needed based on the path specified
    private static final Map<PlayerClass, TagKey<Item>> WEAPONS = new EnumMap<>(PlayerClass.class);
    private static final Map<PlayerClass, TagKey<Item>> ARMOR = new EnumMap<>(PlayerClass.class);
    public static final TagKey<Item> BOBA_AMMO = create("ammo/boba");
    public static final TagKey<Item> QI_WEAPONS = create("weapon_types/qi");
    public static final TagKey<Item> ENERGY_WEAPONS = create("weapon_types/energy");
    public static final TagKey<Item> HEAVY_MELEE_WEAPONS = create("weapon_types/heavy_melee");

    static {
        // Creates a tag identifier for each class
        for (PlayerClass playerClass : PlayerClass.values()) {
            WEAPONS.put(
                    playerClass,
                    create("weapons/" + playerClass.getId())
            );
            ARMOR.put(
                    playerClass,
                    create("armor/" + playerClass.getId())
            );
        }
    }

    private ModItemTags() {
    }

    private static TagKey<Item> create(String path) {
        return ItemTags.create(
                new ResourceLocation(
                        FallenWorlds.MOD_ID,
                        path
                )
        );
    }

    public static TagKey<Item> weapon(PlayerClass playerClass) {
        return WEAPONS.get(playerClass);
    }

    public static TagKey<Item> armor(PlayerClass playerClass) {
        return ARMOR.get(playerClass);
    }
}

package com.github.jellofish83.fallenworlds.core.registry;

import com.github.jellofish83.fallenworlds.FallenWorlds;
import com.github.jellofish83.fallenworlds.equipment.weapon.ModMeleeWeaponItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, FallenWorlds.MOD_ID);

    public static final RegistryObject<Item> BOBA =
            ITEMS.register("boba", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CAPICUA_STARCH =
            ITEMS.register("capicua_starch", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> CASSAVA_ROOT =
            ITEMS.register("cassava_root", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WARHAMMER =
            ITEMS.register("warhammer", () -> new ModMeleeWeaponItem(Tiers.IRON, new Item.Properties()));

    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(BOBA);
        }

        if(event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(CAPICUA_STARCH);
        }

        if(event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(CASSAVA_ROOT);
        }

        if(event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(WARHAMMER);
        }
    }
    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}

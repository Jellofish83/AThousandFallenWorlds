package com.github.jellofish83.fallenworlds;

import com.github.jellofish83.fallenworlds.core.command.ModCommands;
import com.github.jellofish83.fallenworlds.core.data.ModDefinitions;
import com.github.jellofish83.fallenworlds.core.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(FallenWorlds.MOD_ID)
public class FallenWorlds {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "atfw";
    // Directly reference a slf4j logger
    private static final Logger LOGGER = LogUtils.getLogger();

    public FallenWorlds() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.register(eventBus);

        eventBus.addListener(ModItems::addCreative);

        MinecraftForge.EVENT_BUS.addListener(ModDefinitions::registerReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(ModCommands::register);
    }
}

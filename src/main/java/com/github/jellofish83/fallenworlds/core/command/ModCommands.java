package com.github.jellofish83.fallenworlds.core.command;

import com.github.jellofish83.fallenworlds.core.data.ModDefinitions;
import com.github.jellofish83.fallenworlds.core.registry.ModItemTags;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;
import com.github.jellofish83.fallenworlds.player.classsystem.PlayerClass;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Optional;

public class ModCommands {
    private ModCommands() {}

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("atfw")
                .then(Commands.literal("debug").requires(source -> source.hasPermission(2))
                        .then(Commands.literal("weapons").executes(context -> listWeapons(context.getSource())))
                        .then(Commands.literal("weapon")
                                .then(Commands.argument("id", ResourceLocationArgument.id())
                                        .suggests((context, builder) ->
                                                SharedSuggestionProvider.suggestResource(ModDefinitions.WEAPONS.ids(), builder))
                                                .executes(context ->
                                                        inspectWeapon(context.getSource(), ResourceLocationArgument.getId(context, "id")))))
                        .then(Commands.literal("held").executes(context -> inspectHeldItem(context.getSource())))));
    }

    private static int listWeapons(CommandSourceStack source) {
        int count = ModDefinitions.WEAPONS.size();
        source.sendSuccess(() -> Component.literal("Loaded weapon definitions: " + count), false);

        return count;
    }

    private static int inspectWeapon(CommandSourceStack source, ResourceLocation id) {
        Optional<WeaponDefinition> optional = ModDefinitions.WEAPONS.get(id);

        if(optional.isEmpty()) {
            source.sendFailure(Component.literal("Unknown weapon definitions: " + id));

            return 0;
        }

        WeaponDefinition weapon = optional.get();
        source.sendSuccess(() -> Component.literal("Weapon: " + id
                + "\nDamage: " + weapon.attackDamage() + "\nAttack Speed: " + weapon.attackSpeed()
                + "\nArmor Penetration: " + weapon.armorPenetration() * 100 + "%"
                + "\nCritical Chance: " + weapon.criticalChance() * 100 + "%"
                + "\nCritical Multiplier: " + weapon.criticalMultiplier()), false);

        return 1;
    }

    private static int inspectHeldItem(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack itemStack = player.getMainHandItem();
        Item item = itemStack.getItem();

        source.sendSuccess(() -> Component.literal("Item: " + itemStack), false);

        if(itemStack.isEmpty()) {
            source.sendFailure(Component.literal("Player is not holding a weapon"));
            return 0;
        }

        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        int remainingDurability = itemStack.getMaxDamage() - itemStack.getDamageValue();

        source.sendSuccess(() -> Component.literal("Registry ID: " + id + "\nDurability: " + remainingDurability), false);

        if(itemStack.getTag().equals(PlayerClass.WARRIOR)) {
            source.sendSuccess(() -> Component.literal("Warrior Weapon: true"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Warrior Weapon: false"), false);
        }

        if(itemStack.getTag().equals(PlayerClass.MAGE)) {
            source.sendSuccess(() -> Component.literal("Mage Weapon: true"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Mage Weapon: false"), false);
        }

        if(itemStack.is(ModItemTags.HEAVY_MELEE_WEAPONS)) {
            source.sendSuccess(() -> Component.literal("Heavy Melee: true"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Heavy Melee: false"), false);
        }

        if(itemStack.is(ModItemTags.ENERGY_WEAPONS)) {
            source.sendSuccess(() -> Component.literal("Energy Weapon: true"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Energy Weapon: false"), false);
        }

        if(itemStack.is(ModItemTags.QI_WEAPONS)) {
            source.sendSuccess(() -> Component.literal("Qi Weapon: true"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Qi Weapon: false"), false);
        }

        if(ModDefinitions.WEAPONS.contains(id)) {
            source.sendSuccess(() -> Component.literal("Weapon Definition: found"), false);
        } else {
            source.sendSuccess(() -> Component.literal("Weapon Definition: not found"), false);
        }

        return 1;
    }
}

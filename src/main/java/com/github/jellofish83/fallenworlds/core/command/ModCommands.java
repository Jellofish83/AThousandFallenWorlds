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

        if (itemStack.isEmpty()) {
            source.sendFailure(Component.literal("You are not holding an item"));

            return 0;
        }

        Item item = itemStack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);

        if (id == null) {
            source.sendFailure(Component.literal("Unable to retrieve item registry ID."));

            return 0;
        }

        StringBuilder message = new StringBuilder();

        message.append("[ATFW] Held Item Information");
        message.append("\nItem: ").append(itemStack.getHoverName().getString());
        message.append("\nRegistry ID: ").append(id);
        message.append("\nCount: ").append(itemStack.getCount());

        if (itemStack.isDamageableItem()) {
            int maximumDurability = itemStack.getMaxDamage();
            int remainingDurability = maximumDurability - itemStack.getDamageValue();

            message.append("\nDurability: ").append(remainingDurability).append(" / ").append(maximumDurability);
        } else {
            message.append("\nDurability: N/A");
        }

        message.append("\n\nClass Type");

        for (PlayerClass playerClass : PlayerClass.values()) {
            boolean compatible = itemStack.is(ModItemTags.weapon(playerClass));

            message.append("\n").append(playerClass.getId()).append(": ").append(compatible);
        }

        message.append("\n\nWeapon Type");

        message.append("\nHeavy Melee: ").append(itemStack.is(ModItemTags.HEAVY_MELEE_WEAPONS));
        message.append("\nEnergy Weapon: ").append(itemStack.is(ModItemTags.ENERGY_WEAPONS));
        message.append("\nQi Weapon: ").append(itemStack.is(ModItemTags.QI_WEAPONS));
        source.sendSuccess(() -> Component.literal(message.toString()), false);

        return 1;
    }
}

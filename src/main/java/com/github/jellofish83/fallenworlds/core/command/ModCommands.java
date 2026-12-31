package com.github.jellofish83.fallenworlds.core.command;

import com.github.jellofish83.fallenworlds.core.data.ModDefinitions;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinitionParser;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.RegisterCommandsEvent;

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
                                                        inspectWeapon(context.getSource(), ResourceLocationArgument.getId(context, "id")))))));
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
}

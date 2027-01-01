package com.github.jellofish83.fallenworlds.core.command;

import com.github.jellofish83.fallenworlds.core.data.ModDefinitions;
import com.github.jellofish83.fallenworlds.core.registry.ModItemTags;
import com.github.jellofish83.fallenworlds.core.util.NumberFormatting;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;
import com.github.jellofish83.fallenworlds.player.classsystem.PlayerClass;
import com.google.common.collect.Multimap;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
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
                        .then(Commands.literal("held").executes(context -> inspectHeldItem(context.getSource())))
                        .then(Commands.literal("attributes").executes(context -> inspectAttributes(context.getSource())))
                        .then(Commands.literal("modifiers").executes(context -> inspectModifiers(context.getSource())))));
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
            source.sendFailure(Component.translatable("command.atfw.debug.held.empty"));
            return 0;
        }

        Item item = itemStack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);

        if (id == null) {
            source.sendFailure(Component.translatable("command.atfw.debug.held.no_id"));
            return 0;
        }

        MutableComponent message = Component.empty();

        message.append(Component.translatable("command.atfw.debug.held.header")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        // Passing itemStack.getHoverName() directly preserves the item's own localization & rarity color
        message.append("\n").append(Component.translatable("command.atfw.debug.held.item", itemStack.getHoverName()));
        message.append("\n").append(Component.translatable("command.atfw.debug.held.id", id.toString()));
        message.append("\n").append(Component.translatable("command.atfw.debug.held.count", itemStack.getCount()));

        if (itemStack.isDamageableItem()) {
            int maximumDurability = itemStack.getMaxDamage();
            int remainingDurability = maximumDurability - itemStack.getDamageValue();
            message.append("\n").append(Component.translatable("command.atfw.debug.held.durability", remainingDurability, maximumDurability));
        } else {
            message.append("\n").append(Component.translatable("command.atfw.debug.held.durability.na"));
        }

        message.append("\n\n").append(Component.translatable("command.atfw.debug.held.class_header"));

        for (PlayerClass playerClass : PlayerClass.values()) {
            boolean compatible = itemStack.is(ModItemTags.weapon(playerClass));
            Component className = Component.translatable(playerClass.getTranslationKey());
            Component status = Component.translatable(compatible ? "command.atfw.common.true" : "command.atfw.common.false");

            message.append("\n").append(Component.translatable("command.atfw.debug.held.entry", className, status));
        }

        message.append("\n\n").append(Component.translatable("command.atfw.debug.held.weapon_type_header"));

        appendTagLine(message, "command.atfw.weapon_type.heavy_melee", itemStack.is(ModItemTags.HEAVY_MELEE_WEAPONS));
        appendTagLine(message, "command.atfw.weapon_type.energy", itemStack.is(ModItemTags.ENERGY_WEAPONS));
        appendTagLine(message, "command.atfw.weapon_type.qi", itemStack.is(ModItemTags.QI_WEAPONS));

        source.sendSuccess(() -> message, false);

        return 1;
    }

    private static void appendTagLine(MutableComponent message, String typeKey, boolean matches) {
        Component typeName = Component.translatable(typeKey);
        Component status = Component.translatable(matches ? "command.atfw.common.true" : "command.atfw.common.false");
        message.append("\n").append(Component.translatable("command.atfw.debug.held.entry", typeName, status));
    }

    private static int inspectAttributes(CommandSourceStack source) throws CommandSyntaxException{
        ServerPlayer player = source.getPlayerOrException();
        MutableComponent message = Component.empty();

        message.append(Component.translatable("command.atfw.debug.attributes.header")
                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));

        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();

        message.append("\n\n")
                .append(Component.translatable("command.atfw.debug.attributes.health", NumberFormatting.format(currentHealth), NumberFormatting.format(maxHealth)));

        double baseAttackDamage = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
        double currentAttackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);

        message.append("\n").append(Component.translatable("command.atfw.debug.attributes.attack_damage")).append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.base_damage", NumberFormatting.format(baseAttackDamage)));
        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.current_damage", NumberFormatting.format(currentAttackDamage)));

        double baseAttackSpeed = player.getAttributeBaseValue(Attributes.ATTACK_SPEED);
        double currentAttackSpeed = player.getAttributeValue(Attributes.ATTACK_SPEED);

        message.append("\n").append(Component.translatable("command.atfw.debug.attributes.attack_speed")).append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.base_attack_speed", NumberFormatting.format(baseAttackSpeed)));
        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.current_attack_speed", NumberFormatting.format(currentAttackSpeed)));

        double currentArmor = player.getAttributeValue(Attributes.ARMOR);

        message.append("\n").append(Component.translatable("command.atfw.debug.attributes.armor", NumberFormatting.format(currentArmor)));

        double currentArmorToughness = player.getAttributeValue(Attributes.ARMOR_TOUGHNESS);

        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.armor_toughness", NumberFormatting.format(currentArmorToughness)));

        double currentKBResistance = player.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);

        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.knockback_resistance", NumberFormatting.percentage(currentKBResistance)));

        double currentSpeed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);

        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.speed", NumberFormatting.format(currentSpeed, 4)));

        double currentLuck = player.getAttributeValue(Attributes.LUCK);

        message.append("\n")
                .append(Component.translatable("command.atfw.debug.attributes.luck", NumberFormatting.format(currentLuck)));

        source.sendSuccess(() -> message, false);

        return 1;
    }

    private static int inspectModifiers(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ItemStack itemStack = player.getMainHandItem();

        if(itemStack.isEmpty()) {
            source.sendFailure(Component.translatable("command.atfw.debug.modifiers.empty_hand"));

            return 0;
        }

        Multimap<Attribute, AttributeModifier> modifiers = itemStack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        MutableComponent message = Component.empty();
        Item item = itemStack.getItem();
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
        EquipmentSlot slot = EquipmentSlot.MAINHAND;

        message.append(Component.translatable("command.atfw.debug.modifiers.header").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        message.append("\n\n").append(Component.translatable("command.atfw.debug.modifiers.held_item", id));
        message.append("\n").append(Component.translatable("command.atfw.debug.modifiers.equipment_slot", slot.getName()));

        if(modifiers.isEmpty()) {
            source.sendSuccess(() ->
                    Component.translatable("command.atfw.debug.modifiers.no_modifiers"), false);

            return 1;
        }

        // Get all attribute/modifier pair
        for(Map.Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            Attribute attribute = entry.getKey();
            AttributeModifier attributeModifier = entry.getValue();
            Component attributeName = Component.translatable(attribute.getDescriptionId());

            message.append("\n\n")
                    .append(Component.translatable("command.atfw.debug.modifiers.attribute_name", attributeName));
            message.append("\n")
                    .append(Component.translatable("command.atfw.debug.modifiers.attribute_modifier", attributeModifier.getName()));
            message.append("\n")
                    .append(Component.translatable("command.atfw.debug.modifiers.modifier_amount", NumberFormatting.format(attributeModifier.getAmount())));
            message.append("\n")
                    .append(Component.translatable("command.atfw.debug.modifiers.operation", attributeModifier.getOperation()));
        }

        source.sendSuccess(() -> message, false);

        return 1;
    }
}

package com.github.jellofish83.fallenworlds.equipment.weapon;

import com.github.jellofish83.fallenworlds.core.data.ModDefinitions;
import com.github.jellofish83.fallenworlds.equipment.attribute.WeaponAttributeResolver;
import com.github.jellofish83.fallenworlds.equipment.definition.WeaponDefinition;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.registries.ForgeRegistries;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

// Base class for data driven mod weapons
public class ModMeleeWeaponItem extends SwordItem {
    public ModMeleeWeaponItem(Tier tier, Item.Properties properties) {
        super(tier, 0, 0.0F, properties);
    }

    // Get the JSON definition associated with this item
    private Optional<WeaponDefinition> getWeaponDefinition() {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(this); // "this" refers to the registered ModMeleeWeaponItem

        if(id == null) {
            return Optional.empty();
        }

        return ModDefinitions.WEAPONS.get(id);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack itemStack) {
        if(slot != EquipmentSlot.MAINHAND) {
            return ImmutableMultimap.of();
        }

        Optional<WeaponDefinition> optional = getWeaponDefinition();

        if(optional.isEmpty()) {
            return ImmutableMultimap.of();
        }

        WeaponDefinition definition = optional.get();
        double damageModifier = WeaponAttributeResolver.attackDamageModifier(definition);
        double speedModifier = WeaponAttributeResolver.attackSpeedModifier(definition);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();

        // Supply weapon's attack modifier
        builder.put(Attributes.ATTACK_DAMAGE,
                new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "ATFW Weapon Damage",
                        damageModifier, AttributeModifier.Operation.ADDITION));
        // Supply weapon's attack speed modifier
        builder.put(Attributes.ATTACK_SPEED,
                new AttributeModifier(BASE_ATTACK_SPEED_UUID, "ATFW Weapon Speed",
                        speedModifier, AttributeModifier.Operation.ADDITION));

        return builder.build();
    }
}

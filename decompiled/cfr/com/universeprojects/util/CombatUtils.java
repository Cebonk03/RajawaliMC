/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import com.google.common.collect.Maps;
import com.universeprojects.util.legacy.combat.LegacyDamageMapping;
import java.util.Collection;
import java.util.EnumMap;
import java.util.OptionalDouble;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import org.apache.commons.lang3.mutable.MutableFloat;

public class CombatUtils {
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static transient /* synthetic */ String EryRuqYKpo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static double getLegacyAttackDifference(ItemStack itemstack) {
        ItemAttributeModifiers defaultModifiers = itemstack.getItem().components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (defaultModifiers != null && !defaultModifiers.modifiers().isEmpty()) {
            double baseAttack = 0.0;
            for (ItemAttributeModifiers.Entry entry : defaultModifiers.modifiers()) {
                if (!entry.slot().test(EquipmentSlot.MAINHAND) || !entry.attribute().is(Attributes.ATTACK_DAMAGE)) continue;
                if (entry.modifier().operation() != AttributeModifier.Operation.ADD_VALUE) {
                    return 0.0;
                }
                baseAttack += entry.modifier().amount();
            }
            OptionalDouble legacyAttack = LegacyDamageMapping.itemAttackDamage(itemstack.getItem());
            if (baseAttack != 0.0 && legacyAttack.isPresent()) {
                return legacyAttack.getAsDouble() - baseAttack;
            }
        }
        return 0.0;
    }

    public static float calculateLegacySharpnessDamage(LivingEntity entity, ItemStack itemstack, DamageSource damageSource) {
        Holder<Enchantment> enchantment = CombatUtils.getEnchantmentHolder(Enchantments.SHARPNESS);
        ItemEnchantments itemEnchantments = itemstack.getEnchantments();
        int enchantmentLevel = itemEnchantments.getLevel(enchantment);
        MutableFloat damage = new MutableFloat();
        Level level = entity.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            enchantment.value().modifyDamage(level2, enchantmentLevel, itemstack, entity, damageSource, damage);
        }
        return (float)enchantmentLevel * 1.25f - damage.getValue().floatValue();
    }

    private static Holder<Enchantment> getEnchantmentHolder(ResourceKey<Enchantment> enchantmentKey) {
        RegistryAccess.Frozen registryAccess = MinecraftServer.getServer().registryAccess();
        HolderLookup.RegistryLookup enchantments = registryAccess.lookupOrThrow(Registries.ENCHANTMENT);
        return enchantments.getOrThrow(enchantmentKey);
    }

    public static double getExplosionKnockback(LivingEntity entity, double velocity) {
        EnumMap<EquipmentSlot, ItemStack> map = Maps.newEnumMap(EquipmentSlot.class);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack itemStack = entity.getItemBySlot(slot);
            if (itemStack.isEmpty()) continue;
            map.put(slot, itemStack);
        }
        Collection items = map.values();
        int i = 0;
        if (items == null) {
            return 0.0;
        }
        for (ItemStack itemStack : items) {
            int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(MinecraftServer.getServer().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.BLAST_PROTECTION), itemStack);
            if (enchantmentLevel <= i) continue;
            i = enchantmentLevel;
        }
        if (i > 0) {
            velocity *= Mth.clamp(1.0 - (double)i * 0.15, 0.0, 1.0);
        }
        return velocity;
    }
}


// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import java.util.Map;
import net.minecraft.util.Mth;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import com.google.common.collect.Maps;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.server.level.ServerLevel;
import org.apache.commons.lang3.mutable.MutableFloat;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import java.util.OptionalDouble;
import java.util.Iterator;
import com.universeprojects.util.legacy.combat.LegacyDamageMapping;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

public class CombatUtils
{
    private static final EquipmentSlot[] ARMOR_SLOTS;
    
    public static double getLegacyAttackDifference(final ItemStack itemstack) {
        final ItemAttributeModifiers defaultModifiers = itemstack.getItem().components().get((DataComponentType<? extends ItemAttributeModifiers>)DataComponents.ATTRIBUTE_MODIFIERS);
        if (defaultModifiers != null && !defaultModifiers.modifiers().isEmpty()) {
            double baseAttack = 0.0;
            for (final ItemAttributeModifiers.Entry entry : defaultModifiers.modifiers()) {
                if (entry.slot().test(EquipmentSlot.MAINHAND)) {
                    if (!entry.attribute().is(Attributes.ATTACK_DAMAGE)) {
                        continue;
                    }
                    if (entry.modifier().operation() != AttributeModifier.Operation.ADD_VALUE) {
                        return 0.0;
                    }
                    baseAttack += entry.modifier().amount();
                }
            }
            final OptionalDouble legacyAttack = LegacyDamageMapping.itemAttackDamage(itemstack.getItem());
            if (baseAttack != 0.0 && legacyAttack.isPresent()) {
                return legacyAttack.getAsDouble() - baseAttack;
            }
        }
        return 0.0;
    }
    
    public static float calculateLegacySharpnessDamage(final LivingEntity entity, final ItemStack itemstack, final DamageSource damageSource) {
        final Holder<Enchantment> enchantment = getEnchantmentHolder(Enchantments.SHARPNESS);
        final ItemEnchantments itemEnchantments = itemstack.getEnchantments();
        final int enchantmentLevel = itemEnchantments.getLevel(enchantment);
        final MutableFloat damage = new MutableFloat();
        final Level level2 = entity.level();
        if (level2 instanceof final ServerLevel level) {
            enchantment.value().modifyDamage(level, enchantmentLevel, itemstack, entity, damageSource, damage);
        }
        return enchantmentLevel * 1.25f - damage.getValue();
    }
    
    private static Holder<Enchantment> getEnchantmentHolder(final ResourceKey<Enchantment> enchantmentKey) {
        final RegistryAccess registryAccess = MinecraftServer.getServer().registryAccess();
        final HolderLookup.RegistryLookup<Enchantment> enchantments = (HolderLookup.RegistryLookup<Enchantment>)registryAccess.lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT);
        return enchantments.getOrThrow(enchantmentKey);
    }
    
    public static double getExplosionKnockback(final LivingEntity entity, double velocity) {
        final Map<EquipmentSlot, ItemStack> map = (Map<EquipmentSlot, ItemStack>)Maps.newEnumMap(EquipmentSlot.class);
        for (final EquipmentSlot slot : CombatUtils.ARMOR_SLOTS) {
            final ItemStack itemStack = entity.getItemBySlot(slot);
            if (!itemStack.isEmpty()) {
                map.put(slot, itemStack);
            }
        }
        final Iterable<ItemStack> items = map.values();
        int i = 0;
        if (items == null) {
            return 0.0;
        }
        for (final ItemStack itemStack2 : items) {
            final int enchantmentLevel = EnchantmentHelper.getItemEnchantmentLevel(MinecraftServer.getServer().registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.ENCHANTMENT).getOrThrow(Enchantments.BLAST_PROTECTION), itemStack2);
            if (enchantmentLevel > i) {
                i = enchantmentLevel;
            }
        }
        if (i > 0) {
            velocity *= Mth.clamp(1.0 - i * 0.15, 0.0, 1.0);
        }
        return velocity;
    }
    
    static {
        ARMOR_SLOTS = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    }
}

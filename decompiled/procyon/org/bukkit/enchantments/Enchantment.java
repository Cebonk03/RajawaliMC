// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.enchantments;

import com.google.common.collect.Lists;
import java.util.Locale;
import org.bukkit.Registry;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemType;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Iterator;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import org.bukkit.inventory.EquipmentSlotGroup;
import java.util.Arrays;
import org.bukkit.inventory.EquipmentSlot;
import java.util.Set;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.EntityCategory;
import io.papermc.paper.enchantments.EnchantmentRarity;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Contract;
import org.bukkit.NamespacedKey;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.RegistryAccess;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Translatable;
import org.bukkit.Keyed;

public abstract class Enchantment implements Keyed, Translatable, net.kyori.adventure.translation.Translatable
{
    public static final Enchantment PROTECTION;
    public static final Enchantment FIRE_PROTECTION;
    public static final Enchantment FEATHER_FALLING;
    public static final Enchantment BLAST_PROTECTION;
    public static final Enchantment PROJECTILE_PROTECTION;
    public static final Enchantment RESPIRATION;
    public static final Enchantment AQUA_AFFINITY;
    public static final Enchantment THORNS;
    public static final Enchantment DEPTH_STRIDER;
    public static final Enchantment FROST_WALKER;
    public static final Enchantment BINDING_CURSE;
    public static final Enchantment SHARPNESS;
    public static final Enchantment SMITE;
    public static final Enchantment BANE_OF_ARTHROPODS;
    public static final Enchantment KNOCKBACK;
    public static final Enchantment FIRE_ASPECT;
    public static final Enchantment LOOTING;
    public static final Enchantment SWEEPING_EDGE;
    public static final Enchantment EFFICIENCY;
    public static final Enchantment SILK_TOUCH;
    public static final Enchantment UNBREAKING;
    public static final Enchantment FORTUNE;
    public static final Enchantment POWER;
    public static final Enchantment PUNCH;
    public static final Enchantment FLAME;
    public static final Enchantment INFINITY;
    public static final Enchantment LUCK_OF_THE_SEA;
    public static final Enchantment LURE;
    public static final Enchantment LOYALTY;
    public static final Enchantment IMPALING;
    public static final Enchantment RIPTIDE;
    public static final Enchantment CHANNELING;
    public static final Enchantment MULTISHOT;
    public static final Enchantment QUICK_CHARGE;
    public static final Enchantment PIERCING;
    public static final Enchantment DENSITY;
    public static final Enchantment BREACH;
    public static final Enchantment WIND_BURST;
    public static final Enchantment MENDING;
    public static final Enchantment VANISHING_CURSE;
    public static final Enchantment SOUL_SPEED;
    public static final Enchantment SWIFT_SNEAK;
    public static final Enchantment LUNGE;
    
    @NotNull
    private static Enchantment getEnchantment(@NotNull final String key) {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).getOrThrow(NamespacedKey.minecraft(key));
    }
    
    @Deprecated(since = "1.13", forRemoval = true)
    @NotNull
    public abstract String getName();
    
    public abstract int getMaxLevel();
    
    public abstract int getStartLevel();
    
    @Deprecated(since = "1.20.5", forRemoval = true)
    @NotNull
    @Contract("-> fail")
    public abstract EnchantmentTarget getItemTarget();
    
    @Deprecated(since = "1.21")
    public abstract boolean isTreasure();
    
    public abstract boolean isCursed();
    
    public abstract boolean conflictsWith(@NotNull final Enchantment p0);
    
    public abstract boolean canEnchantItem(@NotNull final ItemStack p0);
    
    public abstract Component displayName(final int p0);
    
    public abstract boolean isTradeable();
    
    public abstract boolean isDiscoverable();
    
    public abstract int getMinModifiedCost(final int p0);
    
    public abstract int getMaxModifiedCost(final int p0);
    
    public abstract int getAnvilCost();
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @NotNull
    @Contract("-> fail")
    public abstract EnchantmentRarity getRarity();
    
    @Deprecated(forRemoval = true, since = "1.20.5")
    @Contract("_, _ -> fail")
    public abstract float getDamageIncrease(final int p0, @NotNull final EntityCategory p1);
    
    @Deprecated(forRemoval = true, since = "1.21")
    @Contract("_, _ -> fail")
    public abstract float getDamageIncrease(final int p0, @NotNull final EntityType p1);
    
    @Deprecated(forRemoval = true, since = "1.21")
    @NotNull
    public Set<EquipmentSlot> getActiveSlots() {
        final Set<EquipmentSlotGroup> slots = this.getActiveSlotGroups();
        return Arrays.stream(EquipmentSlot.values()).filter(e -> {
            slots.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final EquipmentSlotGroup group = iterator.next();
                if (group.test(e)) {
                    return true;
                }
            }
            return false;
        }).collect((Collector<? super EquipmentSlot, ?, Set<EquipmentSlot>>)Collectors.toSet());
    }
    
    @NotNull
    public abstract Set<EquipmentSlotGroup> getActiveSlotGroups();
    
    public abstract Component description();
    
    @ApiStatus.Experimental
    public abstract RegistryKeySet<ItemType> getSupportedItems();
    
    @ApiStatus.Experimental
    public abstract RegistryKeySet<ItemType> getPrimaryItems();
    
    public abstract int getWeight();
    
    @ApiStatus.Experimental
    public abstract RegistryKeySet<Enchantment> getExclusiveWith();
    
    @Deprecated(forRemoval = true)
    @NotNull
    @Override
    public abstract String translationKey();
    
    @Deprecated(since = "1.20.3")
    @Contract("null -> null")
    @Nullable
    public static Enchantment getByKey(@Nullable final NamespacedKey key) {
        if (key == null) {
            return null;
        }
        return Registry.ENCHANTMENT.get(key);
    }
    
    @Deprecated(since = "1.13")
    @Contract("null -> null")
    @Nullable
    public static Enchantment getByName(@Nullable final String name) {
        if (name == null) {
            return null;
        }
        return getByKey(NamespacedKey.fromString(name.toLowerCase(Locale.ROOT)));
    }
    
    @Deprecated(since = "1.20.3")
    @NotNull
    public static Enchantment[] values() {
        return Lists.newArrayList((Iterable<?>)Registry.ENCHANTMENT).toArray(new Enchantment[0]);
    }
    
    static {
        PROTECTION = getEnchantment("protection");
        FIRE_PROTECTION = getEnchantment("fire_protection");
        FEATHER_FALLING = getEnchantment("feather_falling");
        BLAST_PROTECTION = getEnchantment("blast_protection");
        PROJECTILE_PROTECTION = getEnchantment("projectile_protection");
        RESPIRATION = getEnchantment("respiration");
        AQUA_AFFINITY = getEnchantment("aqua_affinity");
        THORNS = getEnchantment("thorns");
        DEPTH_STRIDER = getEnchantment("depth_strider");
        FROST_WALKER = getEnchantment("frost_walker");
        BINDING_CURSE = getEnchantment("binding_curse");
        SHARPNESS = getEnchantment("sharpness");
        SMITE = getEnchantment("smite");
        BANE_OF_ARTHROPODS = getEnchantment("bane_of_arthropods");
        KNOCKBACK = getEnchantment("knockback");
        FIRE_ASPECT = getEnchantment("fire_aspect");
        LOOTING = getEnchantment("looting");
        SWEEPING_EDGE = getEnchantment("sweeping_edge");
        EFFICIENCY = getEnchantment("efficiency");
        SILK_TOUCH = getEnchantment("silk_touch");
        UNBREAKING = getEnchantment("unbreaking");
        FORTUNE = getEnchantment("fortune");
        POWER = getEnchantment("power");
        PUNCH = getEnchantment("punch");
        FLAME = getEnchantment("flame");
        INFINITY = getEnchantment("infinity");
        LUCK_OF_THE_SEA = getEnchantment("luck_of_the_sea");
        LURE = getEnchantment("lure");
        LOYALTY = getEnchantment("loyalty");
        IMPALING = getEnchantment("impaling");
        RIPTIDE = getEnchantment("riptide");
        CHANNELING = getEnchantment("channeling");
        MULTISHOT = getEnchantment("multishot");
        QUICK_CHARGE = getEnchantment("quick_charge");
        PIERCING = getEnchantment("piercing");
        DENSITY = getEnchantment("density");
        BREACH = getEnchantment("breach");
        WIND_BURST = getEnchantment("wind_burst");
        MENDING = getEnchantment("mending");
        VANISHING_CURSE = getEnchantment("vanishing_curse");
        SOUL_SPEED = getEnchantment("soul_speed");
        SWIFT_SNEAK = getEnchantment("swift_sneak");
        LUNGE = getEnchantment("lunge");
    }
}

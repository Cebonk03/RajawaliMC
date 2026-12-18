// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.enchantments;

import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import java.util.Optional;
import net.minecraft.core.HolderSet;
import io.papermc.paper.registry.set.PaperRegistrySets;
import org.bukkit.inventory.ItemType;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.function.Function;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import java.util.Set;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.EntityCategory;
import io.papermc.paper.enchantments.EnchantmentRarity;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import io.papermc.paper.adventure.PaperAdventure;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.EnchantmentWrapper;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.tags.EnchantmentTags;
import org.bukkit.enchantments.EnchantmentTarget;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.NamespacedKey;
import java.util.Locale;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import com.google.common.base.Preconditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.bukkit.craftbukkit.CraftRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;
import io.papermc.paper.util.Holderable;
import org.bukkit.enchantments.Enchantment;

public class CraftEnchantment extends Enchantment implements Holderable<net.minecraft.world.item.enchantment.Enchantment>
{
    private final Holder<net.minecraft.world.item.enchantment.Enchantment> handle;
    
    public static Enchantment minecraftHolderToBukkit(final Holder<net.minecraft.world.item.enchantment.Enchantment> minecraft) {
        return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ENCHANTMENT);
    }
    
    public static Holder<net.minecraft.world.item.enchantment.Enchantment> bukkitToMinecraftHolder(final Enchantment bukkit) {
        return CraftRegistry.bukkitToMinecraftHolder(bukkit);
    }
    
    public static String bukkitToString(final Enchantment bukkit) {
        Preconditions.checkArgument(bukkit != null);
        return bukkit.getKey().toString();
    }
    
    public static Enchantment stringToBukkit(String string) {
        Preconditions.checkArgument(string != null);
        string = FieldRename.convertEnchantmentName(ApiVersion.CURRENT, string);
        string = string.toLowerCase(Locale.ROOT);
        final NamespacedKey key = NamespacedKey.fromString(string);
        return CraftRegistry.get(RegistryKey.ENCHANTMENT, key, ApiVersion.CURRENT);
    }
    
    public CraftEnchantment(final Holder<net.minecraft.world.item.enchantment.Enchantment> holder) {
        this.handle = holder;
    }
    
    @Override
    public Holder<net.minecraft.world.item.enchantment.Enchantment> getHolder() {
        return this.handle;
    }
    
    @Override
    public NamespacedKey getKey() {
        return super.getKey();
    }
    
    @Override
    public int getMaxLevel() {
        return this.getHandle().getMaxLevel();
    }
    
    @Override
    public int getStartLevel() {
        return this.getHandle().getMinLevel();
    }
    
    @Override
    public EnchantmentTarget getItemTarget() {
        throw new UnsupportedOperationException("Method no longer applicable. Use Tags instead.");
    }
    
    @Override
    public boolean isTreasure() {
        return this.handle.is(EnchantmentTags.TREASURE);
    }
    
    @Override
    public boolean isCursed() {
        return this.handle.is(EnchantmentTags.CURSE);
    }
    
    @Override
    public boolean canEnchantItem(final ItemStack item) {
        return this.getHandle().canEnchant(CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public String getName() {
        if (!this.getKey().getNamespace().equals("minecraft")) {
            return this.getKey().toString();
        }
        final String upperCase;
        final String keyName = upperCase = this.getKey().getKey().toUpperCase(Locale.ROOT);
        return switch (upperCase) {
            case "PROTECTION" -> "PROTECTION_ENVIRONMENTAL";
            case "FIRE_PROTECTION" -> "PROTECTION_FIRE";
            case "FEATHER_FALLING" -> "PROTECTION_FALL";
            case "BLAST_PROTECTION" -> "PROTECTION_EXPLOSIONS";
            case "PROJECTILE_PROTECTION" -> "PROTECTION_PROJECTILE";
            case "RESPIRATION" -> "OXYGEN";
            case "AQUA_AFFINITY" -> "WATER_WORKER";
            case "SHARPNESS" -> "DAMAGE_ALL";
            case "SMITE" -> "DAMAGE_UNDEAD";
            case "BANE_OF_ARTHROPODS" -> "DAMAGE_ARTHROPODS";
            case "LOOTING" -> "LOOT_BONUS_MOBS";
            case "EFFICIENCY" -> "DIG_SPEED";
            case "UNBREAKING" -> "DURABILITY";
            case "FORTUNE" -> "LOOT_BONUS_BLOCKS";
            case "POWER" -> "ARROW_DAMAGE";
            case "PUNCH" -> "ARROW_KNOCKBACK";
            case "FLAME" -> "ARROW_FIRE";
            case "INFINITY" -> "ARROW_INFINITE";
            case "LUCK_OF_THE_SEA" -> "LUCK";
            default -> keyName;
        };
    }
    
    @Override
    public boolean conflictsWith(Enchantment other) {
        if (other instanceof final EnchantmentWrapper enchantmentWrapper) {
            other = enchantmentWrapper.getEnchantment();
        }
        if (!(other instanceof CraftEnchantment)) {
            return false;
        }
        final CraftEnchantment ench = (CraftEnchantment)other;
        return !net.minecraft.world.item.enchantment.Enchantment.areCompatible(this.handle, ench.handle);
    }
    
    @Override
    public Component displayName(final int level) {
        return PaperAdventure.asAdventure(net.minecraft.world.item.enchantment.Enchantment.getFullname(this.handle, level));
    }
    
    @Override
    public String translationKey() {
        final ComponentContents contents = this.getHandle().description().getContents();
        if (contents instanceof final TranslatableContents translatableContents) {
            return translatableContents.getKey();
        }
        throw new UnsupportedOperationException("Description isn't translatable!");
    }
    
    @Override
    public boolean isTradeable() {
        return this.handle.is(EnchantmentTags.TRADEABLE);
    }
    
    @Override
    public boolean isDiscoverable() {
        return this.handle.is(EnchantmentTags.IN_ENCHANTING_TABLE) || this.handle.is(EnchantmentTags.ON_RANDOM_LOOT) || this.handle.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT) || this.handle.is(EnchantmentTags.TRADEABLE) || this.handle.is(EnchantmentTags.ON_TRADED_EQUIPMENT);
    }
    
    @Override
    public int getMinModifiedCost(final int level) {
        return this.getHandle().definition().minCost().calculate(level);
    }
    
    @Override
    public int getMaxModifiedCost(final int level) {
        return this.getHandle().definition().maxCost().calculate(level);
    }
    
    @Override
    public int getAnvilCost() {
        return this.getHandle().definition().anvilCost();
    }
    
    @Override
    public EnchantmentRarity getRarity() {
        throw new UnsupportedOperationException("Enchantments don't have a rarity anymore in 1.20.5+.");
    }
    
    @Override
    public float getDamageIncrease(final int level, final EntityCategory entityCategory) {
        throw new UnsupportedOperationException("Enchantments are based on complex effect maps since 1.21, cannot compute a simple damage increase");
    }
    
    @Override
    public float getDamageIncrease(final int level, final EntityType entityType) {
        throw new UnsupportedOperationException("Enchantments are based on complex effect maps since 1.21, cannot compute a simple damage increase");
    }
    
    @Override
    public Set<EquipmentSlotGroup> getActiveSlotGroups() {
        return this.getHandle().definition().slots().stream().map((Function<? super Object, ?>)CraftEquipmentSlot::getSlotGroup).collect((Collector<? super Object, ?, Set<EquipmentSlotGroup>>)Collectors.toSet());
    }
    
    @Override
    public Component description() {
        return PaperAdventure.asAdventure(this.handle.value().description());
    }
    
    @Override
    public RegistryKeySet<ItemType> getSupportedItems() {
        return PaperRegistrySets.convertToApi(RegistryKey.ITEM, this.handle.value().getSupportedItems());
    }
    
    @Override
    public RegistryKeySet<ItemType> getPrimaryItems() {
        final Optional<HolderSet<Item>> primaryItems = this.handle.value().definition().primaryItems();
        return primaryItems.map(holders -> PaperRegistrySets.convertToApi(RegistryKey.ITEM, (HolderSet<Object>)holders)).orElse(null);
    }
    
    @Override
    public int getWeight() {
        return this.handle.value().getWeight();
    }
    
    @Override
    public RegistryKeySet<Enchantment> getExclusiveWith() {
        return PaperRegistrySets.convertToApi(RegistryKey.ENCHANTMENT, this.handle.value().exclusiveSet());
    }
    
    @Override
    public String getTranslationKey() {
        return Util.makeDescriptionId("enchantment", this.handle.unwrapKey().get().identifier());
    }
    
    @Override
    public boolean equals(final Object other) {
        return super.implEquals(other);
    }
    
    @Override
    public int hashCode() {
        return super.implHashCode();
    }
    
    @Override
    public String toString() {
        return super.implToString();
    }
}

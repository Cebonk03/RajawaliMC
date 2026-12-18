package org.bukkit.craftbukkit.enchantments;

import com.google.common.base.Preconditions;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.enchantments.EnchantmentRarity;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.util.Holderable;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import org.bukkit.NamespacedKey;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.craftbukkit.CraftRegistry;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.legacy.FieldRename;
import org.bukkit.craftbukkit.util.ApiVersion;
import org.bukkit.enchantments.EnchantmentTarget;
import org.bukkit.enchantments.EnchantmentWrapper;
import org.bukkit.entity.EntityCategory;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemType;

public class CraftEnchantment extends org.bukkit.enchantments.Enchantment implements Holderable<Enchantment> {
   private final Holder<Enchantment> handle;

   public static org.bukkit.enchantments.Enchantment minecraftHolderToBukkit(Holder<Enchantment> minecraft) {
      return CraftRegistry.minecraftHolderToBukkit(minecraft, Registries.ENCHANTMENT);
   }

   public static Holder<Enchantment> bukkitToMinecraftHolder(org.bukkit.enchantments.Enchantment bukkit) {
      return CraftRegistry.bukkitToMinecraftHolder(bukkit);
   }

   public static String bukkitToString(org.bukkit.enchantments.Enchantment bukkit) {
      Preconditions.checkArgument(bukkit != null);
      return bukkit.getKey().toString();
   }

   public static org.bukkit.enchantments.Enchantment stringToBukkit(String string) {
      Preconditions.checkArgument(string != null);
      string = FieldRename.convertEnchantmentName(ApiVersion.CURRENT, string);
      string = string.toLowerCase(Locale.ROOT);
      NamespacedKey key = NamespacedKey.fromString(string);
      return CraftRegistry.get(RegistryKey.ENCHANTMENT, key, ApiVersion.CURRENT);
   }

   public CraftEnchantment(Holder<Enchantment> holder) {
      this.handle = holder;
   }

   @Override
   public Holder<Enchantment> getHolder() {
      return this.handle;
   }

   @Override
   public NamespacedKey getKey() {
      return Holderable.super.getKey();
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
   public boolean canEnchantItem(ItemStack item) {
      return this.getHandle().canEnchant(CraftItemStack.asNMSCopy(item));
   }

   @Override
   public String getName() {
      if (!this.getKey().getNamespace().equals("minecraft")) {
         return this.getKey().toString();
      }

      String keyName = this.getKey().getKey().toUpperCase(Locale.ROOT);

      return switch (keyName) {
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
   public boolean conflictsWith(org.bukkit.enchantments.Enchantment other) {
      if (other instanceof EnchantmentWrapper) {
         other = ((EnchantmentWrapper)other).getEnchantment();
      }

      return !(other instanceof CraftEnchantment ench) ? false : !Enchantment.areCompatible(this.handle, ench.handle);
   }

   @Override
   public Component displayName(int level) {
      return PaperAdventure.asAdventure(Enchantment.getFullname(this.handle, level));
   }

   @Override
   public String translationKey() {
      if (this.getHandle().description().getContents() instanceof TranslatableContents translatableContents) {
         return translatableContents.getKey();
      } else {
         throw new UnsupportedOperationException("Description isn't translatable!");
      }
   }

   @Override
   public boolean isTradeable() {
      return this.handle.is(EnchantmentTags.TRADEABLE);
   }

   @Override
   public boolean isDiscoverable() {
      return this.handle.is(EnchantmentTags.IN_ENCHANTING_TABLE)
         || this.handle.is(EnchantmentTags.ON_RANDOM_LOOT)
         || this.handle.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT)
         || this.handle.is(EnchantmentTags.TRADEABLE)
         || this.handle.is(EnchantmentTags.ON_TRADED_EQUIPMENT);
   }

   @Override
   public int getMinModifiedCost(int level) {
      return this.getHandle().definition().minCost().calculate(level);
   }

   @Override
   public int getMaxModifiedCost(int level) {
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
   public float getDamageIncrease(int level, EntityCategory entityCategory) {
      throw new UnsupportedOperationException("Enchantments are based on complex effect maps since 1.21, cannot compute a simple damage increase");
   }

   @Override
   public float getDamageIncrease(int level, EntityType entityType) {
      throw new UnsupportedOperationException("Enchantments are based on complex effect maps since 1.21, cannot compute a simple damage increase");
   }

   @Override
   public Set<EquipmentSlotGroup> getActiveSlotGroups() {
      return this.getHandle().definition().slots().stream().map(CraftEquipmentSlot::getSlotGroup).collect(Collectors.toSet());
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
      Optional<HolderSet<Item>> primaryItems = this.handle.value().definition().primaryItems();
      return primaryItems.<RegistryKeySet<ItemType>>map(holders -> PaperRegistrySets.convertToApi(RegistryKey.ITEM, (HolderSet<Item>)holders)).orElse(null);
   }

   @Override
   public int getWeight() {
      return this.handle.value().getWeight();
   }

   @Override
   public RegistryKeySet<org.bukkit.enchantments.Enchantment> getExclusiveWith() {
      return PaperRegistrySets.convertToApi(RegistryKey.ENCHANTMENT, this.handle.value().exclusiveSet());
   }

   @Override
   public String getTranslationKey() {
      return Util.makeDescriptionId("enchantment", this.handle.unwrapKey().get().identifier());
   }

   @Override
   public boolean equals(Object other) {
      return Holderable.super.implEquals(other);
   }

   @Override
   public int hashCode() {
      return Holderable.super.implHashCode();
   }

   @Override
   public String toString() {
      return Holderable.super.implToString();
   }
}

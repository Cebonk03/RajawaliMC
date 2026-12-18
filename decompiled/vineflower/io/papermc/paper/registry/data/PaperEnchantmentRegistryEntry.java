package io.papermc.paper.registry.data;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import io.papermc.paper.registry.PaperRegistryBuilder;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.set.RegistryKeySet;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.Range;
import org.jspecify.annotations.Nullable;

public class PaperEnchantmentRegistryEntry implements EnchantmentRegistryEntry {
   protected @Nullable Component description;
   protected @Nullable HolderSet<Item> supportedItems;
   protected @Nullable HolderSet<Item> primaryItems;
   protected OptionalInt weight = OptionalInt.empty();
   protected OptionalInt maxLevel = OptionalInt.empty();
   protected Enchantment.@Nullable Cost minimumCost;
   protected Enchantment.@Nullable Cost maximumCost;
   protected OptionalInt anvilCost = OptionalInt.empty();
   protected @Nullable List<EquipmentSlotGroup> activeSlots;
   protected HolderSet<net.minecraft.world.item.enchantment.Enchantment> exclusiveWith = HolderSet.empty();
   protected DataComponentMap effects;
   protected final Conversions conversions;

   public PaperEnchantmentRegistryEntry(Conversions conversions, @Nullable Enchantment internal) {
      this.conversions = conversions;
      if (internal == null) {
         this.effects = DataComponentMap.EMPTY;
      } else {
         this.description = internal.description();
         net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition definition = internal.definition();
         this.supportedItems = definition.supportedItems();
         this.primaryItems = definition.primaryItems().orElse(null);
         this.weight = OptionalInt.of(definition.weight());
         this.maxLevel = OptionalInt.of(definition.maxLevel());
         this.minimumCost = definition.minCost();
         this.maximumCost = definition.maxCost();
         this.anvilCost = OptionalInt.of(definition.anvilCost());
         this.activeSlots = definition.slots();
         this.exclusiveWith = internal.exclusiveSet();
         this.effects = internal.effects();
      }
   }

   @Override
   public net.kyori.adventure.text.Component description() {
      return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
   }

   @Override
   public RegistryKeySet<ItemType> supportedItems() {
      return PaperRegistrySets.convertToApi(RegistryKey.ITEM, Checks.asConfigured(this.supportedItems, "supportedItems"));
   }

   @Override
   public @Nullable RegistryKeySet<ItemType> primaryItems() {
      return this.primaryItems == null ? null : PaperRegistrySets.convertToApi(RegistryKey.ITEM, this.primaryItems);
   }

   @Override
   public @Range(from = 1L, to = 1024L) int weight() {
      return Checks.asConfigured(this.weight, "weight");
   }

   @Override
   public @Range(from = 1L, to = 255L) int maxLevel() {
      return Checks.asConfigured(this.maxLevel, "maxLevel");
   }

   @Override
   public EnchantmentRegistryEntry.EnchantmentCost minimumCost() {
      net.minecraft.world.item.enchantment.Enchantment.Cost cost = Checks.asConfigured(this.minimumCost, "minimumCost");
      return EnchantmentRegistryEntry.EnchantmentCost.of(cost.base(), cost.perLevelAboveFirst());
   }

   @Override
   public EnchantmentRegistryEntry.EnchantmentCost maximumCost() {
      net.minecraft.world.item.enchantment.Enchantment.Cost cost = Checks.asConfigured(this.maximumCost, "maximumCost");
      return EnchantmentRegistryEntry.EnchantmentCost.of(cost.base(), cost.perLevelAboveFirst());
   }

   @Override
   public @Range(from = 0L, to = 2147483647L) int anvilCost() {
      return Checks.asConfigured(this.anvilCost, "anvilCost");
   }

   @Override
   public List<EquipmentSlotGroup> activeSlots() {
      return Collections.unmodifiableList(Lists.transform(Checks.asConfigured(this.activeSlots, "activeSlots"), CraftEquipmentSlot::getSlotGroup));
   }

   @Override
   public RegistryKeySet<Enchantment> exclusiveWith() {
      return PaperRegistrySets.convertToApi(RegistryKey.ENCHANTMENT, this.exclusiveWith);
   }

   public static final class PaperBuilder
      extends PaperEnchantmentRegistryEntry
      implements EnchantmentRegistryEntry.Builder,
      PaperRegistryBuilder<net.minecraft.world.item.enchantment.Enchantment, Enchantment> {
      public PaperBuilder(Conversions conversions, @Nullable Enchantment internal) {
         super(conversions, internal);
      }

      @Override
      public EnchantmentRegistryEntry.Builder description(net.kyori.adventure.text.Component description) {
         super.description = super.conversions.asVanilla(Checks.asArgument(description, "description"));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder supportedItems(RegistryKeySet<ItemType> supportedItems) {
         super.supportedItems = PaperRegistrySets.convertToNms(Registries.ITEM, super.conversions.lookup(), Checks.asArgument(supportedItems, "supportedItems"));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder primaryItems(@Nullable RegistryKeySet<ItemType> primaryItems) {
         super.primaryItems = primaryItems == null ? null : PaperRegistrySets.convertToNms(Registries.ITEM, super.conversions.lookup(), primaryItems);
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder weight(@Range(from = 1L, to = 1024L) int weight) {
         super.weight = OptionalInt.of(Checks.asArgumentRange(weight, "weight", 1, 1024));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder maxLevel(@Range(from = 1L, to = 255L) int maxLevel) {
         super.maxLevel = OptionalInt.of(Checks.asArgumentRange(maxLevel, "maxLevel", 1, 255));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder minimumCost(EnchantmentRegistryEntry.EnchantmentCost minimumCost) {
         EnchantmentRegistryEntry.EnchantmentCost validCost = Checks.asArgument(minimumCost, "minimumCost");
         super.minimumCost = net.minecraft.world.item.enchantment.Enchantment.dynamicCost(validCost.baseCost(), validCost.additionalPerLevelCost());
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder maximumCost(EnchantmentRegistryEntry.EnchantmentCost maximumCost) {
         EnchantmentRegistryEntry.EnchantmentCost validCost = Checks.asArgument(maximumCost, "maximumCost");
         super.maximumCost = net.minecraft.world.item.enchantment.Enchantment.dynamicCost(validCost.baseCost(), validCost.additionalPerLevelCost());
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder anvilCost(@Range(from = 0L, to = 2147483647L) int anvilCost) {
         super.anvilCost = OptionalInt.of(Checks.asArgumentMin(anvilCost, "anvilCost", 0));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder activeSlots(Iterable<EquipmentSlotGroup> activeSlots) {
         super.activeSlots = Lists.newArrayList(Iterables.transform(Checks.asArgument(activeSlots, "activeSlots"), CraftEquipmentSlot::getNMSGroup));
         return this;
      }

      @Override
      public EnchantmentRegistryEntry.Builder exclusiveWith(RegistryKeySet<Enchantment> exclusiveWith) {
         super.exclusiveWith = PaperRegistrySets.convertToNms(
            Registries.ENCHANTMENT, super.conversions.lookup(), Checks.asArgument(exclusiveWith, "exclusiveWith")
         );
         return this;
      }

      public net.minecraft.world.item.enchantment.Enchantment build() {
         net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition def = new net.minecraft.world.item.enchantment.Enchantment.EnchantmentDefinition(
            Checks.asConfigured(super.supportedItems, "supportedItems"),
            Optional.ofNullable(super.primaryItems),
            this.weight(),
            this.maxLevel(),
            Checks.asConfigured(super.minimumCost, "minimumCost"),
            Checks.asConfigured(super.maximumCost, "maximumCost"),
            this.anvilCost(),
            Collections.unmodifiableList(Checks.asConfigured(super.activeSlots, "activeSlots"))
         );
         return new net.minecraft.world.item.enchantment.Enchantment(
            Checks.asConfigured(super.description, "description"), def, super.exclusiveWith, super.effects
         );
      }
   }
}

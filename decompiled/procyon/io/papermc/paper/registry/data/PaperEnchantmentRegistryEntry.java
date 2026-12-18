// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import java.util.Optional;
import com.google.common.collect.Iterables;
import org.bukkit.Keyed;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import io.papermc.paper.registry.PaperRegistryBuilder;
import java.util.Collections;
import com.google.common.base.Function;
import com.google.common.collect.Lists;
import org.bukkit.craftbukkit.CraftEquipmentSlot;
import io.papermc.paper.registry.set.PaperRegistrySets;
import io.papermc.paper.registry.RegistryKey;
import org.bukkit.inventory.ItemType;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.data.util.Checks;
import io.papermc.paper.registry.data.util.Conversions;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.EquipmentSlotGroup;
import java.util.List;
import net.minecraft.world.item.enchantment.Enchantment;
import java.util.OptionalInt;
import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;
import net.minecraft.network.chat.Component;

public class PaperEnchantmentRegistryEntry implements EnchantmentRegistryEntry
{
    protected Component description;
    protected HolderSet<Item> supportedItems;
    protected HolderSet<Item> primaryItems;
    protected OptionalInt weight;
    protected OptionalInt maxLevel;
    protected Enchantment.Cost minimumCost;
    protected Enchantment.Cost maximumCost;
    protected OptionalInt anvilCost;
    protected List<EquipmentSlotGroup> activeSlots;
    protected HolderSet<Enchantment> exclusiveWith;
    protected DataComponentMap effects;
    protected final Conversions conversions;
    
    public PaperEnchantmentRegistryEntry(final Conversions conversions, final Enchantment internal) {
        this.weight = OptionalInt.empty();
        this.maxLevel = OptionalInt.empty();
        this.anvilCost = OptionalInt.empty();
        this.exclusiveWith = HolderSet.empty();
        this.conversions = conversions;
        if (internal == null) {
            this.effects = DataComponentMap.EMPTY;
            return;
        }
        this.description = internal.description();
        final Enchantment.EnchantmentDefinition definition = internal.definition();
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
    
    @Override
    public net.kyori.adventure.text.Component description() {
        return this.conversions.asAdventure(Checks.asConfigured(this.description, "description"));
    }
    
    @Override
    public RegistryKeySet<ItemType> supportedItems() {
        return PaperRegistrySets.convertToApi(RegistryKey.ITEM, (HolderSet<Object>)Checks.asConfigured((HolderSet<M>)this.supportedItems, "supportedItems"));
    }
    
    @Override
    public RegistryKeySet<ItemType> primaryItems() {
        return (this.primaryItems == null) ? null : PaperRegistrySets.convertToApi(RegistryKey.ITEM, this.primaryItems);
    }
    
    @Override
    public int weight() {
        return Checks.asConfigured(this.weight, "weight");
    }
    
    @Override
    public int maxLevel() {
        return Checks.asConfigured(this.maxLevel, "maxLevel");
    }
    
    @Override
    public EnchantmentCost minimumCost() {
        final Enchantment.Cost cost = Checks.asConfigured(this.minimumCost, "minimumCost");
        return EnchantmentCost.of(cost.base(), cost.perLevelAboveFirst());
    }
    
    @Override
    public EnchantmentCost maximumCost() {
        final Enchantment.Cost cost = Checks.asConfigured(this.maximumCost, "maximumCost");
        return EnchantmentCost.of(cost.base(), cost.perLevelAboveFirst());
    }
    
    @Override
    public int anvilCost() {
        return Checks.asConfigured(this.anvilCost, "anvilCost");
    }
    
    @Override
    public List<org.bukkit.inventory.EquipmentSlotGroup> activeSlots() {
        return Collections.unmodifiableList(Lists.transform((List<Object>)Checks.asConfigured((List<F>)this.activeSlots, "activeSlots"), (Function<? super Object, ? extends org.bukkit.inventory.EquipmentSlotGroup>)CraftEquipmentSlot::getSlotGroup));
    }
    
    @Override
    public RegistryKeySet<org.bukkit.enchantments.Enchantment> exclusiveWith() {
        return PaperRegistrySets.convertToApi(RegistryKey.ENCHANTMENT, this.exclusiveWith);
    }
    
    public static final class PaperBuilder extends PaperEnchantmentRegistryEntry implements Builder, PaperRegistryBuilder<Enchantment, org.bukkit.enchantments.Enchantment>
    {
        public PaperBuilder(final Conversions conversions, final Enchantment internal) {
            super(conversions, internal);
        }
        
        @Override
        public Builder description(final net.kyori.adventure.text.Component description) {
            super.description = super.conversions.asVanilla(Checks.asArgument(description, "description"));
            return this;
        }
        
        @Override
        public Builder supportedItems(final RegistryKeySet<ItemType> supportedItems) {
            super.supportedItems = PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Item>>)Registries.ITEM, super.conversions.lookup(), (RegistryKeySet<Keyed>)Checks.asArgument((RegistryKeySet<A>)supportedItems, "supportedItems"));
            return this;
        }
        
        @Override
        public Builder primaryItems(final RegistryKeySet<ItemType> primaryItems) {
            super.primaryItems = ((primaryItems == null) ? null : PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Item>>)Registries.ITEM, super.conversions.lookup(), primaryItems));
            return this;
        }
        
        @Override
        public Builder weight(final int weight) {
            super.weight = OptionalInt.of(Checks.asArgumentRange(weight, "weight", 1, 1024));
            return this;
        }
        
        @Override
        public Builder maxLevel(final int maxLevel) {
            super.maxLevel = OptionalInt.of(Checks.asArgumentRange(maxLevel, "maxLevel", 1, 255));
            return this;
        }
        
        @Override
        public Builder minimumCost(final EnchantmentCost minimumCost) {
            final EnchantmentCost validCost = Checks.asArgument(minimumCost, "minimumCost");
            super.minimumCost = Enchantment.dynamicCost(validCost.baseCost(), validCost.additionalPerLevelCost());
            return this;
        }
        
        @Override
        public Builder maximumCost(final EnchantmentCost maximumCost) {
            final EnchantmentCost validCost = Checks.asArgument(maximumCost, "maximumCost");
            super.maximumCost = Enchantment.dynamicCost(validCost.baseCost(), validCost.additionalPerLevelCost());
            return this;
        }
        
        @Override
        public Builder anvilCost(final int anvilCost) {
            super.anvilCost = OptionalInt.of(Checks.asArgumentMin(anvilCost, "anvilCost", 0));
            return this;
        }
        
        @Override
        public Builder activeSlots(final Iterable<org.bukkit.inventory.EquipmentSlotGroup> activeSlots) {
            super.activeSlots = Lists.newArrayList(Iterables.transform((Iterable<Object>)Checks.asArgument((Iterable<F>)activeSlots, "activeSlots"), (Function<? super Object, ?>)CraftEquipmentSlot::getNMSGroup));
            return this;
        }
        
        @Override
        public Builder exclusiveWith(final RegistryKeySet<org.bukkit.enchantments.Enchantment> exclusiveWith) {
            super.exclusiveWith = PaperRegistrySets.convertToNms((ResourceKey<? extends Registry<Enchantment>>)Registries.ENCHANTMENT, super.conversions.lookup(), (RegistryKeySet<Keyed>)Checks.asArgument((RegistryKeySet<A>)exclusiveWith, "exclusiveWith"));
            return this;
        }
        
        @Override
        public Enchantment build() {
            final Enchantment.EnchantmentDefinition def = new Enchantment.EnchantmentDefinition(Checks.asConfigured(super.supportedItems, "supportedItems"), Optional.ofNullable(super.primaryItems), this.weight(), this.maxLevel(), Checks.asConfigured(super.minimumCost, "minimumCost"), Checks.asConfigured(super.maximumCost, "maximumCost"), this.anvilCost(), Collections.unmodifiableList((List<? extends EquipmentSlotGroup>)Checks.asConfigured(super.activeSlots, "activeSlots")));
            return new Enchantment(Checks.asConfigured(super.description, "description"), def, super.exclusiveWith, super.effects);
        }
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import io.papermc.paper.registry.RegistryBuilder;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import java.util.List;
import org.bukkit.inventory.ItemType;
import io.papermc.paper.registry.set.RegistryKeySet;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface EnchantmentRegistryEntry
{
    Component description();
    
    RegistryKeySet<ItemType> supportedItems();
    
    RegistryKeySet<ItemType> primaryItems();
    
    int weight();
    
    int maxLevel();
    
    EnchantmentCost minimumCost();
    
    EnchantmentCost maximumCost();
    
    int anvilCost();
    
    List<EquipmentSlotGroup> activeSlots();
    
    RegistryKeySet<Enchantment> exclusiveWith();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends EnchantmentRegistryEntry, RegistryBuilder<Enchantment>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder description(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder supportedItems(final RegistryKeySet<ItemType> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder primaryItems(final RegistryKeySet<ItemType> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder weight(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder maxLevel(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder minimumCost(final EnchantmentCost p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder maximumCost(final EnchantmentCost p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder anvilCost(final int p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        default Builder activeSlots(final EquipmentSlotGroup... activeSlots) {
            return this.activeSlots(List.of(activeSlots));
        }
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder activeSlots(final Iterable<EquipmentSlotGroup> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder exclusiveWith(final RegistryKeySet<Enchantment> p0);
    }
    
    public interface EnchantmentCost
    {
        int baseCost();
        
        int additionalPerLevelCost();
        
        @Contract(value = "_,_ -> new", pure = true)
        default EnchantmentCost of(final int baseCost, final int additionalPerLevelCost) {
            record Impl(int baseCost, int additionalPerLevelCost) implements EnchantmentCost {}
            
            return new Impl(baseCost, additionalPerLevelCost);
        }
    }
}

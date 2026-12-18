// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.enchantments;

import org.bukkit.inventory.EquipmentSlot;
import java.util.Set;
import org.bukkit.entity.EntityCategory;
import io.papermc.paper.enchantments.EnchantmentRarity;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

@Deprecated(since = "1.20.3", forRemoval = true)
public abstract class EnchantmentWrapper extends Enchantment
{
    protected EnchantmentWrapper() {
    }
    
    @NotNull
    public Enchantment getEnchantment() {
        return this;
    }
    
    @NotNull
    @Override
    public Component displayName(final int level) {
        return this.getEnchantment().displayName(level);
    }
    
    @NotNull
    @Override
    public String translationKey() {
        return this.getEnchantment().translationKey();
    }
    
    @Override
    public boolean isTradeable() {
        return this.getEnchantment().isTradeable();
    }
    
    @Override
    public boolean isDiscoverable() {
        return this.getEnchantment().isDiscoverable();
    }
    
    @Override
    public int getMinModifiedCost(final int level) {
        return this.getEnchantment().getMinModifiedCost(level);
    }
    
    @Override
    public int getMaxModifiedCost(final int level) {
        return this.getEnchantment().getMaxModifiedCost(level);
    }
    
    @NotNull
    @Override
    public EnchantmentRarity getRarity() {
        return this.getEnchantment().getRarity();
    }
    
    @Override
    public float getDamageIncrease(final int level, @NotNull final EntityCategory entityCategory) {
        return this.getEnchantment().getDamageIncrease(level, entityCategory);
    }
    
    @NotNull
    @Override
    public Set<EquipmentSlot> getActiveSlots() {
        return this.getEnchantment().getActiveSlots();
    }
}

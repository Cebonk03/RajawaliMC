/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.enchantments;

import io.papermc.paper.enchantments.EnchantmentRarity;
import java.util.Set;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.EntityCategory;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;

@Deprecated(since="1.20.3", forRemoval=true)
public abstract class EnchantmentWrapper
extends Enchantment {
    protected EnchantmentWrapper() {
    }

    @NotNull
    public Enchantment getEnchantment() {
        return this;
    }

    @Override
    @NotNull
    public Component displayName(int level) {
        return this.getEnchantment().displayName(level);
    }

    @Override
    @NotNull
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
    public int getMinModifiedCost(int level) {
        return this.getEnchantment().getMinModifiedCost(level);
    }

    @Override
    public int getMaxModifiedCost(int level) {
        return this.getEnchantment().getMaxModifiedCost(level);
    }

    @Override
    @NotNull
    public EnchantmentRarity getRarity() {
        return this.getEnchantment().getRarity();
    }

    @Override
    public float getDamageIncrease(int level, @NotNull EntityCategory entityCategory) {
        return this.getEnchantment().getDamageIncrease(level, entityCategory);
    }

    @Override
    @NotNull
    public Set<EquipmentSlot> getActiveSlots() {
        return this.getEnchantment().getActiveSlots();
    }
}


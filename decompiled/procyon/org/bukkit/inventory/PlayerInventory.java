// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.entity.HumanEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface PlayerInventory extends Inventory
{
    @Nullable
    ItemStack[] getArmorContents();
    
    @Nullable
    ItemStack[] getExtraContents();
    
    @Nullable
    ItemStack getHelmet();
    
    @Nullable
    ItemStack getChestplate();
    
    @Nullable
    ItemStack getLeggings();
    
    @Nullable
    ItemStack getBoots();
    
    void setItem(final int p0, @Nullable final ItemStack p1);
    
    void setItem(@NotNull final EquipmentSlot p0, @Nullable final ItemStack p1);
    
    @NotNull
    ItemStack getItem(@NotNull final EquipmentSlot p0);
    
    void setArmorContents(@Nullable final ItemStack[] p0);
    
    void setExtraContents(@Nullable final ItemStack[] p0);
    
    void setHelmet(@Nullable final ItemStack p0);
    
    void setChestplate(@Nullable final ItemStack p0);
    
    void setLeggings(@Nullable final ItemStack p0);
    
    void setBoots(@Nullable final ItemStack p0);
    
    @NotNull
    ItemStack getItemInMainHand();
    
    void setItemInMainHand(@Nullable final ItemStack p0);
    
    @NotNull
    ItemStack getItemInOffHand();
    
    void setItemInOffHand(@Nullable final ItemStack p0);
    
    @Deprecated(since = "1.9")
    @NotNull
    ItemStack getItemInHand();
    
    @Deprecated(since = "1.9")
    void setItemInHand(@Nullable final ItemStack p0);
    
    int getHeldItemSlot();
    
    void setHeldItemSlot(final int p0);
    
    @Nullable
    HumanEntity getHolder();
}

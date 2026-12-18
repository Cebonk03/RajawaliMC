// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.BeaconInventory;
import org.bukkit.inventory.InventoryView;

public interface BeaconView extends InventoryView
{
    @NotNull
    BeaconInventory getTopInventory();
    
    int getTier();
    
    @Nullable
    PotionEffectType getPrimaryEffect();
    
    @Nullable
    PotionEffectType getSecondaryEffect();
    
    void setPrimaryEffect(@Nullable final PotionEffectType p0);
    
    void setSecondaryEffect(@Nullable final PotionEffectType p0);
}

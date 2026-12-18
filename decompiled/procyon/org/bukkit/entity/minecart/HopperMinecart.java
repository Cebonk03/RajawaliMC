// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity.minecart;

import com.destroystokyo.paper.loottable.LootableEntityInventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.entity.Minecart;

public interface HopperMinecart extends Minecart, InventoryHolder, LootableEntityInventory
{
    boolean isEnabled();
    
    void setEnabled(final boolean p0);
    
    @Deprecated(forRemoval = true, since = "1.19.4")
    int getPickupCooldown();
    
    @Deprecated(forRemoval = true, since = "1.19.4")
    void setPickupCooldown(final int p0);
}

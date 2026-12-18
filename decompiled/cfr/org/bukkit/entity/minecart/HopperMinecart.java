/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity.minecart;

import com.destroystokyo.paper.loottable.LootableEntityInventory;
import org.bukkit.entity.Minecart;
import org.bukkit.inventory.InventoryHolder;

public interface HopperMinecart
extends Minecart,
InventoryHolder,
LootableEntityInventory {
    public boolean isEnabled();

    public void setEnabled(boolean var1);

    @Deprecated(forRemoval=true, since="1.19.4")
    public int getPickupCooldown();

    @Deprecated(forRemoval=true, since="1.19.4")
    public void setPickupCooldown(int var1);
}


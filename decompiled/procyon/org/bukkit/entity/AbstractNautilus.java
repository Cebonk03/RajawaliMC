// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ArmoredSaddledMountInventory;
import org.jspecify.annotations.NullMarked;
import org.bukkit.inventory.InventoryHolder;

@NullMarked
public interface AbstractNautilus extends Tameable, InventoryHolder, Vehicle
{
    ArmoredSaddledMountInventory getInventory();
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.util;

import net.kyori.adventure.text.Component;
import org.bukkit.craftbukkit.inventory.CraftInventoryCustom;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.InventoryHolder;

public class CraftCustomInventoryConverter implements CraftInventoryCreator.InventoryConverter
{
    @Override
    public Inventory createInventory(final InventoryHolder holder, final InventoryType type) {
        return new CraftInventoryCustom(holder, type);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final Component title) {
        return new CraftInventoryCustom(owner, type, title);
    }
    
    @Override
    public Inventory createInventory(final InventoryHolder owner, final InventoryType type, final String title) {
        return new CraftInventoryCustom(owner, type, title);
    }
    
    public Inventory createInventory(final InventoryHolder owner, final int size) {
        return new CraftInventoryCustom(owner, size);
    }
    
    public Inventory createInventory(final InventoryHolder owner, final int size, final Component title) {
        return new CraftInventoryCustom(owner, size, title);
    }
    
    public Inventory createInventory(final InventoryHolder owner, final int size, final String title) {
        return new CraftInventoryCustom(owner, size, title);
    }
}

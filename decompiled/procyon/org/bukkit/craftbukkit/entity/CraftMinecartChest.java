// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.inventory.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory;
import org.bukkit.entity.minecart.StorageMinecart;

public class CraftMinecartChest extends CraftMinecartContainer implements StorageMinecart, PaperLootableEntityInventory
{
    private final CraftInventory inventory;
    
    public CraftMinecartChest(final CraftServer server, final MinecartChest entity) {
        super(server, entity);
        this.inventory = new CraftInventory(entity);
    }
    
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.Container;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.inventory.Inventory;
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory;
import org.bukkit.entity.ChestBoat;

public abstract class CraftChestBoat extends CraftBoat implements ChestBoat, PaperLootableEntityInventory
{
    private final Inventory inventory;
    
    public CraftChestBoat(final CraftServer server, final AbstractChestBoat entity) {
        super(server, entity);
        this.inventory = new CraftInventory(entity);
    }
    
    @Override
    public AbstractChestBoat getHandle() {
        return (AbstractChestBoat)super.entity;
    }
    
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}

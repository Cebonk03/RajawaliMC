// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import org.bukkit.inventory.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.craftbukkit.inventory.CraftInventory;
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory;
import org.bukkit.entity.minecart.HopperMinecart;

public class CraftMinecartHopper extends CraftMinecartContainer implements HopperMinecart, PaperLootableEntityInventory
{
    private final CraftInventory inventory;
    
    public CraftMinecartHopper(final CraftServer server, final MinecartHopper entity) {
        super(server, entity);
        this.inventory = new CraftInventory(entity);
    }
    
    @Override
    public MinecartHopper getHandle() {
        return (MinecartHopper)super.entity;
    }
    
    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
    
    @Override
    public boolean isEnabled() {
        return this.getHandle().isEnabled();
    }
    
    @Override
    public void setEnabled(final boolean enabled) {
        this.getHandle().setEnabled(enabled);
    }
    
    @Override
    public int getPickupCooldown() {
        throw new UnsupportedOperationException("Hopper minecarts don't have cooldowns");
    }
    
    @Override
    public void setPickupCooldown(final int cooldown) {
        throw new UnsupportedOperationException("Hopper minecarts don't have cooldowns");
    }
}

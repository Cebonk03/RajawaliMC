// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.OminousItemSpawner;

public class CraftOminousItemSpawner extends CraftEntity implements OminousItemSpawner
{
    public CraftOminousItemSpawner(final CraftServer server, final net.minecraft.world.entity.OminousItemSpawner entity) {
        super(server, entity);
    }
    
    @Override
    public net.minecraft.world.entity.OminousItemSpawner getHandle() {
        return (net.minecraft.world.entity.OminousItemSpawner)super.entity;
    }
    
    @Override
    public ItemStack getItem() {
        return CraftItemStack.asBukkitCopy(this.getHandle().getItem());
    }
    
    @Override
    public void setItem(final ItemStack item) {
        this.getHandle().setItem(CraftItemStack.asNMSCopy(item));
    }
    
    @Override
    public long getSpawnItemAfterTicks() {
        return this.getHandle().spawnItemAfterTicks;
    }
    
    @Override
    public void setSpawnItemAfterTicks(final long ticks) {
        this.getHandle().spawnItemAfterTicks = ticks;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecartContainer;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import org.bukkit.craftbukkit.CraftServer;
import com.destroystokyo.paper.loottable.PaperLootableEntityInventory;

public abstract class CraftMinecartContainer extends CraftMinecart implements PaperLootableEntityInventory
{
    public CraftMinecartContainer(final CraftServer server, final AbstractMinecart entity) {
        super(server, entity);
    }
    
    @Override
    public AbstractMinecartContainer getHandle() {
        return (AbstractMinecartContainer)super.entity;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity;

import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.Vehicle;

public abstract class CraftVehicle extends CraftEntity implements Vehicle
{
    public CraftVehicle(final CraftServer server, final net.minecraft.world.entity.Entity entity) {
        super(server, entity);
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity.boat;

import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.boat.BambooChestRaft;
import org.bukkit.craftbukkit.entity.CraftChestBoat;

public class CraftBambooChestRaft extends CraftChestBoat implements BambooChestRaft
{
    public CraftBambooChestRaft(final CraftServer server, final AbstractChestBoat entity) {
        super(server, entity);
    }
}

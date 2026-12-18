// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity.boat;

import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.boat.OakChestBoat;
import org.bukkit.craftbukkit.entity.CraftChestBoat;

public class CraftOakChestBoat extends CraftChestBoat implements OakChestBoat
{
    public CraftOakChestBoat(final CraftServer server, final AbstractChestBoat entity) {
        super(server, entity);
    }
}

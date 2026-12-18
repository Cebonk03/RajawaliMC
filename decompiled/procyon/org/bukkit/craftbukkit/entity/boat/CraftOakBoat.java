// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.entity.boat;

import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.entity.boat.OakBoat;
import org.bukkit.craftbukkit.entity.CraftBoat;

public class CraftOakBoat extends CraftBoat implements OakBoat
{
    public CraftOakBoat(final CraftServer server, final AbstractBoat entity) {
        super(server, entity);
    }
}

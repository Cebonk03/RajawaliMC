// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.raid;

import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Raid;
import org.bukkit.event.world.WorldEvent;

public abstract class RaidEvent extends WorldEvent
{
    private final Raid raid;
    
    protected RaidEvent(@NotNull final Raid raid, @NotNull final World world) {
        super(world);
        this.raid = raid;
    }
    
    @NotNull
    public Raid getRaid() {
        return this.raid;
    }
}

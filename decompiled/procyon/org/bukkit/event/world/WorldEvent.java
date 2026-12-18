// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.Event;

public abstract class WorldEvent extends Event
{
    protected final World world;
    
    protected WorldEvent(@NotNull final World world) {
        this(world, false);
    }
    
    protected WorldEvent(@NotNull final World world, final boolean isAsync) {
        super(isAsync);
        this.world = world;
    }
    
    @NotNull
    public World getWorld() {
        return this.world;
    }
}

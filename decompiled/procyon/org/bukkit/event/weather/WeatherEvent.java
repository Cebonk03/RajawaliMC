// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.weather;

import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.Event;

public abstract class WeatherEvent extends Event
{
    protected World world;
    
    protected WeatherEvent(@NotNull final World where) {
        this.world = where;
    }
    
    @NotNull
    public final World getWorld() {
        return this.world;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.map;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public abstract class MapRenderer
{
    private boolean contextual;
    
    public MapRenderer() {
        this(false);
    }
    
    public MapRenderer(final boolean contextual) {
        this.contextual = contextual;
    }
    
    public final boolean isContextual() {
        return this.contextual;
    }
    
    public void initialize(@NotNull final MapView map) {
    }
    
    public abstract void render(@NotNull final MapView p0, @NotNull final MapCanvas p1, @NotNull final Player p2);
}

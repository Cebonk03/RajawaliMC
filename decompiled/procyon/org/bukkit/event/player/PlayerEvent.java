// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public abstract class PlayerEvent extends Event
{
    protected Player player;
    
    protected PlayerEvent(@NotNull final Player player) {
        this.player = player;
    }
    
    protected PlayerEvent(@NotNull final Player player, final boolean async) {
        super(async);
        this.player = player;
    }
    
    @NotNull
    public final Player getPlayer() {
        return this.player;
    }
}

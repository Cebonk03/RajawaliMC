// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.hanging;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Hanging;
import org.bukkit.event.Event;

public abstract class HangingEvent extends Event
{
    protected Hanging hanging;
    
    protected HangingEvent(@NotNull final Hanging painting) {
        this.hanging = painting;
    }
    
    @NotNull
    public Hanging getEntity() {
        return this.hanging;
    }
}

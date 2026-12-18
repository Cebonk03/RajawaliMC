// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Pig;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.PigZombie;
import org.bukkit.event.Cancellable;
import com.destroystokyo.paper.event.entity.EntityZapEvent;

public class PigZapEvent extends EntityZapEvent implements Cancellable
{
    private final PigZombie zombifiedPiglin;
    private final LightningStrike bolt;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PigZapEvent(@NotNull final Pig pig, @NotNull final LightningStrike bolt, @NotNull final PigZombie zombifiedPiglin) {
        super(pig, bolt, zombifiedPiglin);
        this.bolt = bolt;
        this.zombifiedPiglin = zombifiedPiglin;
    }
    
    @NotNull
    @Override
    public Pig getEntity() {
        return (Pig)this.entity;
    }
    
    @NotNull
    public LightningStrike getLightning() {
        return this.bolt;
    }
    
    @Deprecated(since = "1.13.2")
    @NotNull
    public PigZombie getPigZombie() {
        return this.zombifiedPiglin;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.raid;

import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Raid;
import org.bukkit.entity.Raider;
import java.util.List;
import org.bukkit.event.HandlerList;

public class RaidSpawnWaveEvent extends RaidEvent
{
    private static final HandlerList HANDLER_LIST;
    private final List<Raider> raiders;
    private final Raider leader;
    
    @ApiStatus.Internal
    public RaidSpawnWaveEvent(@NotNull final Raid raid, @NotNull final World world, @NotNull final Raider leader, @NotNull final List<Raider> raiders) {
        super(raid, world);
        this.raiders = raiders;
        this.leader = leader;
    }
    
    @NotNull
    public List<Raider> getRaiders() {
        return Collections.unmodifiableList((List<? extends Raider>)this.raiders);
    }
    
    @NotNull
    public Raider getPatrolLeader() {
        return this.leader;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return RaidSpawnWaveEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return RaidSpawnWaveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}

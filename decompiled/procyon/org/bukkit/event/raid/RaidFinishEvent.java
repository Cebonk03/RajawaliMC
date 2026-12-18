// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.raid;

import java.util.Collections;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Raid;
import org.bukkit.entity.Player;
import java.util.List;
import org.bukkit.event.HandlerList;

public class RaidFinishEvent extends RaidEvent
{
    private static final HandlerList HANDLER_LIST;
    private final List<Player> winners;
    
    @ApiStatus.Internal
    public RaidFinishEvent(@NotNull final Raid raid, @NotNull final World world, @NotNull final List<Player> winners) {
        super(raid, world);
        this.winners = winners;
    }
    
    @NotNull
    public List<Player> getWinners() {
        return Collections.unmodifiableList((List<? extends Player>)this.winners);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return RaidFinishEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return RaidFinishEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}

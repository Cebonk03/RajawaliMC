// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import io.papermc.paper.block.bed.BedRuleResult;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.jetbrains.annotations.NotNull;
import io.papermc.paper.block.bed.BedEnterAction;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerBedEnterEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block bed;
    private final BedEnterResult bedEnterResult;
    @NotNull
    private final BedEnterAction enterAction;
    private Result useBed;
    
    @ApiStatus.Internal
    public PlayerBedEnterEvent(@NotNull final Player player, @NotNull final Block bed, @NotNull final BedEnterResult bedEnterResult, @NotNull final BedEnterAction enterAction) {
        super(player);
        this.useBed = Result.DEFAULT;
        this.bed = bed;
        this.bedEnterResult = bedEnterResult;
        this.enterAction = enterAction;
    }
    
    @NotNull
    public Block getBed() {
        return this.bed;
    }
    
    @NotNull
    @ApiStatus.Obsolete(since = "1.21.11")
    @Deprecated
    public BedEnterResult getBedEnterResult() {
        return this.bedEnterResult;
    }
    
    @ApiStatus.Experimental
    @NotNull
    public BedEnterAction enterAction() {
        return this.enterAction;
    }
    
    @NotNull
    public Result useBed() {
        return this.useBed;
    }
    
    public void setUseBed(@NotNull final Result useBed) {
        this.useBed = useBed;
    }
    
    @Override
    public boolean isCancelled() {
        return this.useBed == Result.DENY || (this.useBed == Result.DEFAULT && this.enterAction.canSleep() != BedRuleResult.ALLOWED);
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.setUseBed(cancel ? Result.DENY : ((this.useBed() == Result.DENY) ? Result.DEFAULT : this.useBed()));
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerBedEnterEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerBedEnterEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    @ApiStatus.Obsolete(since = "1.21.11")
    public enum BedEnterResult
    {
        OK, 
        NOT_POSSIBLE_HERE, 
        NOT_POSSIBLE_NOW, 
        TOO_FAR_AWAY, 
        OBSTRUCTED, 
        NOT_SAFE, 
        OTHER_PROBLEM, 
        EXPLOSION;
    }
}

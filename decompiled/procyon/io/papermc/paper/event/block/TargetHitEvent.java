// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.entity.Projectile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.ProjectileHitEvent;

@NullMarked
public class TargetHitEvent extends ProjectileHitEvent
{
    private static final HandlerList HANDLER_LIST;
    private int signalStrength;
    
    @ApiStatus.Internal
    public TargetHitEvent(final Projectile projectile, final Block block, final BlockFace blockFace, final int signalStrength) {
        super(projectile, null, block, blockFace);
        this.signalStrength = signalStrength;
    }
    
    public int getSignalStrength() {
        return this.signalStrength;
    }
    
    public void setSignalStrength(final int signalStrength) {
        Preconditions.checkArgument(signalStrength >= 0 && signalStrength <= 15, "Signal strength out of range (%s), must be in range [0,15]", signalStrength);
        this.signalStrength = signalStrength;
    }
    
    @Override
    public HandlerList getHandlers() {
        return TargetHitEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return TargetHitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}

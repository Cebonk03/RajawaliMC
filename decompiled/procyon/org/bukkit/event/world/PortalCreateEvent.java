// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.block.BlockState;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PortalCreateEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<BlockState> blocks;
    private final Entity entity;
    private final CreateReason reason;
    private boolean cancelled;
    
    @Deprecated(since = "1.14.1", forRemoval = true)
    @ApiStatus.Internal
    public PortalCreateEvent(@NotNull final List<BlockState> blocks, @NotNull final World world, @NotNull final CreateReason reason) {
        this(blocks, world, null, reason);
    }
    
    @ApiStatus.Internal
    public PortalCreateEvent(@NotNull final List<BlockState> blocks, @NotNull final World world, @Nullable final Entity entity, @NotNull final CreateReason reason) {
        super(world);
        this.blocks = blocks;
        this.entity = entity;
        this.reason = reason;
    }
    
    @NotNull
    public List<BlockState> getBlocks() {
        return this.blocks;
    }
    
    @Nullable
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public CreateReason getReason() {
        return this.reason;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PortalCreateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PortalCreateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum CreateReason
    {
        FIRE, 
        NETHER_PAIR, 
        END_PLATFORM;
    }
}

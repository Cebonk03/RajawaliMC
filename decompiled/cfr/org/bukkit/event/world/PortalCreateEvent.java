/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.world;

import java.util.List;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PortalCreateEvent
extends WorldEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final List<BlockState> blocks;
    private final Entity entity;
    private final CreateReason reason;
    private boolean cancelled;
    private static transient /* synthetic */ String txUCVneWqk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.14.1", forRemoval=true)
    @ApiStatus.Internal
    public PortalCreateEvent(@NotNull List<BlockState> blocks, @NotNull World world, @NotNull CreateReason reason) {
        this(blocks, world, null, reason);
    }

    @ApiStatus.Internal
    public PortalCreateEvent(@NotNull List<BlockState> blocks, @NotNull World world, @Nullable Entity entity, @NotNull CreateReason reason) {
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
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public static enum CreateReason {
        FIRE,
        NETHER_PAIR,
        END_PLATFORM;

    }
}


// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockState;
import java.util.List;
import org.bukkit.entity.Player;
import org.bukkit.TreeType;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class StructureGrowEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Location location;
    private final TreeType species;
    private final boolean bonemeal;
    private final Player player;
    private final List<BlockState> blocks;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public StructureGrowEvent(@NotNull final Location location, @NotNull final TreeType species, final boolean bonemeal, @Nullable final Player player, @NotNull final List<BlockState> blocks) {
        super(location.getWorld());
        this.location = location;
        this.species = species;
        this.bonemeal = bonemeal;
        this.player = player;
        this.blocks = blocks;
    }
    
    @NotNull
    public Location getLocation() {
        return this.location.clone();
    }
    
    @NotNull
    public TreeType getSpecies() {
        return this.species;
    }
    
    public boolean isFromBonemeal() {
        return this.bonemeal;
    }
    
    @Nullable
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public List<BlockState> getBlocks() {
        return this.blocks;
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
        return StructureGrowEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return StructureGrowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}

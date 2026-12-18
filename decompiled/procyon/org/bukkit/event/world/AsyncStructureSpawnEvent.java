// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.util.BoundingBox;
import org.bukkit.generator.structure.Structure;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class AsyncStructureSpawnEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Structure structure;
    private final BoundingBox boundingBox;
    private final int chunkX;
    private final int chunkZ;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AsyncStructureSpawnEvent(@NotNull final World world, @NotNull final Structure structure, @NotNull final BoundingBox boundingBox, final int chunkX, final int chunkZ) {
        super(world, true);
        this.structure = structure;
        this.boundingBox = boundingBox;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }
    
    @NotNull
    public Structure getStructure() {
        return this.structure;
    }
    
    @NotNull
    public BoundingBox getBoundingBox() {
        return this.boundingBox.clone();
    }
    
    public int getChunkX() {
        return this.chunkX;
    }
    
    public int getChunkZ() {
        return this.chunkZ;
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
        return AsyncStructureSpawnEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AsyncStructureSpawnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}

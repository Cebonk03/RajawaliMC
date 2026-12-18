// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import java.util.Collections;
import org.jetbrains.annotations.Nullable;
import com.google.common.base.Preconditions;
import java.util.LinkedHashMap;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.util.EntityTransformer;
import org.bukkit.util.BlockTransformer;
import org.bukkit.NamespacedKey;
import java.util.Map;
import org.bukkit.util.BoundingBox;
import org.bukkit.generator.structure.Structure;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public class AsyncStructureGenerateEvent extends WorldEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Cause cause;
    private final Structure structure;
    private final BoundingBox boundingBox;
    private final int originalChunkX;
    private final int originalChunkZ;
    private final int chunkX;
    private final int chunkZ;
    private final Map<NamespacedKey, BlockTransformer> blockTransformers;
    private final Map<NamespacedKey, EntityTransformer> entityTransformers;
    
    @ApiStatus.Internal
    public AsyncStructureGenerateEvent(@NotNull final World world, final boolean async, @NotNull final Cause cause, @NotNull final Structure structure, @NotNull final BoundingBox boundingBox, final int originalChunkX, final int originalChunkZ, final int chunkX, final int chunkZ) {
        super(world, async);
        this.blockTransformers = new LinkedHashMap<NamespacedKey, BlockTransformer>();
        this.entityTransformers = new LinkedHashMap<NamespacedKey, EntityTransformer>();
        this.cause = cause;
        this.structure = structure;
        this.boundingBox = boundingBox;
        this.originalChunkX = originalChunkX;
        this.originalChunkZ = originalChunkZ;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }
    
    @NotNull
    public Cause getCause() {
        return this.cause;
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
    
    @Nullable
    public BlockTransformer getBlockTransformer(@NotNull final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        return this.blockTransformers.get(key);
    }
    
    public void setBlockTransformer(@NotNull final NamespacedKey key, @NotNull final BlockTransformer transformer) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        Preconditions.checkArgument(transformer != null, (Object)"BlockTransformer cannot be null");
        this.blockTransformers.put(key, transformer);
    }
    
    public void removeBlockTransformer(@NotNull final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        this.blockTransformers.remove(key);
    }
    
    public void clearBlockTransformers() {
        this.blockTransformers.clear();
    }
    
    @NotNull
    public Map<NamespacedKey, BlockTransformer> getBlockTransformers() {
        return Collections.unmodifiableMap((Map<? extends NamespacedKey, ? extends BlockTransformer>)this.blockTransformers);
    }
    
    @Nullable
    public EntityTransformer getEntityTransformer(@NotNull final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        return this.entityTransformers.get(key);
    }
    
    public void setEntityTransformer(@NotNull final NamespacedKey key, @NotNull final EntityTransformer transformer) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        Preconditions.checkArgument(transformer != null, (Object)"EntityTransformer cannot be null");
        this.entityTransformers.put(key, transformer);
    }
    
    public void removeEntityTransformer(@NotNull final NamespacedKey key) {
        Preconditions.checkArgument(key != null, (Object)"NamespacedKey cannot be null");
        this.entityTransformers.remove(key);
    }
    
    public void clearEntityTransformers() {
        this.entityTransformers.clear();
    }
    
    @NotNull
    public Map<NamespacedKey, EntityTransformer> getEntityTransformers() {
        return Collections.unmodifiableMap((Map<? extends NamespacedKey, ? extends EntityTransformer>)this.entityTransformers);
    }
    
    public int getOriginalChunkX() {
        return this.originalChunkX;
    }
    
    public int getOriginalChunkZ() {
        return this.originalChunkZ;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return AsyncStructureGenerateEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AsyncStructureGenerateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        COMMAND, 
        WORLD_GENERATION, 
        CUSTOM;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.entity.Player;
import org.bukkit.generator.structure.Structure;
import org.bukkit.generator.structure.GeneratedStructure;
import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.bukkit.plugin.Plugin;
import java.util.Collection;
import java.util.function.Predicate;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Entity;
import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.persistence.PersistentDataHolder;

public interface Chunk extends PersistentDataHolder
{
    int getX();
    
    int getZ();
    
    default long getChunkKey() {
        return getChunkKey(this.getX(), this.getZ());
    }
    
    default long getChunkKey(@NotNull final Location loc) {
        return getChunkKey((int)Math.floor(loc.getX()) >> 4, (int)Math.floor(loc.getZ()) >> 4);
    }
    
    default long getChunkKey(final int x, final int z) {
        return ((long)x & 0xFFFFFFFFL) | ((long)z & 0xFFFFFFFFL) << 32;
    }
    
    @NotNull
    World getWorld();
    
    @NotNull
    Block getBlock(final int p0, final int p1, final int p2);
    
    @NotNull
    default ChunkSnapshot getChunkSnapshot() {
        return this.getChunkSnapshot(true, false, false);
    }
    
    @NotNull
    default ChunkSnapshot getChunkSnapshot(final boolean includeMaxBlockY, final boolean includeBiome, final boolean includeBiomeTempRain) {
        return this.getChunkSnapshot(includeMaxBlockY, includeBiome, includeBiomeTempRain, true);
    }
    
    @NotNull
    ChunkSnapshot getChunkSnapshot(final boolean p0, final boolean p1, final boolean p2, final boolean p3);
    
    boolean isEntitiesLoaded();
    
    @NotNull
    Entity[] getEntities();
    
    @NotNull
    default BlockState[] getTileEntities() {
        return this.getTileEntities(true);
    }
    
    @NotNull
    BlockState[] getTileEntities(final boolean p0);
    
    @NotNull
    Collection<BlockState> getTileEntities(final Predicate<? super Block> p0, final boolean p1);
    
    boolean isGenerated();
    
    boolean isLoaded();
    
    boolean load(final boolean p0);
    
    boolean load();
    
    boolean unload(final boolean p0);
    
    boolean unload();
    
    boolean isSlimeChunk();
    
    boolean isForceLoaded();
    
    void setForceLoaded(final boolean p0);
    
    boolean addPluginChunkTicket(@NotNull final Plugin p0);
    
    boolean removePluginChunkTicket(@NotNull final Plugin p0);
    
    @NotNull
    Collection<Plugin> getPluginChunkTickets();
    
    long getInhabitedTime();
    
    void setInhabitedTime(final long p0);
    
    boolean contains(@NotNull final BlockData p0);
    
    boolean contains(@NotNull final Biome p0);
    
    @NotNull
    LoadLevel getLoadLevel();
    
    @NotNull
    Collection<GeneratedStructure> getStructures();
    
    @NotNull
    Collection<GeneratedStructure> getStructures(@NotNull final Structure p0);
    
    @NotNull
    Collection<Player> getPlayersSeeingChunk();
    
    public enum LoadLevel
    {
        INACCESSIBLE, 
        BORDER, 
        TICKING, 
        ENTITY_TICKING, 
        UNLOADED;
    }
}

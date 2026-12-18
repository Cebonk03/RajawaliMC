// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import java.util.Iterator;
import net.minecraft.world.entity.MobCategory;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.server.level.ChunkMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;

public class LocalMobCapCalculator
{
    private final Long2ObjectMap<List<ServerPlayer>> playersNearChunk;
    private final Map<ServerPlayer, MobCounts> playerMobCounts;
    private final ChunkMap chunkMap;
    
    public LocalMobCapCalculator(final ChunkMap chunkMap) {
        this.playersNearChunk = new Long2ObjectOpenHashMap<List<ServerPlayer>>();
        this.playerMobCounts = (Map<ServerPlayer, MobCounts>)Maps.newHashMap();
        this.chunkMap = chunkMap;
    }
    
    private List<ServerPlayer> getPlayersNear(final ChunkPos pos) {
        return this.playersNearChunk.computeIfAbsent(pos.toLong(), key -> this.chunkMap.getPlayersCloseForSpawning(pos));
    }
    
    public void addMob(final ChunkPos pos, final MobCategory category) {
        for (final ServerPlayer serverPlayer : this.getPlayersNear(pos)) {
            this.playerMobCounts.computeIfAbsent(serverPlayer, key -> new MobCounts()).add(category);
        }
    }
    
    public boolean canSpawn(final MobCategory category, final ChunkPos pos) {
        for (final ServerPlayer serverPlayer : this.getPlayersNear(pos)) {
            final MobCounts mobCounts = this.playerMobCounts.get(serverPlayer);
            if (mobCounts == null || mobCounts.canSpawn(category)) {
                return true;
            }
        }
        return false;
    }
    
    static class MobCounts
    {
        private final int[] counts;
        
        MobCounts() {
            this.counts = new int[MobCategory.values().length];
        }
        
        public void add(final MobCategory category) {
            final int[] counts = this.counts;
            final int ordinal = category.ordinal();
            ++counts[ordinal];
        }
        
        public boolean canSpawn(final MobCategory category) {
            return this.counts[category.ordinal()] < category.getMaxInstancesPerChunk();
        }
    }
}

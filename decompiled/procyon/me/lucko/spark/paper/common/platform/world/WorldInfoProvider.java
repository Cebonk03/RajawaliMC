// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform.world;

import java.util.Collection;

public interface WorldInfoProvider
{
    public static final WorldInfoProvider NO_OP = new WorldInfoProvider() {
        @Override
        public CountsResult pollCounts() {
            return null;
        }
        
        @Override
        public WorldInfoProvider.ChunksResult<? extends ChunkInfo<?>> pollChunks() {
            return null;
        }
        
        @Override
        public WorldInfoProvider.GameRulesResult pollGameRules() {
            return null;
        }
        
        @Override
        public Collection<WorldInfoProvider.DataPackInfo> pollDataPacks() {
            return null;
        }
    };
    
    CountsResult pollCounts();
    
    WorldInfoProvider.ChunksResult<? extends ChunkInfo<?>> pollChunks();
    
    WorldInfoProvider.GameRulesResult pollGameRules();
    
    Collection<WorldInfoProvider.DataPackInfo> pollDataPacks();
    
    default boolean mustCallSync() {
        return true;
    }
    
    public static final class CountsResult
    {
        private final int players;
        private final int entities;
        private final int tileEntities;
        private final int chunks;
        
        public CountsResult(final int players, final int entities, final int tileEntities, final int chunks) {
            this.players = players;
            this.entities = entities;
            this.tileEntities = tileEntities;
            this.chunks = chunks;
        }
        
        public int players() {
            return this.players;
        }
        
        public int entities() {
            return this.entities;
        }
        
        public int tileEntities() {
            return this.tileEntities;
        }
        
        public int chunks() {
            return this.chunks;
        }
    }
}

/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;

public class LocalMobCapCalculator {
    private final Long2ObjectMap<List<ServerPlayer>> playersNearChunk = new Long2ObjectOpenHashMap<List<ServerPlayer>>();
    private final Map<ServerPlayer, MobCounts> playerMobCounts = Maps.newHashMap();
    private final ChunkMap chunkMap;
    private static transient /* synthetic */ String EsZEJBDdOJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LocalMobCapCalculator(ChunkMap chunkMap) {
        this.chunkMap = chunkMap;
    }

    private List<ServerPlayer> getPlayersNear(ChunkPos pos) {
        return this.playersNearChunk.computeIfAbsent(pos.toLong(), key -> this.chunkMap.getPlayersCloseForSpawning(pos));
    }

    public void addMob(ChunkPos pos, MobCategory category) {
        for (ServerPlayer serverPlayer : this.getPlayersNear(pos)) {
            this.playerMobCounts.computeIfAbsent(serverPlayer, key -> new MobCounts()).add(category);
        }
    }

    public boolean canSpawn(MobCategory category, ChunkPos pos) {
        for (ServerPlayer serverPlayer : this.getPlayersNear(pos)) {
            MobCounts mobCounts = this.playerMobCounts.get(serverPlayer);
            if (mobCounts != null && !mobCounts.canSpawn(category)) continue;
            return true;
        }
        return false;
    }

    static class MobCounts {
        private final int[] counts = new int[MobCategory.values().length];
        private static transient /* synthetic */ String JzGNeapdYU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        MobCounts() {
        }

        public void add(MobCategory category) {
            int n = category.ordinal();
            this.counts[n] = this.counts[n] + 1;
        }

        public boolean canSpawn(MobCategory category) {
            return this.counts[category.ordinal()] < category.getMaxInstancesPerChunk();
        }
    }
}


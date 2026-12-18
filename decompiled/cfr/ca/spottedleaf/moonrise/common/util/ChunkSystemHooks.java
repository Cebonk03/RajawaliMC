/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.moonrise.common.util;

import ca.spottedleaf.concurrentutil.util.Priority;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkSystemHooks {
    public void scheduleChunkTask(ServerLevel var1, int var2, int var3, Runnable var4);

    public void scheduleChunkTask(ServerLevel var1, int var2, int var3, Runnable var4, Priority var5);

    public void scheduleChunkLoad(ServerLevel var1, int var2, int var3, boolean var4, ChunkStatus var5, boolean var6, Priority var7, Consumer<ChunkAccess> var8);

    public void scheduleChunkLoad(ServerLevel var1, int var2, int var3, ChunkStatus var4, boolean var5, Priority var6, Consumer<ChunkAccess> var7);

    public void scheduleTickingState(ServerLevel var1, int var2, int var3, FullChunkStatus var4, boolean var5, Priority var6, Consumer<LevelChunk> var7);

    public List<ChunkHolder> getVisibleChunkHolders(ServerLevel var1);

    public List<ChunkHolder> getUpdatingChunkHolders(ServerLevel var1);

    public int getVisibleChunkHolderCount(ServerLevel var1);

    public int getUpdatingChunkHolderCount(ServerLevel var1);

    public boolean hasAnyChunkHolders(ServerLevel var1);

    public boolean screenEntity(ServerLevel var1, Entity var2, boolean var3, boolean var4);

    public void onChunkHolderCreate(ServerLevel var1, ChunkHolder var2);

    public void onChunkHolderDelete(ServerLevel var1, ChunkHolder var2);

    public void onChunkPreBorder(LevelChunk var1, ChunkHolder var2);

    public void onChunkBorder(LevelChunk var1, ChunkHolder var2);

    public void onChunkNotBorder(LevelChunk var1, ChunkHolder var2);

    public void onChunkPostNotBorder(LevelChunk var1, ChunkHolder var2);

    public void onChunkTicking(LevelChunk var1, ChunkHolder var2);

    public void onChunkNotTicking(LevelChunk var1, ChunkHolder var2);

    public void onChunkEntityTicking(LevelChunk var1, ChunkHolder var2);

    public void onChunkNotEntityTicking(LevelChunk var1, ChunkHolder var2);

    public ChunkHolder getUnloadingChunkHolder(ServerLevel var1, int var2, int var3);

    public int getSendViewDistance(ServerPlayer var1);

    public int getViewDistance(ServerPlayer var1);

    public int getTickViewDistance(ServerPlayer var1);

    public void addPlayerToDistanceMaps(ServerLevel var1, ServerPlayer var2);

    public void removePlayerFromDistanceMaps(ServerLevel var1, ServerPlayer var2);

    public void updateMaps(ServerLevel var1, ServerPlayer var2);

    public long[] getCounterTypesUncached(TicketType var1);
}


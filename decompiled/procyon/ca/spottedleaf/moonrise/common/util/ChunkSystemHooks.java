// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.common.util;

import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ChunkHolder;
import java.util.List;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Consumer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.server.level.ServerLevel;

public interface ChunkSystemHooks
{
    void scheduleChunkTask(final ServerLevel p0, final int p1, final int p2, final Runnable p3);
    
    void scheduleChunkTask(final ServerLevel p0, final int p1, final int p2, final Runnable p3, final Priority p4);
    
    void scheduleChunkLoad(final ServerLevel p0, final int p1, final int p2, final boolean p3, final ChunkStatus p4, final boolean p5, final Priority p6, final Consumer<ChunkAccess> p7);
    
    void scheduleChunkLoad(final ServerLevel p0, final int p1, final int p2, final ChunkStatus p3, final boolean p4, final Priority p5, final Consumer<ChunkAccess> p6);
    
    void scheduleTickingState(final ServerLevel p0, final int p1, final int p2, final FullChunkStatus p3, final boolean p4, final Priority p5, final Consumer<LevelChunk> p6);
    
    List<ChunkHolder> getVisibleChunkHolders(final ServerLevel p0);
    
    List<ChunkHolder> getUpdatingChunkHolders(final ServerLevel p0);
    
    int getVisibleChunkHolderCount(final ServerLevel p0);
    
    int getUpdatingChunkHolderCount(final ServerLevel p0);
    
    boolean hasAnyChunkHolders(final ServerLevel p0);
    
    boolean screenEntity(final ServerLevel p0, final Entity p1, final boolean p2, final boolean p3);
    
    void onChunkHolderCreate(final ServerLevel p0, final ChunkHolder p1);
    
    void onChunkHolderDelete(final ServerLevel p0, final ChunkHolder p1);
    
    void onChunkPreBorder(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkBorder(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkNotBorder(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkPostNotBorder(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkTicking(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkNotTicking(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkEntityTicking(final LevelChunk p0, final ChunkHolder p1);
    
    void onChunkNotEntityTicking(final LevelChunk p0, final ChunkHolder p1);
    
    ChunkHolder getUnloadingChunkHolder(final ServerLevel p0, final int p1, final int p2);
    
    int getSendViewDistance(final ServerPlayer p0);
    
    int getViewDistance(final ServerPlayer p0);
    
    int getTickViewDistance(final ServerPlayer p0);
    
    void addPlayerToDistanceMaps(final ServerLevel p0, final ServerPlayer p1);
    
    void removePlayerFromDistanceMaps(final ServerLevel p0, final ServerPlayer p1);
    
    void updateMaps(final ServerLevel p0, final ServerPlayer p1);
    
    long[] getCounterTypesUncached(final TicketType p0);
}

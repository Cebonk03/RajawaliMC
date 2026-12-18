// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.paper.util;

import ca.spottedleaf.moonrise.patches.chunk_system.player.RegionizedPlayerChunkLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ChunkHolder;
import java.util.List;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.function.Consumer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.concurrentutil.util.Priority;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.common.util.ChunkSystemHooks;

public abstract class BaseChunkSystemHooks implements ChunkSystemHooks
{
    @Override
    public void scheduleChunkTask(final ServerLevel level, final int chunkX, final int chunkZ, final Runnable run) {
        this.scheduleChunkTask(level, chunkX, chunkZ, run, Priority.NORMAL);
    }
    
    @Override
    public void scheduleChunkTask(final ServerLevel level, final int chunkX, final int chunkZ, final Runnable run, final Priority priority) {
        level.moonrise$getChunkTaskScheduler().scheduleChunkTask(chunkX, chunkZ, run, priority);
    }
    
    @Override
    public void scheduleChunkLoad(final ServerLevel level, final int chunkX, final int chunkZ, final boolean gen, final ChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<ChunkAccess> onComplete) {
        level.moonrise$getChunkTaskScheduler().scheduleChunkLoad(chunkX, chunkZ, gen, toStatus, addTicket, priority, onComplete);
    }
    
    @Override
    public void scheduleChunkLoad(final ServerLevel level, final int chunkX, final int chunkZ, final ChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<ChunkAccess> onComplete) {
        level.moonrise$getChunkTaskScheduler().scheduleChunkLoad(chunkX, chunkZ, toStatus, addTicket, priority, onComplete);
    }
    
    @Override
    public void scheduleTickingState(final ServerLevel level, final int chunkX, final int chunkZ, final FullChunkStatus toStatus, final boolean addTicket, final Priority priority, final Consumer<LevelChunk> onComplete) {
        level.moonrise$getChunkTaskScheduler().scheduleTickingState(chunkX, chunkZ, toStatus, addTicket, priority, onComplete);
    }
    
    @Override
    public List<ChunkHolder> getVisibleChunkHolders(final ServerLevel level) {
        return level.moonrise$getChunkTaskScheduler().chunkHolderManager.getOldChunkHolders();
    }
    
    @Override
    public List<ChunkHolder> getUpdatingChunkHolders(final ServerLevel level) {
        return level.moonrise$getChunkTaskScheduler().chunkHolderManager.getOldChunkHolders();
    }
    
    @Override
    public int getVisibleChunkHolderCount(final ServerLevel level) {
        return level.moonrise$getChunkTaskScheduler().chunkHolderManager.size();
    }
    
    @Override
    public int getUpdatingChunkHolderCount(final ServerLevel level) {
        return level.moonrise$getChunkTaskScheduler().chunkHolderManager.size();
    }
    
    @Override
    public boolean hasAnyChunkHolders(final ServerLevel level) {
        return this.getUpdatingChunkHolderCount(level) != 0;
    }
    
    @Override
    public void onChunkHolderCreate(final ServerLevel level, final ChunkHolder holder) {
    }
    
    @Override
    public void onChunkHolderDelete(final ServerLevel level, final ChunkHolder holder) {
    }
    
    @Override
    public void onChunkPreBorder(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).getChunkSource().moonrise$setFullChunk(chunk.getPos().x, chunk.getPos().z, chunk);
    }
    
    @Override
    public void onChunkBorder(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getLoadedChunks().add(chunk);
        chunk.loadCallback();
    }
    
    @Override
    public void onChunkNotBorder(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getLoadedChunks().remove(chunk);
        chunk.unloadCallback();
    }
    
    @Override
    public void onChunkPostNotBorder(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).getChunkSource().moonrise$setFullChunk(chunk.getPos().x, chunk.getPos().z, null);
    }
    
    @Override
    public void onChunkTicking(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getTickingChunks().add(chunk);
        if (!chunk.moonrise$isPostProcessingDone()) {
            chunk.postProcessGeneration((ServerLevel)chunk.getLevel());
        }
        ((ServerLevel)chunk.getLevel()).startTickingChunk(chunk);
    }
    
    @Override
    public void onChunkNotTicking(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getTickingChunks().remove(chunk);
    }
    
    @Override
    public void onChunkEntityTicking(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getEntityTickingChunks().add(chunk);
        ((ServerLevel)chunk.getLevel()).moonrise$markChunkForPlayerTicking(chunk);
    }
    
    @Override
    public void onChunkNotEntityTicking(final LevelChunk chunk, final ChunkHolder holder) {
        ((ServerLevel)chunk.getLevel()).moonrise$getEntityTickingChunks().remove(chunk);
        ((ServerLevel)chunk.getLevel()).moonrise$removeChunkForPlayerTicking(chunk);
    }
    
    @Override
    public ChunkHolder getUnloadingChunkHolder(final ServerLevel level, final int chunkX, final int chunkZ) {
        return null;
    }
    
    @Override
    public int getSendViewDistance(final ServerPlayer player) {
        return RegionizedPlayerChunkLoader.getAPISendViewDistance(player);
    }
    
    @Override
    public int getViewDistance(final ServerPlayer player) {
        return RegionizedPlayerChunkLoader.getAPIViewDistance(player);
    }
    
    @Override
    public int getTickViewDistance(final ServerPlayer player) {
        return RegionizedPlayerChunkLoader.getAPITickViewDistance(player);
    }
    
    @Override
    public void addPlayerToDistanceMaps(final ServerLevel world, final ServerPlayer player) {
        world.moonrise$getPlayerChunkLoader().addPlayer(player);
    }
    
    @Override
    public void removePlayerFromDistanceMaps(final ServerLevel world, final ServerPlayer player) {
        world.moonrise$getPlayerChunkLoader().removePlayer(player);
    }
    
    @Override
    public void updateMaps(final ServerLevel world, final ServerPlayer player) {
        world.moonrise$getPlayerChunkLoader().updatePlayer(player);
    }
}

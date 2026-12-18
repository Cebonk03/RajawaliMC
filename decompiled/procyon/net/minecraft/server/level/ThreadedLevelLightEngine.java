// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import com.mojang.logging.LogUtils;
import java.util.concurrent.CompletableFuture;
import java.util.function.IntSupplier;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Util;
import net.minecraft.util.thread.ConsecutiveExecutor;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.NewChunkHolder;
import java.util.Iterator;
import java.util.Set;
import java.util.Map;
import java.util.BitSet;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacket;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkTaskScheduler;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
import java.util.Collection;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightInterface;
import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import ca.spottedleaf.moonrise.patches.starlight.light.StarLightLightingProvider;
import net.minecraft.world.level.lighting.LevelLightEngine;

public class ThreadedLevelLightEngine extends LevelLightEngine implements AutoCloseable, StarLightLightingProvider
{
    public static final int DEFAULT_BATCH_SIZE = 1000;
    private static final Logger LOGGER;
    private final ChunkMap chunkMap;
    private final int taskPerBatch = 1000;
    private final AtomicLong chunkWorkCounter;
    
    private void queueTaskForSection(final int chunkX, final int chunkY, final int chunkZ, final Supplier<StarLightInterface.LightQueue.ChunkTasks> supplier) {
        final ServerLevel world = (ServerLevel)this.starlight$getLightEngine().getWorld();
        final ChunkAccess center = this.starlight$getLightEngine().getAnyChunkNow(chunkX, chunkZ);
        if (center == null || !center.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
            return;
        }
        final StarLightInterface.ServerLightQueue.ServerChunkTasks scheduledTask = supplier.get();
        if (scheduledTask == null) {
            return;
        }
        if (!scheduledTask.markTicketAdded()) {
            return;
        }
        final Long ticketId = this.chunkWorkCounter.getAndIncrement();
        final ChunkPos pos = new ChunkPos(chunkX, chunkZ);
        world.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(StarLightInterface.CHUNK_WORK_TICKET, pos, StarLightInterface.LIGHT_TICKET_LEVEL, ticketId);
        scheduledTask.queueOrRunTask(() -> world.moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(StarLightInterface.CHUNK_WORK_TICKET, pos, StarLightInterface.LIGHT_TICKET_LEVEL, ticketId));
    }
    
    @Override
    public final int starlight$serverRelightChunks(final Collection<ChunkPos> chunks0, final Consumer<ChunkPos> chunkLightCallback, final IntConsumer onComplete) {
        final Set<ChunkPos> chunks = new LinkedHashSet<ChunkPos>(chunks0);
        final Map<ChunkPos, Long> ticketIds = new HashMap<ChunkPos, Long>();
        final ServerLevel world = (ServerLevel)this.starlight$getLightEngine().getWorld();
        if (chunks.isEmpty()) {
            if (onComplete != null) {
                onComplete.accept(0);
            }
            return 0;
        }
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxZ = Integer.MIN_VALUE;
        int maxX = Integer.MIN_VALUE;
        final Iterator<ChunkPos> iterator = chunks.iterator();
        ChunkPos pos = null;
        while (iterator.hasNext()) {
            pos = iterator.next();
            minX = Math.min(pos.x, minX);
            minZ = Math.min(pos.z, minZ);
            maxX = Math.max(pos.x, maxX);
            maxZ = Math.max(pos.z, maxZ);
            final Long id = ChunkTaskScheduler.getNextChunkRelightId();
            world.moonrise$getChunkTaskScheduler().chunkHolderManager.addTicketAtLevel(ChunkTaskScheduler.CHUNK_RELIGHT, pos, StarLightInterface.LIGHT_TICKET_LEVEL, id);
            ticketIds.put(pos, id);
            final ChunkAccess chunk = (ChunkAccess)world.getChunkSource().getChunkForLighting(pos.x, pos.z);
            if (chunk == null || !chunk.isLightCorrect() || !chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
                iterator.remove();
                ticketIds.remove(pos);
                world.moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.CHUNK_RELIGHT, pos, StarLightInterface.LIGHT_TICKET_LEVEL, id);
            }
        }
        world.moonrise$getChunkTaskScheduler().radiusAwareScheduler.queueTask(minX, minZ, maxX, maxZ, () -> this.starlight$getLightEngine().relightChunks(chunks, pos -> {
            if (chunkLightCallback != null) {
                chunkLightCallback.accept(pos);
            }
            world.moonrise$getChunkTaskScheduler().scheduleChunkTask(pos.x, pos.z, () -> {
                final NewChunkHolder chunkHolder = world.moonrise$getChunkTaskScheduler().chunkHolderManager.getChunkHolder(pos.x, pos.z);
                if (chunkHolder != null) {
                    final List<ServerPlayer> players = chunkHolder.vanillaChunkHolder.moonrise$getPlayers(false);
                    if (!players.isEmpty()) {
                        final Packet<?> relightPacket = new ClientboundLightUpdatePacket(pos, this, null, null);
                        players.iterator();
                        final Iterator iterator2;
                        while (iterator2.hasNext()) {
                            final ServerPlayer player = iterator2.next();
                            final ServerGamePacketListenerImpl conn = player.connection;
                            if (conn != null) {
                                conn.send(relightPacket);
                            }
                        }
                    }
                }
            });
        }, relight -> {
            if (onComplete != null) {
                onComplete.accept(relight);
            }
            ticketIds.entrySet().iterator();
            final Iterator iterator3;
            while (iterator3.hasNext()) {
                final Map.Entry<ChunkPos, Long> entry = iterator3.next();
                world.moonrise$getChunkTaskScheduler().chunkHolderManager.removeTicketAtLevel(ChunkTaskScheduler.CHUNK_RELIGHT, entry.getKey(), StarLightInterface.LIGHT_TICKET_LEVEL, entry.getValue());
            }
        }));
        return chunks.size();
    }
    
    public ThreadedLevelLightEngine(final LightChunkGetter lightChunkGetter, final ChunkMap chunkMap, final boolean skyLight, final ConsecutiveExecutor consecutiveExecutor, final ChunkTaskDispatcher taskDispatcher) {
        super(lightChunkGetter, true, skyLight);
        this.chunkWorkCounter = new AtomicLong();
        this.chunkMap = chunkMap;
    }
    
    @Override
    public void close() {
    }
    
    @Override
    public int runLightUpdates() {
        throw Util.pauseInIde(new UnsupportedOperationException("Ran automatically on a different thread!"));
    }
    
    @Override
    public void checkBlock(final BlockPos pos) {
        final BlockPos posCopy = pos.immutable();
        this.queueTaskForSection(posCopy.getX() >> 4, posCopy.getY() >> 4, posCopy.getZ() >> 4, () -> this.starlight$getLightEngine().blockChange(posCopy));
    }
    
    protected void updateChunkStatus(final ChunkPos chunkPos) {
    }
    
    @Override
    public void updateSectionStatus(final SectionPos pos, final boolean isEmpty) {
        this.queueTaskForSection(pos.getX(), pos.getY(), pos.getZ(), () -> this.starlight$getLightEngine().sectionChange(pos, isEmpty));
    }
    
    @Override
    public void propagateLightSources(final ChunkPos chunkPos) {
    }
    
    @Override
    public void setLightEnabled(final ChunkPos chunkPos, final boolean lightEnabled) {
    }
    
    @Override
    public void queueSectionData(final LightLayer lightLayer, final SectionPos sectionPos, final DataLayer dataLayer) {
    }
    
    private void addTask(final int chunkX, final int chunkZ, final TaskType type, final Runnable task) {
        throw new UnsupportedOperationException();
    }
    
    private void addTask(final int chunkX, final int chunkZ, final IntSupplier queueLevelSupplier, final TaskType type, final Runnable task) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public void retainData(final ChunkPos pos, final boolean retain) {
    }
    
    public CompletableFuture<ChunkAccess> initializeLight(final ChunkAccess chunk, final boolean lightEnabled) {
        return CompletableFuture.completedFuture(chunk);
    }
    
    public CompletableFuture<ChunkAccess> lightChunk(final ChunkAccess chunk, final boolean isLighted) {
        throw new UnsupportedOperationException();
    }
    
    public void tryScheduleUpdate() {
    }
    
    private void runUpdate() {
        throw new UnsupportedOperationException();
    }
    
    public CompletableFuture<?> waitForPendingTasks(final int x, final int z) {
        throw new UnsupportedOperationException();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    enum TaskType
    {
        PRE_UPDATE, 
        POST_UPDATE;
    }
}

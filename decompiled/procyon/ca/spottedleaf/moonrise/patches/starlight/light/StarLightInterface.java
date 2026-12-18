// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.starlight.light;

import ca.spottedleaf.concurrentutil.executor.PrioritisedExecutor;
import java.util.concurrent.atomic.AtomicBoolean;
import ca.spottedleaf.concurrentutil.function.BiLong1Function;
import ca.spottedleaf.concurrentutil.util.Priority;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.Iterator;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.function.BooleanSupplier;
import java.util.List;
import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;
import ca.spottedleaf.concurrentutil.collection.MultiThreadedQueue;
import it.unimi.dsi.fastutil.shorts.ShortCollection;
import net.minecraft.server.level.ChunkLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.ticket.ChunkSystemTicketType;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
import java.util.Set;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelHeightAccessor;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.lighting.LayerLightEventListener;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.TicketType;

public final class StarLightInterface
{
    public static final TicketType CHUNK_WORK_TICKET;
    public static final int LIGHT_TICKET_LEVEL;
    public final Level world;
    public final LightChunkGetter lightAccess;
    private static final ThreadLocal<SkyStarLightEngine> SKY_PROPAGATOR;
    private static final ThreadLocal<BlockStarLightEngine> BLOCK_PROPAGATOR;
    private final LightQueue lightQueue;
    private final LayerLightEventListener skyReader;
    private final LayerLightEventListener blockReader;
    private final boolean isClientSide;
    public final int minSection;
    public final int maxSection;
    public final int minLightSection;
    public final int maxLightSection;
    public final LevelLightEngine lightEngine;
    private final boolean hasBlockLight;
    private final boolean hasSkyLight;
    
    public StarLightInterface(final LightChunkGetter lightAccess, final boolean hasSkyLight, final boolean hasBlockLight, final LevelLightEngine lightEngine) {
        this.lightAccess = lightAccess;
        this.world = ((lightAccess == null) ? null : ((Level)lightAccess.getLevel()));
        this.isClientSide = !(this.world instanceof ServerLevel);
        if (this.world == null) {
            this.minSection = -4;
            this.maxSection = 19;
            this.minLightSection = -5;
            this.maxLightSection = 20;
        }
        else {
            this.minSection = WorldUtil.getMinSection(this.world);
            this.maxSection = WorldUtil.getMaxSection(this.world);
            this.minLightSection = WorldUtil.getMinLightSection(this.world);
            this.maxLightSection = WorldUtil.getMaxLightSection(this.world);
        }
        if (this.world instanceof ServerLevel) {
            this.lightQueue = new ServerLightQueue(this);
        }
        else {
            this.lightQueue = new ClientLightQueue(this);
        }
        this.lightEngine = lightEngine;
        this.hasBlockLight = hasBlockLight;
        this.skyReader = ((this.hasSkyLight = hasSkyLight) ? new LayerLightEventListener() {
            @Override
            public void checkBlock(final BlockPos blockPos) {
                StarLightInterface.this.lightEngine.checkBlock(blockPos.immutable());
            }
            
            @Override
            public void propagateLightSources(final ChunkPos chunkPos) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public boolean hasLightWork() {
                return StarLightInterface.this.hasUpdates();
            }
            
            @Override
            public int runLightUpdates() {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public void setLightEnabled(final ChunkPos chunkPos, final boolean bl) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public DataLayer getDataLayerData(final SectionPos pos) {
                final ChunkAccess chunk = StarLightInterface.this.getAnyChunkNow(pos.getX(), pos.getZ());
                if (chunk == null || (!StarLightInterface.this.isClientSide && !chunk.isLightCorrect()) || !chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
                    return null;
                }
                final int sectionY = pos.getY();
                if (sectionY > StarLightInterface.this.maxLightSection || sectionY < StarLightInterface.this.minLightSection) {
                    return null;
                }
                if (chunk.starlight$getSkyEmptinessMap() == null) {
                    return null;
                }
                return chunk.starlight$getSkyNibbles()[sectionY - StarLightInterface.this.minLightSection].toVanillaNibble();
            }
            
            @Override
            public int getLightValue(final BlockPos blockPos) {
                return StarLightInterface.this.getSkyLightValue(blockPos, StarLightInterface.this.getAnyChunkNow(blockPos.getX() >> 4, blockPos.getZ() >> 4));
            }
            
            @Override
            public void updateSectionStatus(final SectionPos pos, final boolean notReady) {
                StarLightInterface.this.sectionChange(pos, notReady);
            }
        } : LayerLightEventListener.DummyLightLayerEventListener.INSTANCE);
        this.blockReader = (hasBlockLight ? new LayerLightEventListener() {
            @Override
            public void checkBlock(final BlockPos blockPos) {
                StarLightInterface.this.lightEngine.checkBlock(blockPos.immutable());
            }
            
            @Override
            public void propagateLightSources(final ChunkPos chunkPos) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public boolean hasLightWork() {
                return StarLightInterface.this.hasUpdates();
            }
            
            @Override
            public int runLightUpdates() {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public void setLightEnabled(final ChunkPos chunkPos, final boolean bl) {
                throw new UnsupportedOperationException();
            }
            
            @Override
            public DataLayer getDataLayerData(final SectionPos pos) {
                final ChunkAccess chunk = StarLightInterface.this.getAnyChunkNow(pos.getX(), pos.getZ());
                if (chunk == null || pos.getY() < StarLightInterface.this.minLightSection || pos.getY() > StarLightInterface.this.maxLightSection) {
                    return null;
                }
                return chunk.starlight$getBlockNibbles()[pos.getY() - StarLightInterface.this.minLightSection].toVanillaNibble();
            }
            
            @Override
            public int getLightValue(final BlockPos blockPos) {
                return StarLightInterface.this.getBlockLightValue(blockPos, StarLightInterface.this.getAnyChunkNow(blockPos.getX() >> 4, blockPos.getZ() >> 4));
            }
            
            @Override
            public void updateSectionStatus(final SectionPos pos, final boolean notReady) {
                StarLightInterface.this.sectionChange(pos, notReady);
            }
        } : LayerLightEventListener.DummyLightLayerEventListener.INSTANCE);
    }
    
    public ClientLightQueue getClientLightQueue() {
        final LightQueue lightQueue = this.lightQueue;
        if (lightQueue instanceof final ClientLightQueue clientLightQueue) {
            return clientLightQueue;
        }
        return null;
    }
    
    public ServerLightQueue getServerLightQueue() {
        final LightQueue lightQueue = this.lightQueue;
        if (lightQueue instanceof final ServerLightQueue serverLightQueue) {
            return serverLightQueue;
        }
        return null;
    }
    
    public boolean hasSkyLight() {
        return this.hasSkyLight;
    }
    
    public boolean hasBlockLight() {
        return this.hasBlockLight;
    }
    
    public int getSkyLightValue(final BlockPos blockPos, final ChunkAccess chunk) {
        if (!this.hasSkyLight) {
            return 0;
        }
        final int x = blockPos.getX();
        int y = blockPos.getY();
        final int z = blockPos.getZ();
        final int minSection = this.minSection;
        final int maxSection = this.maxSection;
        final int minLightSection = this.minLightSection;
        final int maxLightSection = this.maxLightSection;
        if (chunk == null || (!this.isClientSide && !chunk.isLightCorrect()) || !chunk.getPersistedStatus().isOrAfter(ChunkStatus.LIGHT)) {
            return 15;
        }
        int sectionY = y >> 4;
        if (sectionY > maxLightSection) {
            return 15;
        }
        if (sectionY < minLightSection) {
            sectionY = minLightSection;
            y = sectionY << 4;
        }
        final SWMRNibbleArray[] nibbles = chunk.starlight$getSkyNibbles();
        final SWMRNibbleArray immediate = nibbles[sectionY - minLightSection];
        if (!immediate.isNullNibbleVisible()) {
            return immediate.getVisible(x, y, z);
        }
        final boolean[] emptinessMap = chunk.starlight$getSkyEmptinessMap();
        if (emptinessMap == null) {
            return 15;
        }
        int lowestY = minLightSection - 1;
        for (int currY = maxSection; currY >= minSection; --currY) {
            if (!emptinessMap[currY - minSection]) {
                lowestY = currY;
                break;
            }
        }
        if (sectionY > lowestY) {
            return 15;
        }
        for (int currY = sectionY + 1; currY <= maxLightSection; ++currY) {
            final SWMRNibbleArray nibble = nibbles[currY - minLightSection];
            if (!nibble.isNullNibbleVisible()) {
                return nibble.getVisible(x, 0, z);
            }
        }
        return 15;
    }
    
    public int getBlockLightValue(final BlockPos blockPos, final ChunkAccess chunk) {
        if (!this.hasBlockLight) {
            return 0;
        }
        final int y = blockPos.getY();
        final int cy = y >> 4;
        final int minLightSection = this.minLightSection;
        final int maxLightSection = this.maxLightSection;
        if (cy < minLightSection || cy > maxLightSection) {
            return 0;
        }
        if (chunk == null) {
            return 0;
        }
        final SWMRNibbleArray nibble = chunk.starlight$getBlockNibbles()[cy - minLightSection];
        return nibble.getVisible(blockPos.getX(), y, blockPos.getZ());
    }
    
    public int getRawBrightness(final BlockPos pos, final int ambientDarkness) {
        final ChunkAccess chunk = this.getAnyChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
        final int sky = this.getSkyLightValue(pos, chunk) - ambientDarkness;
        if (sky == 15) {
            return 15;
        }
        final int block = this.getBlockLightValue(pos, chunk);
        return Math.max(sky, block);
    }
    
    public int getRawBrightness(final BlockPos pos, final ChunkAccess chunk, final int ambientDarkness) {
        final int sky = this.getSkyLightValue(pos, chunk) - ambientDarkness;
        if (sky == 15) {
            return 15;
        }
        final int block = this.getBlockLightValue(pos, chunk);
        return Math.max(sky, block);
    }
    
    public LayerLightEventListener getSkyReader() {
        return this.skyReader;
    }
    
    public LayerLightEventListener getBlockReader() {
        return this.blockReader;
    }
    
    public boolean isClientSide() {
        return this.isClientSide;
    }
    
    public ChunkAccess getAnyChunkNow(final int chunkX, final int chunkZ) {
        if (this.world == null) {
            return null;
        }
        return this.world.moonrise$getAnyChunkIfLoaded(chunkX, chunkZ);
    }
    
    public boolean hasUpdates() {
        return !this.lightQueue.isEmpty();
    }
    
    public Level getWorld() {
        return this.world;
    }
    
    public LightChunkGetter getLightAccess() {
        return this.lightAccess;
    }
    
    public SkyStarLightEngine getSkyLightEngine() {
        if (!this.hasSkyLight || this.world == null) {
            return null;
        }
        SkyStarLightEngine ret = StarLightInterface.SKY_PROPAGATOR.get();
        StarLightInterface.SKY_PROPAGATOR.set(null);
        if (ret == null) {
            ret = new SkyStarLightEngine();
        }
        ret.setWorld(this.world);
        return ret;
    }
    
    public void releaseSkyLightEngine(final SkyStarLightEngine engine) {
        if (engine != null) {
            engine.setWorld(null);
        }
        if (!this.hasSkyLight || this.world == null || StarLightInterface.SKY_PROPAGATOR.get() != null) {
            return;
        }
        StarLightInterface.SKY_PROPAGATOR.set(engine);
    }
    
    public BlockStarLightEngine getBlockLightEngine() {
        if (!this.hasBlockLight || this.world == null) {
            return null;
        }
        BlockStarLightEngine ret = StarLightInterface.BLOCK_PROPAGATOR.get();
        StarLightInterface.BLOCK_PROPAGATOR.set(null);
        if (ret == null) {
            ret = new BlockStarLightEngine();
        }
        ret.setWorld(this.world);
        return ret;
    }
    
    public void releaseBlockLightEngine(final BlockStarLightEngine engine) {
        if (engine != null) {
            engine.setWorld(null);
        }
        if (!this.hasBlockLight || this.world == null || StarLightInterface.BLOCK_PROPAGATOR.get() != null) {
            return;
        }
        StarLightInterface.BLOCK_PROPAGATOR.set(engine);
    }
    
    public LightQueue.ChunkTasks blockChange(final BlockPos pos) {
        if (this.world == null || pos.getY() < WorldUtil.getMinBlockY(this.world) || pos.getY() > WorldUtil.getMaxBlockY(this.world)) {
            return null;
        }
        return this.lightQueue.queueBlockChange(pos);
    }
    
    public LightQueue.ChunkTasks sectionChange(final SectionPos pos, final boolean newEmptyValue) {
        if (this.world == null) {
            return null;
        }
        return this.lightQueue.queueSectionChange(pos, newEmptyValue);
    }
    
    public void forceLoadInChunk(final ChunkAccess chunk, final Boolean[] emptySections) {
        final SkyStarLightEngine skyEngine = this.getSkyLightEngine();
        final BlockStarLightEngine blockEngine = this.getBlockLightEngine();
        try {
            if (skyEngine != null) {
                skyEngine.forceHandleEmptySectionChanges(this.lightAccess, chunk, emptySections);
            }
            if (blockEngine != null) {
                blockEngine.forceHandleEmptySectionChanges(this.lightAccess, chunk, emptySections);
            }
        }
        finally {
            this.releaseSkyLightEngine(skyEngine);
            this.releaseBlockLightEngine(blockEngine);
        }
    }
    
    public void loadInChunk(final int chunkX, final int chunkZ, final Boolean[] emptySections) {
        final SkyStarLightEngine skyEngine = this.getSkyLightEngine();
        final BlockStarLightEngine blockEngine = this.getBlockLightEngine();
        try {
            if (skyEngine != null) {
                skyEngine.handleEmptySectionChanges(this.lightAccess, chunkX, chunkZ, emptySections);
            }
            if (blockEngine != null) {
                blockEngine.handleEmptySectionChanges(this.lightAccess, chunkX, chunkZ, emptySections);
            }
        }
        finally {
            this.releaseSkyLightEngine(skyEngine);
            this.releaseBlockLightEngine(blockEngine);
        }
    }
    
    public void lightChunk(final ChunkAccess chunk, final Boolean[] emptySections) {
        final SkyStarLightEngine skyEngine = this.getSkyLightEngine();
        final BlockStarLightEngine blockEngine = this.getBlockLightEngine();
        try {
            if (skyEngine != null) {
                skyEngine.light(this.lightAccess, chunk, emptySections);
            }
            if (blockEngine != null) {
                blockEngine.light(this.lightAccess, chunk, emptySections);
            }
        }
        finally {
            this.releaseSkyLightEngine(skyEngine);
            this.releaseBlockLightEngine(blockEngine);
        }
    }
    
    public void relightChunks(final Set<ChunkPos> chunks, final Consumer<ChunkPos> chunkLightCallback, final IntConsumer onComplete) {
        final SkyStarLightEngine skyEngine = this.getSkyLightEngine();
        final BlockStarLightEngine blockEngine = this.getBlockLightEngine();
        try {
            if (skyEngine != null) {
                skyEngine.relightChunks(this.lightAccess, chunks, (blockEngine == null) ? chunkLightCallback : null, (blockEngine == null) ? onComplete : null);
            }
            if (blockEngine != null) {
                blockEngine.relightChunks(this.lightAccess, chunks, chunkLightCallback, onComplete);
            }
        }
        finally {
            this.releaseSkyLightEngine(skyEngine);
            this.releaseBlockLightEngine(blockEngine);
        }
    }
    
    public void checkChunkEdges(final int chunkX, final int chunkZ) {
        this.checkSkyEdges(chunkX, chunkZ);
        this.checkBlockEdges(chunkX, chunkZ);
    }
    
    public void checkSkyEdges(final int chunkX, final int chunkZ) {
        final SkyStarLightEngine skyEngine = this.getSkyLightEngine();
        try {
            if (skyEngine != null) {
                skyEngine.checkChunkEdges(this.lightAccess, chunkX, chunkZ);
            }
        }
        finally {
            this.releaseSkyLightEngine(skyEngine);
        }
    }
    
    public void checkBlockEdges(final int chunkX, final int chunkZ) {
        final BlockStarLightEngine blockEngine = this.getBlockLightEngine();
        try {
            if (blockEngine != null) {
                blockEngine.checkChunkEdges(this.lightAccess, chunkX, chunkZ);
            }
        }
        finally {
            this.releaseBlockLightEngine(blockEngine);
        }
    }
    
    public void propagateChanges() {
        final LightQueue lightQueue = this.lightQueue;
        if (lightQueue instanceof final ClientLightQueue clientLightQueue) {
            clientLightQueue.drainTasks();
        }
    }
    
    static {
        CHUNK_WORK_TICKET = ChunkSystemTicketType.create("starlight:chunk_work_ticket", Long::compareTo);
        LIGHT_TICKET_LEVEL = ChunkLevel.byStatus(ChunkStatus.LIGHT);
        SKY_PROPAGATOR = new ThreadLocal<SkyStarLightEngine>();
        BLOCK_PROPAGATOR = new ThreadLocal<BlockStarLightEngine>();
    }
    
    public abstract static class LightQueue
    {
        protected final StarLightInterface lightInterface;
        
        public LightQueue(final StarLightInterface lightInterface) {
            this.lightInterface = lightInterface;
        }
        
        public abstract boolean isEmpty();
        
        public abstract ChunkTasks queueBlockChange(final BlockPos p0);
        
        public abstract ChunkTasks queueSectionChange(final SectionPos p0, final boolean p1);
        
        public abstract ChunkTasks queueChunkSkylightEdgeCheck(final SectionPos p0, final ShortCollection p1);
        
        public abstract ChunkTasks queueChunkBlocklightEdgeCheck(final SectionPos p0, final ShortCollection p1);
        
        public abstract static class ChunkTasks implements Runnable
        {
            public final long chunkCoordinate;
            protected final StarLightInterface lightEngine;
            protected final LightQueue queue;
            protected final MultiThreadedQueue<Runnable> onComplete;
            protected final Set<BlockPos> changedPositions;
            protected Boolean[] changedSectionSet;
            protected ShortOpenHashSet queuedEdgeChecksSky;
            protected ShortOpenHashSet queuedEdgeChecksBlock;
            protected List<BooleanSupplier> lightTasks;
            
            public ChunkTasks(final long chunkCoordinate, final StarLightInterface lightEngine, final LightQueue queue) {
                this.onComplete = new MultiThreadedQueue<Runnable>();
                this.changedPositions = new HashSet<BlockPos>();
                this.chunkCoordinate = chunkCoordinate;
                this.lightEngine = lightEngine;
                this.queue = queue;
            }
            
            @Override
            public abstract void run();
            
            public void queueOrRunTask(final Runnable run) {
                if (!this.onComplete.add(run)) {
                    run.run();
                }
            }
            
            protected void addChangedPosition(final BlockPos pos) {
                this.changedPositions.add(pos.immutable());
            }
            
            protected void setChangedSection(final int y, final Boolean newEmptyValue) {
                if (this.changedSectionSet == null) {
                    this.changedSectionSet = new Boolean[this.lightEngine.maxSection - this.lightEngine.minSection + 1];
                }
                this.changedSectionSet[y - this.lightEngine.minSection] = newEmptyValue;
            }
            
            protected void addLightTask(final BooleanSupplier lightTask) {
                if (this.lightTasks == null) {
                    this.lightTasks = new ArrayList<BooleanSupplier>();
                }
                this.lightTasks.add(lightTask);
            }
            
            protected void addEdgeChecksSky(final ShortCollection values) {
                if (this.queuedEdgeChecksSky == null) {
                    this.queuedEdgeChecksSky = new ShortOpenHashSet(Math.max(8, values.size()));
                }
                this.queuedEdgeChecksSky.addAll(values);
            }
            
            protected void addEdgeChecksBlock(final ShortCollection values) {
                if (this.queuedEdgeChecksBlock == null) {
                    this.queuedEdgeChecksBlock = new ShortOpenHashSet(Math.max(8, values.size()));
                }
                this.queuedEdgeChecksBlock.addAll(values);
            }
            
            protected final void runTasks() {
                boolean litChunk = false;
                if (this.lightTasks != null) {
                    for (final BooleanSupplier run : this.lightTasks) {
                        if (run.getAsBoolean()) {
                            litChunk = true;
                            break;
                        }
                    }
                }
                if (!litChunk) {
                    final SkyStarLightEngine skyEngine = this.lightEngine.getSkyLightEngine();
                    final BlockStarLightEngine blockEngine = this.lightEngine.getBlockLightEngine();
                    try {
                        final long coordinate = this.chunkCoordinate;
                        final int chunkX = CoordinateUtils.getChunkX(coordinate);
                        final int chunkZ = CoordinateUtils.getChunkZ(coordinate);
                        final Set<BlockPos> positions = this.changedPositions;
                        final Boolean[] sectionChanges = this.changedSectionSet;
                        if (skyEngine != null && (!positions.isEmpty() || sectionChanges != null)) {
                            skyEngine.blocksChangedInChunk(this.lightEngine.getLightAccess(), chunkX, chunkZ, positions, sectionChanges);
                        }
                        if (blockEngine != null && (!positions.isEmpty() || sectionChanges != null)) {
                            blockEngine.blocksChangedInChunk(this.lightEngine.getLightAccess(), chunkX, chunkZ, positions, sectionChanges);
                        }
                        if (skyEngine != null && this.queuedEdgeChecksSky != null) {
                            skyEngine.checkChunkEdges(this.lightEngine.getLightAccess(), chunkX, chunkZ, (ShortCollection)this.queuedEdgeChecksSky);
                        }
                        if (blockEngine != null && this.queuedEdgeChecksBlock != null) {
                            blockEngine.checkChunkEdges(this.lightEngine.getLightAccess(), chunkX, chunkZ, (ShortCollection)this.queuedEdgeChecksBlock);
                        }
                    }
                    finally {
                        this.lightEngine.releaseSkyLightEngine(skyEngine);
                        this.lightEngine.releaseBlockLightEngine(blockEngine);
                    }
                }
                Runnable run2;
                while ((run2 = this.onComplete.pollOrBlockAdds()) != null) {
                    run2.run();
                }
            }
        }
    }
    
    public static final class ClientLightQueue extends LightQueue
    {
        private final Long2ObjectLinkedOpenHashMap<ClientChunkTasks> chunkTasks;
        
        public ClientLightQueue(final StarLightInterface lightInterface) {
            super(lightInterface);
            this.chunkTasks = new Long2ObjectLinkedOpenHashMap<ClientChunkTasks>();
        }
        
        @Override
        public synchronized boolean isEmpty() {
            return this.chunkTasks.isEmpty();
        }
        
        private ClientChunkTasks getOrCreate(final long key) {
            return this.chunkTasks.computeIfAbsent(key, keyInMap -> new ClientChunkTasks(keyInMap, super.lightInterface, this));
        }
        
        @Override
        public synchronized ClientChunkTasks queueBlockChange(final BlockPos pos) {
            final ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
            tasks.addChangedPosition(pos);
            return tasks;
        }
        
        @Override
        public synchronized ClientChunkTasks queueSectionChange(final SectionPos pos, final boolean newEmptyValue) {
            final ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
            tasks.setChangedSection(pos.getY(), newEmptyValue);
            return tasks;
        }
        
        @Override
        public synchronized ClientChunkTasks queueChunkSkylightEdgeCheck(final SectionPos pos, final ShortCollection sections) {
            final ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
            tasks.addEdgeChecksSky(sections);
            return tasks;
        }
        
        @Override
        public synchronized ClientChunkTasks queueChunkBlocklightEdgeCheck(final SectionPos pos, final ShortCollection sections) {
            final ClientChunkTasks tasks = this.getOrCreate(CoordinateUtils.getChunkKey(pos));
            tasks.addEdgeChecksBlock(sections);
            return tasks;
        }
        
        public synchronized ClientChunkTasks removeFirstTask() {
            if (this.chunkTasks.isEmpty()) {
                return null;
            }
            return this.chunkTasks.removeFirst();
        }
        
        public void drainTasks() {
            ClientChunkTasks task;
            while ((task = this.removeFirstTask()) != null) {
                task.runTasks();
            }
        }
        
        public static final class ClientChunkTasks extends ChunkTasks
        {
            public ClientChunkTasks(final long chunkCoordinate, final StarLightInterface lightEngine, final ClientLightQueue queue) {
                super(chunkCoordinate, lightEngine, queue);
            }
            
            @Override
            public void run() {
                this.runTasks();
            }
        }
    }
    
    public static final class ServerLightQueue extends LightQueue
    {
        private final ConcurrentLong2ReferenceChainedHashTable<ServerChunkTasks> chunkTasks;
        
        public ServerLightQueue(final StarLightInterface lightInterface) {
            super(lightInterface);
            this.chunkTasks = new ConcurrentLong2ReferenceChainedHashTable<ServerChunkTasks>();
        }
        
        public void lowerPriority(final int chunkX, final int chunkZ, final Priority priority) {
            final ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
            if (task != null) {
                task.lowerPriority(priority);
            }
        }
        
        public void setPriority(final int chunkX, final int chunkZ, final Priority priority) {
            final ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
            if (task != null) {
                task.setPriority(priority);
            }
        }
        
        public void raisePriority(final int chunkX, final int chunkZ, final Priority priority) {
            final ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
            if (task != null) {
                task.raisePriority(priority);
            }
        }
        
        public Priority getPriority(final int chunkX, final int chunkZ) {
            final ServerChunkTasks task = this.chunkTasks.get(CoordinateUtils.getChunkKey(chunkX, chunkZ));
            if (task != null) {
                return task.getPriority();
            }
            return Priority.COMPLETING;
        }
        
        @Override
        public boolean isEmpty() {
            return this.chunkTasks.isEmpty();
        }
        
        @Override
        public ServerChunkTasks queueBlockChange(final BlockPos pos) {
            final ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ServerChunkTasks, ? extends ServerChunkTasks>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new ServerChunkTasks(keyInMap, super.lightInterface, this);
                }
                valueInMap.addChangedPosition(pos);
                return valueInMap;
            }));
            ret.schedule();
            return ret;
        }
        
        @Override
        public ServerChunkTasks queueSectionChange(final SectionPos pos, final boolean newEmptyValue) {
            final ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ServerChunkTasks, ? extends ServerChunkTasks>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new ServerChunkTasks(keyInMap, super.lightInterface, this);
                }
                valueInMap.setChangedSection(pos.getY(), newEmptyValue);
                return valueInMap;
            }));
            ret.schedule();
            return ret;
        }
        
        public ServerChunkTasks queueChunkLightTask(final ChunkPos pos, final BooleanSupplier lightTask, final Priority priority) {
            final ServerChunkTasks ret = this.chunkTasks.compute(pos.longKey, (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ServerChunkTasks, ? extends ServerChunkTasks>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new ServerChunkTasks(keyInMap, super.lightInterface, this, priority);
                }
                valueInMap.addLightTask(lightTask);
                return valueInMap;
            }));
            ret.schedule();
            return ret;
        }
        
        @Override
        public ServerChunkTasks queueChunkSkylightEdgeCheck(final SectionPos pos, final ShortCollection sections) {
            final ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ServerChunkTasks, ? extends ServerChunkTasks>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new ServerChunkTasks(keyInMap, super.lightInterface, this);
                }
                valueInMap.addEdgeChecksSky(sections);
                return valueInMap;
            }));
            ret.schedule();
            return ret;
        }
        
        @Override
        public ServerChunkTasks queueChunkBlocklightEdgeCheck(final SectionPos pos, final ShortCollection sections) {
            final ServerChunkTasks ret = this.chunkTasks.compute(CoordinateUtils.getChunkKey(pos), (ca.spottedleaf.concurrentutil.function.BiLong1Function<? super ServerChunkTasks, ? extends ServerChunkTasks>)((keyInMap, valueInMap) -> {
                if (valueInMap == null) {
                    valueInMap = new ServerChunkTasks(keyInMap, super.lightInterface, this);
                }
                valueInMap.addEdgeChecksBlock(sections);
                return valueInMap;
            }));
            ret.schedule();
            return ret;
        }
        
        public static final class ServerChunkTasks extends ChunkTasks
        {
            private final AtomicBoolean ticketAdded;
            private final PrioritisedExecutor.PrioritisedTask task;
            
            public ServerChunkTasks(final long chunkCoordinate, final StarLightInterface lightEngine, final ServerLightQueue queue) {
                this(chunkCoordinate, lightEngine, queue, Priority.NORMAL);
            }
            
            public ServerChunkTasks(final long chunkCoordinate, final StarLightInterface lightEngine, final ServerLightQueue queue, final Priority priority) {
                super(chunkCoordinate, lightEngine, queue);
                this.ticketAdded = new AtomicBoolean();
                this.task = ((ServerLevel)lightEngine.getWorld()).moonrise$getChunkTaskScheduler().radiusAwareScheduler.createTask(CoordinateUtils.getChunkX(chunkCoordinate), CoordinateUtils.getChunkZ(chunkCoordinate), ChunkStatus.LIGHT.moonrise$getWriteRadius(), this, priority);
            }
            
            public boolean markTicketAdded() {
                return !this.ticketAdded.get() && !this.ticketAdded.compareAndExchange(false, true);
            }
            
            public void schedule() {
                this.task.queue();
            }
            
            public boolean cancel() {
                return this.task.cancel();
            }
            
            public Priority getPriority() {
                return this.task.getPriority();
            }
            
            public void lowerPriority(final Priority priority) {
                this.task.lowerPriority(priority);
            }
            
            public void setPriority(final Priority priority) {
                this.task.setPriority(priority);
            }
            
            public void raisePriority(final Priority priority) {
                this.task.raisePriority(priority);
            }
            
            @Override
            public void run() {
                ((ServerLightQueue)super.queue).chunkTasks.remove(super.chunkCoordinate, this);
                this.runTasks();
            }
        }
    }
}

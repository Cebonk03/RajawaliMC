// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity.ai.village.poi;

import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import net.minecraft.server.level.SectionTracker;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.util.debug.DebugPoiInfo;
import net.minecraft.util.Util;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.util.RandomSource;
import java.util.function.BiPredicate;
import io.papermc.paper.util.PoiAccess;
import java.util.Comparator;
import com.mojang.datafixers.util.Pair;
import net.minecraft.util.VisibleForDebug;
import java.util.stream.IntStream;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.ChunkPos;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceKey;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.function.BiFunction;
import java.util.function.Function;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.chunk.storage.SimpleRegionStorage;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.chunk.storage.ChunkIOErrorReporter;
import net.minecraft.core.RegistryAccess;
import com.mojang.datafixers.DataFixer;
import java.nio.file.Path;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.core.SectionPos;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.PoiChunk;
import net.minecraft.world.level.Level;
import ca.spottedleaf.moonrise.common.util.TickThread;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import java.util.Optional;
import ca.spottedleaf.moonrise.common.misc.Delayed26WayDistancePropagator3D;
import net.minecraft.server.level.ServerLevel;
import it.unimi.dsi.fastutil.longs.LongSet;
import ca.spottedleaf.moonrise.patches.chunk_system.level.poi.ChunkSystemPoiManager;
import net.minecraft.world.level.chunk.storage.SectionStorage;

public class PoiManager extends SectionStorage<PoiSection, PoiSection.Packed> implements ChunkSystemPoiManager
{
    public static final int MAX_VILLAGE_DISTANCE = 6;
    public static final int VILLAGE_SECTION_SIZE = 1;
    private final DistanceTracker distanceTracker;
    private final LongSet loadedChunks;
    private final ServerLevel world;
    private final Delayed26WayDistancePropagator3D villageDistanceTracker;
    private static final int POI_DATA_SOURCE = 7;
    
    private static int convertBetweenLevels(final int level) {
        return 7 - level;
    }
    
    private void updateDistanceTracking(final long section) {
        if (this.isVillageCenter(section)) {
            this.villageDistanceTracker.setSource(section, 7);
        }
        else {
            this.villageDistanceTracker.removeSource(section);
        }
    }
    
    @Override
    public Optional<PoiSection> get(final long pos) {
        final int chunkX = CoordinateUtils.getChunkSectionX(pos);
        final int chunkY = CoordinateUtils.getChunkSectionY(pos);
        final int chunkZ = CoordinateUtils.getChunkSectionZ(pos);
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");
        final PoiChunk ret = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
        return (ret == null) ? Optional.empty() : ret.getSectionForVanilla(chunkY);
    }
    
    @Override
    public Optional<PoiSection> getOrLoad(final long pos) {
        final int chunkX = CoordinateUtils.getChunkSectionX(pos);
        final int chunkY = CoordinateUtils.getChunkSectionY(pos);
        final int chunkZ = CoordinateUtils.getChunkSectionZ(pos);
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");
        final ChunkHolderManager manager = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager;
        if (chunkY < WorldUtil.getMinSection(this.world) || chunkY > WorldUtil.getMaxSection(this.world)) {
            return Optional.empty();
        }
        final PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
        if (ret != null) {
            return ret.getSectionForVanilla(chunkY);
        }
        return manager.loadPoiChunk(chunkX, chunkZ).getSectionForVanilla(chunkY);
    }
    
    @Override
    protected PoiSection getOrCreate(final long pos) {
        final int chunkX = CoordinateUtils.getChunkSectionX(pos);
        final int chunkY = CoordinateUtils.getChunkSectionY(pos);
        final int chunkZ = CoordinateUtils.getChunkSectionZ(pos);
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Accessing poi chunk off-main");
        final ChunkHolderManager manager = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager;
        final PoiChunk ret = manager.getPoiChunkIfLoaded(chunkX, chunkZ, true);
        if (ret != null) {
            return ret.getOrCreateSection(chunkY);
        }
        return manager.loadPoiChunk(chunkX, chunkZ).getOrCreateSection(chunkY);
    }
    
    @Override
    public final ServerLevel moonrise$getWorld() {
        return this.world;
    }
    
    @Override
    public final void moonrise$onUnload(final long coordinate) {
        final int chunkX = CoordinateUtils.getChunkX(coordinate);
        final int chunkZ = CoordinateUtils.getChunkZ(coordinate);
        final int minY = WorldUtil.getMinSection(this.world);
        final int maxY = WorldUtil.getMaxSection(this.world);
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Unloading poi chunk off-main");
        for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
            final long sectionPos = SectionPos.asLong(chunkX, sectionY, chunkZ);
            this.updateDistanceTracking(sectionPos);
        }
    }
    
    @Override
    public final void moonrise$loadInPoiChunk(final PoiChunk poiChunk) {
        final int chunkX = poiChunk.chunkX;
        final int chunkZ = poiChunk.chunkZ;
        final int minY = WorldUtil.getMinSection(this.world);
        final int maxY = WorldUtil.getMaxSection(this.world);
        TickThread.ensureTickThread(this.world, chunkX, chunkZ, "Loading poi chunk off-main");
        for (int sectionY = minY; sectionY <= maxY; ++sectionY) {
            final PoiSection section = poiChunk.getSection(sectionY);
            if (section != null && !section.moonrise$isEmpty()) {
                this.onSectionLoad(SectionPos.asLong(chunkX, sectionY, chunkZ));
            }
        }
    }
    
    @Override
    public final void moonrise$checkConsistency(final ChunkAccess chunk) {
        final int chunkX = chunk.getPos().x;
        final int chunkZ = chunk.getPos().z;
        final int minY = WorldUtil.getMinSection(chunk);
        final int maxY = WorldUtil.getMaxSection(chunk);
        final LevelChunkSection[] sections = chunk.getSections();
        for (int section = minY; section <= maxY; ++section) {
            this.checkConsistencyWithBlocks(SectionPos.of(chunkX, section, chunkZ), sections[section - minY]);
        }
    }
    
    public PoiManager(final RegionStorageInfo info, final Path folder, final DataFixer fixerUpper, final boolean sync, final RegistryAccess registryAccess, final ChunkIOErrorReporter errorReporter, final LevelHeightAccessor levelHeightAccessor) {
        super(new SimpleRegionStorage(info, folder, fixerUpper, sync, DataFixTypes.POI_CHUNK), (Codec<Object>)PoiSection.Packed.CODEC, (Function<Object, Object>)PoiSection::pack, (BiFunction<Object, Runnable, Object>)PoiSection.Packed::unpack, (Function<Runnable, Object>)PoiSection::new, registryAccess, errorReporter, levelHeightAccessor);
        this.loadedChunks = new LongOpenHashSet();
        this.villageDistanceTracker = new Delayed26WayDistancePropagator3D();
        this.distanceTracker = new DistanceTracker();
        this.world = (ServerLevel)levelHeightAccessor;
    }
    
    public PoiRecord add(final BlockPos pos, final Holder<PoiType> type) {
        return this.getOrCreate(SectionPos.asLong(pos)).add(pos, type);
    }
    
    public void remove(final BlockPos pos) {
        this.getOrLoad(SectionPos.asLong(pos)).ifPresent(section -> section.remove(pos));
    }
    
    public long getCountInRange(final Predicate<Holder<PoiType>> typePredicate, final BlockPos pos, final int distance, final Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).count();
    }
    
    public boolean existsAtPosition(final ResourceKey<PoiType> poiType, final BlockPos pos) {
        return this.exists(pos, holder -> holder.is(poiType));
    }
    
    public Stream<PoiRecord> getInSquare(final Predicate<Holder<PoiType>> typePredicate, final BlockPos pos, final int distance, final Occupancy status) {
        final int i = Math.floorDiv(distance, 16) + 1;
        return ChunkPos.rangeClosed(new ChunkPos(pos), i).flatMap(chunkPos -> this.getInChunk(typePredicate, chunkPos, status)).filter(poiRecord -> {
            final BlockPos pos2 = poiRecord.getPos();
            return Math.abs(pos2.getX() - pos.getX()) <= distance && Math.abs(pos2.getZ() - pos.getZ()) <= distance;
        });
    }
    
    public Stream<PoiRecord> getInRange(final Predicate<Holder<PoiType>> typePredicate, final BlockPos pos, final int distance, final Occupancy status) {
        final int i = distance * distance;
        return this.getInSquare(typePredicate, pos, distance, status).filter(poiRecord -> poiRecord.getPos().distSqr(pos) <= i);
    }
    
    @VisibleForDebug
    public Stream<PoiRecord> getInChunk(final Predicate<Holder<PoiType>> typePredicate, final ChunkPos posChunk, final Occupancy status) {
        return IntStream.rangeClosed(super.levelHeightAccessor.getMinSectionY(), super.levelHeightAccessor.getMaxSectionY()).boxed().map(integer -> this.getOrLoad(SectionPos.of(posChunk, integer).asLong())).filter(Optional::isPresent).flatMap(optional -> optional.get().getRecords(typePredicate, status));
    }
    
    public Stream<BlockPos> findAll(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final BlockPos pos, final int distance, final Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).map((Function<? super PoiRecord, ? extends BlockPos>)PoiRecord::getPos).filter(posPredicate);
    }
    
    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllWithType(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final BlockPos pos, final int distance, final Occupancy status) {
        return this.getInRange(typePredicate, pos, distance, status).filter(poiRecord -> posPredicate.test(poiRecord.getPos())).map(poiRecord -> Pair.of(poiRecord.getPoiType(), poiRecord.getPos()));
    }
    
    public Stream<Pair<Holder<PoiType>, BlockPos>> findAllClosestFirstWithType(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final BlockPos pos, final int distance, final Occupancy status) {
        return this.findAllWithType(typePredicate, posPredicate, pos, distance, status).sorted(Comparator.comparingDouble(pair -> pair.getSecond().distSqr(pos)));
    }
    
    public Optional<BlockPos> find(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final BlockPos pos, final int distance, final Occupancy status) {
        final BlockPos ret = PoiAccess.findAnyPoiPosition(this, typePredicate, posPredicate, pos, distance, status, false);
        return Optional.ofNullable(ret);
    }
    
    public Optional<BlockPos> findClosest(final Predicate<Holder<PoiType>> typePredicate, final BlockPos pos, final int distance, final Occupancy status) {
        final BlockPos closestPos = PoiAccess.findClosestPoiDataPosition(this, typePredicate, null, pos, distance, distance * distance, status, false);
        return Optional.ofNullable(closestPos);
    }
    
    public Optional<Pair<Holder<PoiType>, BlockPos>> findClosestWithType(final Predicate<Holder<PoiType>> typePredicate, final BlockPos pos, final int distance, final Occupancy status) {
        return Optional.ofNullable(PoiAccess.findClosestPoiDataTypeAndPosition(this, typePredicate, null, pos, distance, distance * distance, status, false));
    }
    
    public Optional<BlockPos> findClosest(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final BlockPos pos, final int distance, final Occupancy status) {
        final BlockPos closestPos = PoiAccess.findClosestPoiDataPosition(this, typePredicate, posPredicate, pos, distance, distance * distance, status, false);
        return Optional.ofNullable(closestPos);
    }
    
    public Optional<BlockPos> take(final Predicate<Holder<PoiType>> typePredicate, final BiPredicate<Holder<PoiType>, BlockPos> combinedTypePosPredicate, final BlockPos pos, final int distance) {
        final PoiRecord closest = PoiAccess.findClosestPoiDataRecord(this, typePredicate, combinedTypePosPredicate, pos, distance, distance * distance, Occupancy.HAS_SPACE, false);
        return Optional.ofNullable(closest).map(poiRecord -> {
            poiRecord.acquireTicket();
            return poiRecord.getPos();
        });
    }
    
    public Optional<BlockPos> getRandom(final Predicate<Holder<PoiType>> typePredicate, final Predicate<BlockPos> posPredicate, final Occupancy status, final BlockPos pos, final int distance, final RandomSource random) {
        final List<PoiRecord> list = new ArrayList<PoiRecord>();
        PoiAccess.findAnyPoiRecords(this, typePredicate, posPredicate, pos, distance, status, false, Integer.MAX_VALUE, list);
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(list.get(random.nextInt(list.size())).getPos());
    }
    
    public boolean release(final BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).map(poiSection -> poiSection.release(pos)).orElseThrow(() -> Util.pauseInIde(new IllegalStateException("POI never registered at " + String.valueOf(pos))));
    }
    
    public boolean exists(final BlockPos pos, final Predicate<Holder<PoiType>> typePredicate) {
        return this.getOrLoad(SectionPos.asLong(pos)).map(poiSection -> poiSection.exists(pos, typePredicate)).orElse(false);
    }
    
    public Optional<Holder<PoiType>> getType(final BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).flatMap(poiSection -> poiSection.getType(pos));
    }
    
    @VisibleForDebug
    public DebugPoiInfo getDebugPoiInfo(final BlockPos pos) {
        return this.getOrLoad(SectionPos.asLong(pos)).flatMap(poiSection -> poiSection.getDebugPoiInfo(pos)).orElse(null);
    }
    
    public int sectionsToVillage(final SectionPos sectionPos) {
        this.villageDistanceTracker.propagateUpdates();
        return convertBetweenLevels(this.villageDistanceTracker.getLevel(CoordinateUtils.getChunkSectionKey(sectionPos)));
    }
    
    boolean isVillageCenter(final long chunkPos) {
        final Optional<PoiSection> optional = this.get(chunkPos);
        return optional != null && optional.map(poiSection -> poiSection.getRecords(holder -> holder.is(PoiTypeTags.VILLAGE), Occupancy.IS_OCCUPIED).findAny().isPresent()).orElse(false);
    }
    
    public void tick(final BooleanSupplier aheadOfTime) {
        this.villageDistanceTracker.propagateUpdates();
    }
    
    @Override
    public void setDirty(final long sectionPos) {
        final int chunkX = CoordinateUtils.getChunkSectionX(sectionPos);
        final int chunkZ = CoordinateUtils.getChunkSectionZ(sectionPos);
        final ChunkHolderManager manager = this.world.moonrise$getChunkTaskScheduler().chunkHolderManager;
        final PoiChunk chunk = manager.getPoiChunkIfLoaded(chunkX, chunkZ, false);
        if (chunk != null) {
            chunk.setDirty(true);
        }
        this.updateDistanceTracking(sectionPos);
    }
    
    @Override
    protected void onSectionLoad(final long sectionKey) {
        this.updateDistanceTracking(sectionKey);
    }
    
    public void checkConsistencyWithBlocks(final SectionPos sectionPos, final LevelChunkSection levelChunkSection) {
        Util.ifElse(this.getOrLoad(sectionPos.asLong()), poiSection -> poiSection.refresh(biConsumer -> {
            if (mayHavePoi(levelChunkSection)) {
                this.updateFromSection(levelChunkSection, sectionPos, biConsumer);
            }
        }), () -> {
            if (mayHavePoi(levelChunkSection)) {
                final PoiSection orCreate;
                final PoiSection poiSection2 = orCreate = this.getOrCreate(sectionPos.asLong());
                Objects.requireNonNull(orCreate);
                this.updateFromSection(levelChunkSection, sectionPos, (BiConsumer<BlockPos, Holder<PoiType>>)orCreate::add);
            }
        });
    }
    
    private static boolean mayHavePoi(final LevelChunkSection section) {
        return section.maybeHas(PoiTypes::hasPoi);
    }
    
    private void updateFromSection(final LevelChunkSection section, final SectionPos sectionPos, final BiConsumer<BlockPos, Holder<PoiType>> posToTypeConsumer) {
        sectionPos.blocksInside().forEach(blockPos -> {
            final BlockState blockState = section.getBlockState(SectionPos.sectionRelative(blockPos.getX()), SectionPos.sectionRelative(blockPos.getY()), SectionPos.sectionRelative(blockPos.getZ()));
            PoiTypes.forState(blockState).ifPresent(holder -> posToTypeConsumer.accept(blockPos, holder));
        });
    }
    
    public void ensureLoadedAndValid(final LevelReader level, final BlockPos pos, final int radius) {
        SectionPos.aroundChunk(new ChunkPos(pos), Math.floorDiv(radius, 16), super.levelHeightAccessor.getMinSectionY(), super.levelHeightAccessor.getMaxSectionY()).map(sectionPos -> Pair.of(sectionPos, this.getOrLoad(sectionPos.asLong()))).filter(pair -> !pair.getSecond().map((Function<? super Object, ? extends Boolean>)PoiSection::isValid).orElse(false)).map(pair -> pair.getFirst().chunk()).forEach(chunkPos -> level.getChunk(chunkPos.x, chunkPos.z, ChunkStatus.EMPTY));
    }
    
    final class DistanceTracker extends SectionTracker
    {
        private final Long2ByteMap levels;
        
        protected DistanceTracker() {
            super(7, 16, 256);
            (this.levels = new Long2ByteOpenHashMap()).defaultReturnValue((byte)7);
        }
        
        @Override
        protected int getLevelFromSource(final long pos) {
            return PoiManager.this.isVillageCenter(pos) ? 0 : 7;
        }
        
        @Override
        protected int getLevel(final long sectionPos) {
            return this.levels.get(sectionPos);
        }
        
        @Override
        protected void setLevel(final long sectionPos, final int level) {
            if (level > 6) {
                this.levels.remove(sectionPos);
            }
            else {
                this.levels.put(sectionPos, (byte)level);
            }
        }
        
        public void runAllUpdates() {
            super.runUpdates(Integer.MAX_VALUE);
        }
    }
    
    public enum Occupancy
    {
        HAS_SPACE(PoiRecord::hasSpace), 
        IS_OCCUPIED(PoiRecord::isOccupied), 
        ANY(test -> true);
        
        private final Predicate<? super PoiRecord> test;
        
        private Occupancy(final Predicate<? super PoiRecord> test) {
            this.test = test;
        }
        
        public Predicate<? super PoiRecord> getTest() {
            return this.test;
        }
    }
}

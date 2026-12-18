// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.entity;

import com.mojang.logging.LogUtils;
import java.io.UncheckedIOException;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.util.CsvOutput;
import java.io.Writer;
import net.minecraft.core.BlockPos;
import java.io.IOException;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import org.bukkit.event.entity.EntityRemoveEvent;
import java.util.concurrent.CompletableFuture;
import java.util.Objects;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.level.chunk.storage.EntityStorage;
import java.util.function.Predicate;
import java.util.function.Consumer;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import org.spigotmc.AsyncCatcher;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import java.util.List;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.longs.Long2ObjectFunction;
import com.google.common.collect.Queues;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import com.google.common.collect.Sets;
import java.util.Queue;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.UUID;
import java.util.Set;
import org.slf4j.Logger;

public class PersistentEntitySectionManager<T extends EntityAccess> implements AutoCloseable
{
    static final Logger LOGGER;
    final Set<UUID> knownUuids;
    final LevelCallback<T> callbacks;
    public final EntityPersistentStorage<T> permanentStorage;
    private final EntityLookup<T> visibleEntityStorage;
    final EntitySectionStorage<T> sectionStorage;
    private final LevelEntityGetter<T> entityGetter;
    private final Long2ObjectMap<Visibility> chunkVisibility;
    private final Long2ObjectMap<ChunkLoadStatus> chunkLoadStatuses;
    private final LongSet chunksToUnload;
    private final Queue<ChunkEntities<T>> loadingInbox;
    
    public PersistentEntitySectionManager(final Class<T> entityClass, final LevelCallback<T> callbacks, final EntityPersistentStorage<T> permanentStorage) {
        this.knownUuids = (Set<UUID>)Sets.newHashSet();
        this.chunkVisibility = new Long2ObjectOpenHashMap<Visibility>();
        this.chunkLoadStatuses = new Long2ObjectOpenHashMap<ChunkLoadStatus>();
        this.chunksToUnload = new LongOpenHashSet();
        this.loadingInbox = (Queue<ChunkEntities<T>>)Queues.newConcurrentLinkedQueue();
        this.visibleEntityStorage = new EntityLookup<T>();
        this.sectionStorage = new EntitySectionStorage<T>(entityClass, this.chunkVisibility);
        this.chunkVisibility.defaultReturnValue(Visibility.HIDDEN);
        this.chunkLoadStatuses.defaultReturnValue(ChunkLoadStatus.FRESH);
        this.callbacks = callbacks;
        this.permanentStorage = permanentStorage;
        this.entityGetter = new LevelEntityGetterAdapter<T>(this.visibleEntityStorage, this.sectionStorage);
    }
    
    public List<Entity> getEntities(final ChunkPos chunkPos) {
        return this.sectionStorage.getExistingSectionsInChunk(chunkPos.toLong()).flatMap((Function<? super EntitySection<T>, ? extends Stream<?>>)EntitySection::getEntities).map(entity -> entity).collect((Collector<? super Object, ?, List<Entity>>)Collectors.toList());
    }
    
    public boolean isPending(final long pair) {
        return this.chunkLoadStatuses.get(pair) == ChunkLoadStatus.PENDING;
    }
    
    void removeSectionIfEmpty(final long sectionKey, final EntitySection<T> section) {
        if (section.isEmpty()) {
            this.sectionStorage.remove(sectionKey);
        }
    }
    
    private boolean addEntityUuid(final T entity) {
        AsyncCatcher.catchOp("Entity add by UUID");
        if (!this.knownUuids.add(entity.getUUID())) {
            PersistentEntitySectionManager.LOGGER.warn("UUID of added entity already exists: {}", entity);
            return false;
        }
        return true;
    }
    
    public boolean addNewEntity(final T entity) {
        return this.addEntity(entity, false);
    }
    
    private boolean addEntity(final T entity, final boolean worldGenSpawned) {
        AsyncCatcher.catchOp("Entity add");
        final Entity entityCasted = (Entity)entity;
        final boolean wasRemoved = entityCasted.isRemoved();
        final boolean screened = PlatformHooks.get().screenEntity((ServerLevel)entityCasted.level(), entityCasted, worldGenSpawned, true);
        if ((!wasRemoved && entityCasted.isRemoved()) || !screened) {
            return false;
        }
        if (!this.addEntityUuid(entity)) {
            return false;
        }
        final long packedSectionPos = SectionPos.asLong(entity.blockPosition());
        final EntitySection<T> section = this.sectionStorage.getOrCreateSection(packedSectionPos);
        section.add(entity);
        entity.setLevelCallback(new Callback(entity, packedSectionPos, section));
        if (!worldGenSpawned) {
            this.callbacks.onCreated(entity);
        }
        final Visibility effectiveStatus = getEffectiveStatus(entity, section.getStatus());
        if (effectiveStatus.isAccessible()) {
            this.startTracking(entity);
        }
        if (effectiveStatus.isTicking()) {
            this.startTicking(entity);
        }
        return true;
    }
    
    static <T extends EntityAccess> Visibility getEffectiveStatus(final T entity, final Visibility visibility) {
        return entity.isAlwaysTicking() ? Visibility.TICKING : visibility;
    }
    
    public boolean isTicking(final ChunkPos chunkPos) {
        return this.chunkVisibility.get(chunkPos.toLong()).isTicking();
    }
    
    public void addLegacyChunkEntities(final Stream<T> entities) {
        entities.forEach(entity -> this.addEntity(entity, true));
    }
    
    public void addWorldGenChunkEntities(final Stream<T> entities) {
        entities.forEach(entity -> this.addEntity(entity, false));
    }
    
    void startTicking(final T entity) {
        AsyncCatcher.catchOp("Entity start ticking");
        this.callbacks.onTickingStart(entity);
    }
    
    void stopTicking(final T entity) {
        AsyncCatcher.catchOp("Entity stop ticking");
        this.callbacks.onTickingEnd(entity);
    }
    
    void startTracking(final T entity) {
        AsyncCatcher.catchOp("Entity start tracking");
        this.visibleEntityStorage.add(entity);
        this.callbacks.onTrackingStart(entity);
    }
    
    void stopTracking(final T entity) {
        AsyncCatcher.catchOp("Entity stop tracking");
        this.callbacks.onTrackingEnd(entity);
        this.visibleEntityStorage.remove(entity);
    }
    
    public void updateChunkStatus(final ChunkPos chunkPos, final FullChunkStatus fullChunkStatus) {
        final Visibility visibility = Visibility.fromFullChunkStatus(fullChunkStatus);
        this.updateChunkStatus(chunkPos, visibility);
    }
    
    public void updateChunkStatus(final ChunkPos pos, final Visibility visibility) {
        AsyncCatcher.catchOp("Update chunk status");
        final long packedChunkPos = pos.toLong();
        if (visibility == Visibility.HIDDEN) {
            this.chunkVisibility.remove(packedChunkPos);
            this.chunksToUnload.add(packedChunkPos);
        }
        else {
            this.chunkVisibility.put(packedChunkPos, visibility);
            this.chunksToUnload.remove(packedChunkPos);
            this.ensureChunkQueuedForLoad(packedChunkPos);
        }
        this.sectionStorage.getExistingSectionsInChunk(packedChunkPos).forEach(entitySection -> {
            final Visibility visibility2 = entitySection.updateChunkStatus(visibility);
            final boolean isAccessible = visibility2.isAccessible();
            final boolean isAccessible2 = visibility.isAccessible();
            final boolean isTicking = visibility2.isTicking();
            final boolean isTicking2 = visibility.isTicking();
            if (isTicking && !isTicking2) {
                entitySection.getEntities().filter(entity -> !entity.isAlwaysTicking()).forEach(this::stopTicking);
            }
            if (isAccessible && !isAccessible2) {
                entitySection.getEntities().filter(entity -> !entity.isAlwaysTicking()).forEach(this::stopTracking);
            }
            else if (!isAccessible && isAccessible2) {
                entitySection.getEntities().filter(entity -> !entity.isAlwaysTicking()).forEach(this::startTracking);
            }
            if (!isTicking && isTicking2) {
                entitySection.getEntities().filter(entity -> !entity.isAlwaysTicking()).forEach(this::startTicking);
            }
        });
    }
    
    public void ensureChunkQueuedForLoad(final long chunkPosValue) {
        AsyncCatcher.catchOp("Entity chunk save");
        final ChunkLoadStatus chunkLoadStatus = this.chunkLoadStatuses.get(chunkPosValue);
        if (chunkLoadStatus == ChunkLoadStatus.FRESH) {
            this.requestChunkLoad(chunkPosValue);
        }
    }
    
    private boolean storeChunkSections(final long chunkPosValue, final Consumer<T> entityAction) {
        return this.storeChunkSections(chunkPosValue, entityAction, false);
    }
    
    private boolean storeChunkSections(final long chunkPosValue, final Consumer<T> entityAction, final boolean callEvent) {
        final ChunkLoadStatus chunkLoadStatus = this.chunkLoadStatuses.get(chunkPosValue);
        if (chunkLoadStatus == ChunkLoadStatus.PENDING) {
            return false;
        }
        final List<T> list = this.sectionStorage.getExistingSectionsInChunk(chunkPosValue).flatMap(entitySection -> entitySection.getEntities().filter(EntityAccess::shouldBeSaved)).collect((Collector<? super Object, ?, List<T>>)Collectors.toList());
        if (list.isEmpty()) {
            if (chunkLoadStatus == ChunkLoadStatus.LOADED) {
                if (callEvent) {
                    CraftEventFactory.callEntitiesUnloadEvent(((EntityStorage)this.permanentStorage).level, new ChunkPos(chunkPosValue), (List<Entity>)ImmutableList.of());
                }
                this.permanentStorage.storeEntities(new ChunkEntities<T>(new ChunkPos(chunkPosValue), (List<T>)ImmutableList.of()));
            }
            return true;
        }
        if (chunkLoadStatus == ChunkLoadStatus.FRESH) {
            this.requestChunkLoad(chunkPosValue);
            return false;
        }
        if (callEvent) {
            CraftEventFactory.callEntitiesUnloadEvent(((EntityStorage)this.permanentStorage).level, new ChunkPos(chunkPosValue), (List<Entity>)list.stream().map(entity -> entity).collect((Collector<? super Object, ?, List<? super Object>>)Collectors.toList()));
        }
        this.permanentStorage.storeEntities(new ChunkEntities<T>(new ChunkPos(chunkPosValue), list));
        list.forEach(entityAction);
        return true;
    }
    
    private void requestChunkLoad(final long chunkPosValue) {
        AsyncCatcher.catchOp("Entity chunk load request");
        this.chunkLoadStatuses.put(chunkPosValue, ChunkLoadStatus.PENDING);
        final ChunkPos chunkPos = new ChunkPos(chunkPosValue);
        final CompletableFuture<ChunkEntities<T>> loadEntities = this.permanentStorage.loadEntities(chunkPos);
        final Queue<ChunkEntities<T>> loadingInbox = this.loadingInbox;
        Objects.requireNonNull(loadingInbox);
        loadEntities.thenAccept((Consumer<? super ChunkEntities<T>>)loadingInbox::add).exceptionally(throwable -> {
            PersistentEntitySectionManager.LOGGER.error("Failed to read chunk {}", chunkPos, throwable);
            return null;
        });
    }
    
    private boolean processChunkUnload(final long chunkPosValue) {
        AsyncCatcher.catchOp("Entity chunk unload process");
        final boolean flag = this.storeChunkSections(chunkPosValue, entity -> entity.getPassengersAndSelf().forEach(this::unloadEntity), true);
        if (!flag) {
            return false;
        }
        this.chunkLoadStatuses.remove(chunkPosValue);
        return true;
    }
    
    private void unloadEntity(final EntityAccess entity) {
        entity.setRemoved(Entity.RemovalReason.UNLOADED_TO_CHUNK, EntityRemoveEvent.Cause.UNLOAD);
        entity.setLevelCallback(EntityInLevelCallback.NULL);
    }
    
    private void processUnloads() {
        this.chunksToUnload.removeIf(packedChunkPos -> this.chunkVisibility.get(packedChunkPos) != Visibility.HIDDEN || this.processChunkUnload(packedChunkPos));
    }
    
    public void processPendingLoads() {
        AsyncCatcher.catchOp("Entity chunk process pending loads");
        ChunkEntities<T> chunkEntities;
        while ((chunkEntities = this.loadingInbox.poll()) != null) {
            chunkEntities.getEntities().forEach(entity -> this.addEntity(entity, true));
            this.chunkLoadStatuses.put(chunkEntities.getPos().toLong(), ChunkLoadStatus.LOADED);
            final List<Entity> entities = this.getEntities(chunkEntities.getPos());
            CraftEventFactory.callEntitiesLoadEvent(((EntityStorage)this.permanentStorage).level, chunkEntities.getPos(), entities);
        }
    }
    
    public void tick() {
        AsyncCatcher.catchOp("Entity manager tick");
        this.processPendingLoads();
        this.processUnloads();
    }
    
    private LongSet getAllChunksToSave() {
        final LongSet allChunksWithExistingSections = this.sectionStorage.getAllChunksWithExistingSections();
        for (final Long2ObjectMap.Entry<ChunkLoadStatus> entry : Long2ObjectMaps.fastIterable(this.chunkLoadStatuses)) {
            if (entry.getValue() == ChunkLoadStatus.LOADED) {
                allChunksWithExistingSections.add(entry.getLongKey());
            }
        }
        return allChunksWithExistingSections;
    }
    
    public void autoSave() {
        AsyncCatcher.catchOp("Entity manager autosave");
        this.getAllChunksToSave().forEach(packedChunkPos -> {
            final boolean flag = this.chunkVisibility.get(packedChunkPos) == Visibility.HIDDEN;
            if (flag) {
                this.processChunkUnload(packedChunkPos);
            }
            else {
                this.storeChunkSections(packedChunkPos, entity -> {});
            }
        });
    }
    
    public void saveAll() {
        AsyncCatcher.catchOp("Entity manager save");
        final LongSet allChunksToSave = this.getAllChunksToSave();
        while (!allChunksToSave.isEmpty()) {
            this.permanentStorage.flush(false);
            this.processPendingLoads();
            allChunksToSave.removeIf(packedChunkPos -> {
                final boolean flag = this.chunkVisibility.get(packedChunkPos) == Visibility.HIDDEN;
                return flag ? this.processChunkUnload(packedChunkPos) : this.storeChunkSections(packedChunkPos, entity -> {});
            });
        }
        this.permanentStorage.flush(true);
    }
    
    @Override
    public void close() throws IOException {
        this.close(true);
    }
    
    public void close(final boolean save) throws IOException {
        if (save) {
            this.saveAll();
        }
        this.permanentStorage.close();
    }
    
    public boolean isLoaded(final UUID uuid) {
        return this.knownUuids.contains(uuid);
    }
    
    public LevelEntityGetter<T> getEntityGetter() {
        return this.entityGetter;
    }
    
    public boolean canPositionTick(final BlockPos pos) {
        return this.chunkVisibility.get(ChunkPos.asLong(pos)).isTicking();
    }
    
    public boolean canPositionTick(final ChunkPos chunkPos) {
        return this.chunkVisibility.get(chunkPos.toLong()).isTicking();
    }
    
    public boolean areEntitiesLoaded(final long chunkPos) {
        return this.chunkLoadStatuses.get(chunkPos) == ChunkLoadStatus.LOADED;
    }
    
    public void dumpSections(final Writer writer) throws IOException {
        final CsvOutput csvOutput = CsvOutput.builder().addColumn("x").addColumn("y").addColumn("z").addColumn("visibility").addColumn("load_status").addColumn("entity_count").build(writer);
        this.sectionStorage.getAllChunksWithExistingSections().forEach(packedChunkPos -> {
            final ChunkLoadStatus chunkLoadStatus = this.chunkLoadStatuses.get(packedChunkPos);
            this.sectionStorage.getExistingSectionPositionsInChunk(packedChunkPos).forEach(packedSectionPos -> {
                final EntitySection<T> section = this.sectionStorage.getSection(packedSectionPos);
                if (section != null) {
                    try {
                        csvOutput.writeRow(SectionPos.x(packedSectionPos), SectionPos.y(packedSectionPos), SectionPos.z(packedSectionPos), section.getStatus(), chunkLoadStatus, section.size());
                    }
                    catch (final IOException var7) {
                        throw new UncheckedIOException(var7);
                    }
                }
            });
        });
    }
    
    @VisibleForDebug
    public String gatherStats() {
        return this.knownUuids.size() + "," + this.visibleEntityStorage.count() + "," + this.sectionStorage.count() + "," + this.chunkLoadStatuses.size() + "," + this.chunkVisibility.size() + "," + this.loadingInbox.size() + "," + this.chunksToUnload.size();
    }
    
    @VisibleForDebug
    public int count() {
        return this.visibleEntityStorage.count();
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    class Callback implements EntityInLevelCallback
    {
        private final T entity;
        private long currentSectionKey;
        private EntitySection<T> currentSection;
        
        Callback(final T entity, final long currentSectionKey, final EntitySection<T> currentSection) {
            this.entity = entity;
            this.currentSectionKey = currentSectionKey;
            this.currentSection = currentSection;
        }
        
        @Override
        public void onMove() {
            final BlockPos blockPos = this.entity.blockPosition();
            final long packedSectionPos = SectionPos.asLong(blockPos);
            if (packedSectionPos != this.currentSectionKey) {
                AsyncCatcher.catchOp("Entity move");
                final Visibility status = this.currentSection.getStatus();
                if (!this.currentSection.remove(this.entity)) {
                    PersistentEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (moving to {})", this.entity, SectionPos.of(this.currentSectionKey), packedSectionPos);
                }
                PersistentEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
                final EntitySection<T> section = PersistentEntitySectionManager.this.sectionStorage.getOrCreateSection(packedSectionPos);
                section.add(this.entity);
                this.currentSection = section;
                this.currentSectionKey = packedSectionPos;
                this.updateStatus(status, section.getStatus());
            }
        }
        
        private void updateStatus(final Visibility oldVisibility, final Visibility newVisibility) {
            final Visibility effectiveStatus = PersistentEntitySectionManager.getEffectiveStatus(this.entity, oldVisibility);
            final Visibility effectiveStatus2 = PersistentEntitySectionManager.getEffectiveStatus(this.entity, newVisibility);
            if (effectiveStatus == effectiveStatus2) {
                if (effectiveStatus2.isAccessible()) {
                    PersistentEntitySectionManager.this.callbacks.onSectionChange(this.entity);
                }
            }
            else {
                final boolean isAccessible = effectiveStatus.isAccessible();
                final boolean isAccessible2 = effectiveStatus2.isAccessible();
                if (isAccessible && !isAccessible2) {
                    PersistentEntitySectionManager.this.stopTracking(this.entity);
                }
                else if (!isAccessible && isAccessible2) {
                    PersistentEntitySectionManager.this.startTracking(this.entity);
                }
                final boolean isTicking = effectiveStatus.isTicking();
                final boolean isTicking2 = effectiveStatus2.isTicking();
                if (isTicking && !isTicking2) {
                    PersistentEntitySectionManager.this.stopTicking(this.entity);
                }
                else if (!isTicking && isTicking2) {
                    PersistentEntitySectionManager.this.startTicking(this.entity);
                }
                if (isAccessible2) {
                    PersistentEntitySectionManager.this.callbacks.onSectionChange(this.entity);
                }
            }
        }
        
        @Override
        public void onRemove(final Entity.RemovalReason reason) {
            AsyncCatcher.catchOp("Entity remove");
            if (!this.currentSection.remove(this.entity)) {
                PersistentEntitySectionManager.LOGGER.warn("Entity {} wasn't found in section {} (destroying due to {})", this.entity, SectionPos.of(this.currentSectionKey), reason);
            }
            final Visibility effectiveStatus = PersistentEntitySectionManager.getEffectiveStatus(this.entity, this.currentSection.getStatus());
            if (effectiveStatus.isTicking()) {
                PersistentEntitySectionManager.this.stopTicking(this.entity);
            }
            if (effectiveStatus.isAccessible()) {
                PersistentEntitySectionManager.this.stopTracking(this.entity);
            }
            if (reason.shouldDestroy()) {
                PersistentEntitySectionManager.this.callbacks.onDestroyed(this.entity);
            }
            PersistentEntitySectionManager.this.knownUuids.remove(this.entity.getUUID());
            this.entity.setLevelCallback(Callback.NULL);
            PersistentEntitySectionManager.this.removeSectionIfEmpty(this.currentSectionKey, this.currentSection);
        }
    }
    
    enum ChunkLoadStatus
    {
        FRESH, 
        PENDING, 
        LOADED;
    }
}

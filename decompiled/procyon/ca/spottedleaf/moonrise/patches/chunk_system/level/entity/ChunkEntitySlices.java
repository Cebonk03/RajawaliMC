// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.entity;

import java.util.AbstractList;
import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import com.mojang.logging.LogUtils;
import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import net.minecraft.world.level.entity.Visibility;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.TagValueOutput;
import java.util.function.BiFunction;
import ca.spottedleaf.moonrise.common.PlatformHooks;
import java.util.HashMap;
import net.minecraft.nbt.ListTag;
import java.util.Collection;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.storage.ValueInput;
import java.util.stream.Collector;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.server.level.ServerLevel;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import net.minecraft.server.level.FullChunkStatus;
import ca.spottedleaf.moonrise.common.list.EntityList;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

public final class ChunkEntitySlices
{
    private static final Logger LOGGER;
    public final int minSection;
    public final int maxSection;
    public final int chunkX;
    public final int chunkZ;
    public final Level world;
    private final EntityCollectionBySection allEntities;
    private final EntityCollectionBySection hardCollidingEntities;
    public final EntityCollectionBySection allProjectileHittableEntities;
    private final Reference2ObjectOpenHashMap<Class<? extends Entity>, EntityCollectionBySection> entitiesByClass;
    private final Reference2ObjectOpenHashMap<EntityType<?>, EntityCollectionBySection> entitiesByType;
    private final EntityList entities;
    public FullChunkStatus status;
    public final ChunkData chunkData;
    private boolean isTransient;
    private boolean preventStatusUpdates;
    
    public boolean isTransient() {
        return this.isTransient;
    }
    
    public void setTransient(final boolean value) {
        this.isTransient = value;
    }
    
    public ChunkEntitySlices(final Level world, final int chunkX, final int chunkZ, final FullChunkStatus status, final ChunkData chunkData, final int minSection, final int maxSection) {
        this.entities = new EntityList();
        this.minSection = minSection;
        this.maxSection = maxSection;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.world = world;
        this.allEntities = new EntityCollectionBySection(this);
        this.hardCollidingEntities = new EntityCollectionBySection(this);
        this.allProjectileHittableEntities = new EntityCollectionBySection(this);
        this.entitiesByClass = new Reference2ObjectOpenHashMap<Class<? extends Entity>, EntityCollectionBySection>();
        this.entitiesByType = new Reference2ObjectOpenHashMap<EntityType<?>, EntityCollectionBySection>();
        this.status = status;
        this.chunkData = chunkData;
    }
    
    public static List<Entity> readEntities(final ServerLevel world, final ChunkPos pos, final CompoundTag compoundTag) {
        try (final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(pos), ChunkEntitySlices.LOGGER)) {
            final ValueInput valueinput = TagValueInput.create(scopedCollector, world.registryAccess(), compoundTag);
            return EntityType.loadEntitiesRecursive(valueinput.childrenListOrEmpty("Entities"), world, EntitySpawnReason.LOAD).collect((Collector<? super Entity, ?, ImmutableList<? super Entity>>)ImmutableList.toImmutableList());
        }
    }
    
    public static void copyEntities(final CompoundTag from, final CompoundTag into) {
        if (from == null) {
            return;
        }
        final ListTag entitiesFrom = from.getListOrEmpty("Entities");
        if (entitiesFrom == null || entitiesFrom.isEmpty()) {
            return;
        }
        final ListTag entitiesInto = into.getListOrEmpty("Entities");
        into.put("Entities", entitiesInto);
        entitiesInto.addAll(0, entitiesFrom);
    }
    
    public static CompoundTag saveEntityChunk(final List<Entity> entities, final ChunkPos chunkPos, final ServerLevel world) {
        return saveEntityChunk0(entities, chunkPos, world, false);
    }
    
    public static CompoundTag saveEntityChunk0(final List<Entity> entities, final ChunkPos chunkPos, final ServerLevel world, final boolean force) {
        if (!force && entities.isEmpty()) {
            return null;
        }
        final ListTag entitiesTag = new ListTag();
        final Map<EntityType<?>, Integer> savedEntityCounts = new HashMap<EntityType<?>, Integer>();
        final ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(chunkPos), ChunkEntitySlices.LOGGER);
        try {
            for (Entity entity : PlatformHooks.get().modifySavedEntities(world, chunkPos.x, chunkPos.z, entities)) {
                final EntityType<?> entityType = entity.getType();
                final int saveLimit = world.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
                if (saveLimit > -1) {
                    if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                        continue;
                    }
                    savedEntityCounts.merge(entityType, 1, Integer::sum);
                }
                final TagValueOutput savedEntity = TagValueOutput.createWithContext(scopedCollector.forChild(entity.problemPath()), entity.registryAccess());
                try {
                    if (!entity.save(savedEntity)) {
                        continue;
                    }
                    ((AbstractList<CompoundTag>)entitiesTag).add(savedEntity.buildResult());
                }
                catch (final Exception ex) {
                    ChunkEntitySlices.LOGGER.error("Entity type " + String.valueOf(entity.getType()) + " failed to serialize", (Throwable)ex);
                }
            }
            scopedCollector.close();
        }
        catch (final Throwable t) {
            try {
                scopedCollector.close();
            }
            catch (final Throwable exception) {
                t.addSuppressed(exception);
            }
            throw t;
        }
        final CompoundTag ret = NbtUtils.addCurrentDataVersion(new CompoundTag());
        ret.put("Entities", entitiesTag);
        ret.store("Position", ChunkPos.CODEC, chunkPos);
        return (!force && entitiesTag.isEmpty()) ? null : ret;
    }
    
    public CompoundTag save() {
        final int len = this.entities.size();
        if (len == 0) {
            return null;
        }
        final Entity[] rawData = this.entities.getRawData();
        final List<Entity> collectedEntities = new ArrayList<Entity>(len);
        for (final Entity entity : rawData) {
            if (entity.shouldBeSaved()) {
                collectedEntities.add(entity);
            }
        }
        if (collectedEntities.isEmpty()) {
            return null;
        }
        return saveEntityChunk(collectedEntities, new ChunkPos(this.chunkX, this.chunkZ), (ServerLevel)this.world);
    }
    
    public boolean unload() {
        final int len = this.entities.size();
        for (final Entity entity : Arrays.copyOf(this.entities.getRawData(), len)) {
            if (!entity.isRemoved()) {
                if (entity.shouldBeSaved()) {
                    PlatformHooks.get().unloadEntity(entity);
                    if (entity.isVehicle()) {
                        for (final Entity passenger : entity.getIndirectPassengers()) {
                            PlatformHooks.get().unloadEntity(passenger);
                        }
                    }
                }
            }
        }
        return this.entities.size() != 0;
    }
    
    public List<Entity> getAllEntities() {
        final int len = this.entities.size();
        if (len == 0) {
            return new ArrayList<Entity>();
        }
        final Entity[] rawData = this.entities.getRawData();
        final List<Entity> collectedEntities = new ArrayList<Entity>(len);
        for (int i = 0; i < len; ++i) {
            collectedEntities.add(rawData[i]);
        }
        return collectedEntities;
    }
    
    public boolean isEmpty() {
        return this.entities.size() == 0;
    }
    
    public void mergeInto(final ChunkEntitySlices slices) {
        final Entity[] entities = this.entities.getRawData();
        for (int i = 0, size = Math.min(entities.length, this.entities.size()); i < size; ++i) {
            final Entity entity = entities[i];
            slices.addEntity(entity, entity.moonrise$getSectionY());
        }
    }
    
    public boolean startPreventingStatusUpdates() {
        final boolean ret = this.preventStatusUpdates;
        this.preventStatusUpdates = true;
        return ret;
    }
    
    public boolean isPreventingStatusUpdates() {
        return this.preventStatusUpdates;
    }
    
    public void stopPreventingStatusUpdates(final boolean prev) {
        this.preventStatusUpdates = prev;
    }
    
    public void updateStatus(final FullChunkStatus status, final EntityLookup lookup) {
        this.status = status;
        final Entity[] entities = this.entities.getRawData();
        for (int i = 0, size = this.entities.size(); i < size; ++i) {
            final Entity entity = entities[i];
            final Visibility oldVisibility = EntityLookup.getEntityStatus(entity);
            entity.moonrise$setChunkStatus(status);
            final Visibility newVisibility = EntityLookup.getEntityStatus(entity);
            lookup.entityStatusChange(entity, this, oldVisibility, newVisibility, false, false, false);
        }
    }
    
    public boolean addEntity(final Entity entity, final int chunkSection) {
        if (!this.entities.add(entity)) {
            return false;
        }
        entity.moonrise$setChunkStatus(this.status);
        entity.moonrise$setChunkData(this.chunkData);
        final int sectionIndex = chunkSection - this.minSection;
        this.allEntities.addEntity(entity, sectionIndex);
        if (entity.hittableByProjectile) {
            this.allProjectileHittableEntities.addEntity(entity, sectionIndex);
        }
        if (entity.moonrise$isHardColliding()) {
            this.hardCollidingEntities.addEntity(entity, sectionIndex);
        }
        final Iterator<Reference2ObjectMap.Entry<Class<? extends Entity>, EntityCollectionBySection>> iterator = this.entitiesByClass.reference2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            final Reference2ObjectMap.Entry<Class<? extends Entity>, EntityCollectionBySection> entry = iterator.next();
            if (entry.getKey().isInstance(entity)) {
                entry.getValue().addEntity(entity, sectionIndex);
            }
        }
        EntityCollectionBySection byType = this.entitiesByType.get(entity.getType());
        if (byType != null) {
            byType.addEntity(entity, sectionIndex);
        }
        else {
            this.entitiesByType.put(entity.getType(), byType = new EntityCollectionBySection(this));
            byType.addEntity(entity, sectionIndex);
        }
        return true;
    }
    
    public boolean removeEntity(final Entity entity, final int chunkSection) {
        if (!this.entities.remove(entity)) {
            return false;
        }
        entity.moonrise$setChunkStatus(null);
        entity.moonrise$setChunkData(null);
        final int sectionIndex = chunkSection - this.minSection;
        this.allEntities.removeEntity(entity, sectionIndex);
        if (entity.hittableByProjectile) {
            this.allProjectileHittableEntities.removeEntity(entity, sectionIndex);
        }
        if (entity.moonrise$isHardColliding()) {
            this.hardCollidingEntities.removeEntity(entity, sectionIndex);
        }
        final Iterator<Reference2ObjectMap.Entry<Class<? extends Entity>, EntityCollectionBySection>> iterator = this.entitiesByClass.reference2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            final Reference2ObjectMap.Entry<Class<? extends Entity>, EntityCollectionBySection> entry = iterator.next();
            if (entry.getKey().isInstance(entity)) {
                entry.getValue().removeEntity(entity, sectionIndex);
            }
        }
        final EntityCollectionBySection byType = this.entitiesByType.get(entity.getType());
        byType.removeEntity(entity, sectionIndex);
        return true;
    }
    
    public void getHardCollidingEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
        this.hardCollidingEntities.getEntities(except, box, into, predicate);
    }
    
    public void getEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
        this.allEntities.getEntities(except, box, into, predicate);
    }
    
    public boolean getEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate, final int maxCount) {
        return this.allEntities.getEntitiesLimited(except, box, into, predicate, maxCount);
    }
    
    public <T extends Entity> void getEntities(final EntityType<?> type, final AABB box, final List<? super T> into, final Predicate<? super T> predicate) {
        final EntityCollectionBySection byType = this.entitiesByType.get(type);
        if (byType != null) {
            byType.getEntities(null, box, (List<Entity>)into, (Predicate<? super Entity>)predicate);
        }
    }
    
    public <T extends Entity> boolean getEntities(final EntityType<?> type, final AABB box, final List<? super T> into, final Predicate<? super T> predicate, final int maxCount) {
        final EntityCollectionBySection byType = this.entitiesByType.get(type);
        return byType != null && byType.getEntitiesLimited(null, box, (List<Entity>)into, (Predicate<? super Entity>)predicate, maxCount);
    }
    
    protected EntityCollectionBySection initClass(final Class<? extends Entity> clazz) {
        final EntityCollectionBySection ret = new EntityCollectionBySection(this);
        for (int sectionIndex = 0; sectionIndex < this.allEntities.entitiesBySection.length; ++sectionIndex) {
            final BasicEntityList<Entity> sectionEntities = this.allEntities.entitiesBySection[sectionIndex];
            if (sectionEntities != null) {
                final Entity[] storage = sectionEntities.storage;
                for (int i = 0, len = Math.min(storage.length, sectionEntities.size()); i < len; ++i) {
                    final Entity entity = storage[i];
                    if (clazz.isInstance(entity)) {
                        ret.addEntity(entity, sectionIndex);
                    }
                }
            }
        }
        return ret;
    }
    
    public <T extends Entity> void getEntities(final Class<? extends T> clazz, final Entity except, final AABB box, final List<? super T> into, final Predicate<? super T> predicate) {
        EntityCollectionBySection collection = this.entitiesByClass.get(clazz);
        if (collection != null) {
            collection.getEntities(except, box, (List<Entity>)into, (Predicate<? super Entity>)predicate);
        }
        else {
            this.entitiesByClass.put(clazz, collection = this.initClass(clazz));
            collection.getEntities(except, box, (List<Entity>)into, (Predicate<? super Entity>)predicate);
        }
    }
    
    public <T extends Entity> boolean getEntities(final Class<? extends T> clazz, final Entity except, final AABB box, final List<? super T> into, final Predicate<? super T> predicate, final int maxCount) {
        EntityCollectionBySection collection = this.entitiesByClass.get(clazz);
        if (collection != null) {
            return collection.getEntitiesLimited(except, box, (List<Entity>)into, (Predicate<? super Entity>)predicate, maxCount);
        }
        this.entitiesByClass.put(clazz, collection = this.initClass(clazz));
        return collection.getEntitiesLimited(except, box, (List<Entity>)into, (Predicate<? super Entity>)predicate, maxCount);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    private static final class BasicEntityList<E extends Entity>
    {
        private static final Entity[] EMPTY;
        private static final int DEFAULT_CAPACITY = 4;
        private E[] storage;
        private int size;
        private Int2IntOpenHashMap entityToIndex;
        
        private void setupIndexMap() {
            (this.entityToIndex = new Int2IntOpenHashMap(2, 0.8f)).defaultReturnValue(Integer.MIN_VALUE);
        }
        
        public BasicEntityList() {
            this(0);
        }
        
        public BasicEntityList(final int cap) {
            this.entityToIndex = null;
            this.storage = (E[])((cap <= 0) ? BasicEntityList.EMPTY : new Entity[cap]);
        }
        
        public boolean isEmpty() {
            return this.size == 0;
        }
        
        public int size() {
            return this.size;
        }
        
        private void resize() {
            if (this.storage == BasicEntityList.EMPTY) {
                this.storage = (E[])new Entity[4];
                this.setupIndexMap();
            }
            else {
                this.storage = Arrays.copyOf(this.storage, this.storage.length * 2);
            }
        }
        
        public void add(final E entity) {
            final int idx = this.size++;
            if (idx >= this.storage.length) {
                this.resize();
                this.storage[idx] = entity;
            }
            else {
                this.storage[idx] = entity;
            }
            this.entityToIndex.put(entity.getId(), idx);
        }
        
        public int indexOf(final E entity) {
            final E[] storage = this.storage;
            for (int i = 0, len = Math.min(this.storage.length, this.size); i < len; ++i) {
                if (storage[i] == entity) {
                    return i;
                }
            }
            return -1;
        }
        
        public boolean remove(final E entity) {
            if (this.entityToIndex == null) {
                return false;
            }
            final int index = this.entityToIndex.remove(entity.getId());
            if (index == Integer.MIN_VALUE) {
                return false;
            }
            final int size = this.size - 1;
            this.size = size;
            final int endIndex = size;
            if (index != endIndex) {
                final E end = this.storage[endIndex];
                this.storage[index] = end;
                this.entityToIndex.put(end.getId(), index);
            }
            this.storage[endIndex] = null;
            return true;
        }
        
        public boolean has(final E entity) {
            return this.entityToIndex != null && this.entityToIndex.containsKey(entity.getId());
        }
        
        static {
            EMPTY = new Entity[0];
        }
    }
    
    public static final class EntityCollectionBySection
    {
        private final ChunkEntitySlices slices;
        private final BasicEntityList<Entity>[] entitiesBySection;
        private int count;
        
        public EntityCollectionBySection(final ChunkEntitySlices slices) {
            this.slices = slices;
            final int sectionCount = slices.maxSection - slices.minSection + 1;
            this.entitiesBySection = new BasicEntityList[sectionCount];
        }
        
        public void addEntity(final Entity entity, final int sectionIndex) {
            BasicEntityList<Entity> list = this.entitiesBySection[sectionIndex];
            if (list != null && list.has(entity)) {
                return;
            }
            if (list == null) {
                list = (this.entitiesBySection[sectionIndex] = new BasicEntityList<Entity>());
            }
            list.add(entity);
            ++this.count;
        }
        
        public void removeEntity(final Entity entity, final int sectionIndex) {
            final BasicEntityList<Entity> list = this.entitiesBySection[sectionIndex];
            if (list == null || !list.remove(entity)) {
                return;
            }
            --this.count;
            if (list.isEmpty()) {
                this.entitiesBySection[sectionIndex] = null;
            }
        }
        
        public void getEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
            if (this.count == 0) {
                return;
            }
            final int minSection = this.slices.minSection;
            final int maxSection = this.slices.maxSection;
            final double boxMinX = box.minX;
            final double boxMinY = box.minY;
            final double boxMinZ = box.minZ;
            final double boxMaxX = box.maxX;
            final double boxMaxY = box.maxY;
            final double boxMaxZ = box.maxZ;
            final int min = Mth.clamp(Mth.floor(boxMinY - 2.0) >> 4, minSection, maxSection);
            final int max = Mth.clamp(Mth.floor(boxMaxY + 2.0) >> 4, minSection, maxSection);
            final BasicEntityList<Entity>[] entitiesBySection = this.entitiesBySection;
            for (int section = min; section <= max; ++section) {
                final BasicEntityList<Entity> list = entitiesBySection[section - minSection];
                if (list != null) {
                    final Entity[] storage = list.storage;
                    for (int i = 0, len = Math.min(storage.length, list.size()); i < len; ++i) {
                        final Entity entity = storage[i];
                        if (entity != null) {
                            if (entity != except) {
                                final AABB entityBB = entity.getBoundingBox();
                                if (entityBB.maxX > boxMinX && entityBB.minX < boxMaxX && entityBB.maxY > boxMinY && entityBB.minY < boxMaxY && entityBB.maxZ > boxMinZ) {
                                    if (entityBB.minZ < boxMaxZ) {
                                        if (predicate == null || predicate.test(entity)) {
                                            into.add(entity);
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        public boolean getEntitiesLimited(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate, final int maxCount) {
            if (this.count == 0) {
                return false;
            }
            final int minSection = this.slices.minSection;
            final int maxSection = this.slices.maxSection;
            final double boxMinX = box.minX;
            final double boxMinY = box.minY;
            final double boxMinZ = box.minZ;
            final double boxMaxX = box.maxX;
            final double boxMaxY = box.maxY;
            final double boxMaxZ = box.maxZ;
            final int min = Mth.clamp(Mth.floor(boxMinY - 2.0) >> 4, minSection, maxSection);
            final int max = Mth.clamp(Mth.floor(boxMaxY + 2.0) >> 4, minSection, maxSection);
            final BasicEntityList<Entity>[] entitiesBySection = this.entitiesBySection;
            for (int section = min; section <= max; ++section) {
                final BasicEntityList<Entity> list = entitiesBySection[section - minSection];
                if (list != null) {
                    final Entity[] storage = list.storage;
                    for (int i = 0, len = Math.min(storage.length, list.size()); i < len; ++i) {
                        final Entity entity = storage[i];
                        if (entity != null) {
                            if (entity != except) {
                                final AABB entityBB = entity.getBoundingBox();
                                if (entityBB.maxX > boxMinX && entityBB.minX < boxMaxX && entityBB.maxY > boxMinY && entityBB.minY < boxMaxY && entityBB.maxZ > boxMinZ) {
                                    if (entityBB.minZ < boxMaxZ) {
                                        if (predicate == null || predicate.test(entity)) {
                                            into.add(entity);
                                            if (into.size() >= maxCount) {
                                                return true;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            return false;
        }
    }
}

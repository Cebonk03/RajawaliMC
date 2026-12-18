// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.level.entity;

import java.util.NoSuchElementException;
import org.slf4j.LoggerFactory;
import net.minecraft.world.level.entity.EntityAccess;
import ca.spottedleaf.moonrise.common.util.CoordinateUtils;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.util.Mth;
import ca.spottedleaf.moonrise.common.util.WorldUtil;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ChunkPos;
import java.util.List;
import java.util.function.Predicate;
import com.universeprojects.util.collection.lists.SimpleEntityList;
import java.util.function.Consumer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.entity.Visibility;
import java.util.Iterator;
import net.minecraft.util.AbortableIterationConsumer;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.Arrays;
import net.minecraft.server.level.FullChunkStatus;
import ca.spottedleaf.moonrise.common.list.EntityList;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import ca.spottedleaf.concurrentutil.map.ConcurrentLong2ReferenceChainedHashTable;
import net.minecraft.world.level.entity.LevelCallback;
import ca.spottedleaf.concurrentutil.map.SWMRLong2ObjectHashTable;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelEntityGetter;

public abstract class EntityLookup implements LevelEntityGetter<Entity>
{
    private static final Logger LOGGER;
    protected static final int REGION_SHIFT = 5;
    protected static final int REGION_MASK = 31;
    protected static final int REGION_SIZE = 32;
    public final Level world;
    protected final SWMRLong2ObjectHashTable<ChunkSlicesRegion> regions;
    protected final LevelCallback<Entity> worldCallback;
    protected final ConcurrentLong2ReferenceChainedHashTable<Entity> entityById;
    protected final ConcurrentHashMap<UUID, Entity> entityByUUID;
    protected final EntityList accessibleEntities;
    
    public EntityLookup(final Level world, final LevelCallback<Entity> worldCallback) {
        this.regions = new SWMRLong2ObjectHashTable<ChunkSlicesRegion>(128, 0.5f);
        this.entityById = new ConcurrentLong2ReferenceChainedHashTable<Entity>();
        this.entityByUUID = new ConcurrentHashMap<UUID, Entity>();
        this.accessibleEntities = new EntityList();
        this.world = world;
        this.worldCallback = worldCallback;
    }
    
    protected abstract Boolean blockTicketUpdates();
    
    protected abstract void setBlockTicketUpdates(final Boolean p0);
    
    protected abstract void checkThread(final int p0, final int p1, final String p2);
    
    protected abstract void checkThread(final Entity p0, final String p1);
    
    protected abstract ChunkEntitySlices createEntityChunk(final int p0, final int p1, final boolean p2);
    
    protected abstract void onEmptySlices(final int p0, final int p1);
    
    protected abstract void entitySectionChangeCallback(final Entity p0, final int p1, final int p2, final int p3, final int p4, final int p5, final int p6);
    
    protected abstract void addEntityCallback(final Entity p0);
    
    protected abstract void removeEntityCallback(final Entity p0);
    
    protected abstract void entityStartLoaded(final Entity p0);
    
    protected abstract void entityEndLoaded(final Entity p0);
    
    protected abstract void entityStartTicking(final Entity p0);
    
    protected abstract void entityEndTicking(final Entity p0);
    
    protected abstract boolean screenEntity(final Entity p0, final boolean p1, final boolean p2);
    
    private static Entity maskNonAccessible(final Entity entity) {
        if (entity == null) {
            return null;
        }
        if (entity.isAlwaysTicking()) {
            return entity;
        }
        final FullChunkStatus entityStatus = entity.moonrise$getChunkStatus();
        if (entityStatus == null) {
            return null;
        }
        return switch (entityStatus) {
            default -> throw new MatchException(null, null);
            case INACCESSIBLE -> null;
            case FULL,  BLOCK_TICKING,  ENTITY_TICKING -> entity;
        };
    }
    
    @Override
    public Entity get(final int id) {
        return maskNonAccessible(this.entityById.get(id));
    }
    
    @Override
    public Entity get(final UUID id) {
        return maskNonAccessible((id == null) ? null : this.entityByUUID.get(id));
    }
    
    public boolean hasEntity(final UUID uuid) {
        return this.get(uuid) != null;
    }
    
    public String getDebugInfo() {
        return "count_id:" + this.entityById.size() + ",count_uuid:" + this.entityByUUID.size() + ",count_accessible:" + this.getEntityCount() + ",region_count:" + this.regions.size();
    }
    
    @Override
    public Iterable<Entity> getAll() {
        synchronized (this.accessibleEntities) {
            final int len = this.accessibleEntities.size();
            final Entity[] cpy = Arrays.copyOf(this.accessibleEntities.getRawData(), len, (Class<? extends Entity[]>)Entity[].class);
            return new ArrayIterable<Entity>(cpy, 0, len);
        }
    }
    
    public Entity[] all() {
        synchronized (this.accessibleEntities) {
            return Arrays.copyOf(this.accessibleEntities.getRawData(), this.accessibleEntities.size(), (Class<? extends Entity[]>)Entity[].class);
        }
    }
    
    public Iterable<Entity> getAllMapped() {
        return this.entityByUUID.values();
    }
    
    public int getEntityCount() {
        synchronized (this.accessibleEntities) {
            return this.accessibleEntities.size();
        }
    }
    
    public Entity[] getAllCopy() {
        synchronized (this.accessibleEntities) {
            return Arrays.copyOf(this.accessibleEntities.getRawData(), this.accessibleEntities.size(), (Class<? extends Entity[]>)Entity[].class);
        }
    }
    
    @Override
    public <U extends Entity> void get(final EntityTypeTest<Entity, U> filter, final AbortableIterationConsumer<U> action) {
        final Iterator<Entity> iterator = this.entityById.valueIterator();
        while (iterator.hasNext()) {
            final Entity entity = iterator.next();
            final Visibility visibility = getEntityStatus(entity);
            if (!visibility.isAccessible()) {
                continue;
            }
            final U casted = filter.tryCast(entity);
            if (casted != null && action.accept(casted).shouldAbort()) {
                break;
            }
        }
    }
    
    @Override
    public void get(final AABB box, final Consumer<Entity> action) {
        final List<Entity> entities = new SimpleEntityList<Entity>();
        this.getEntities(null, box, entities, null);
        for (int i = 0, len = entities.size(); i < len; ++i) {
            action.accept(entities.get(i));
        }
    }
    
    @Override
    public <U extends Entity> void get(final EntityTypeTest<Entity, U> filter, final AABB box, final AbortableIterationConsumer<U> action) {
        final List<Entity> entities = new SimpleEntityList<Entity>();
        this.getEntities(null, box, entities, null);
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final U casted = filter.tryCast(entities.get(i));
            if (casted != null && action.accept(casted).shouldAbort()) {
                break;
            }
        }
    }
    
    public void entityStatusChange(final Entity entity, final ChunkEntitySlices slices, final Visibility oldVisibility, final Visibility newVisibility, final boolean moved, final boolean created, final boolean destroyed) {
        this.checkThread(entity, "Entity status change must only happen on the main thread");
        if (entity.moonrise$isUpdatingSectionStatus()) {
            EntityLookup.LOGGER.error("Cannot recursively update entity chunk status for entity " + String.valueOf(entity), new Throwable());
            return;
        }
        final boolean entityStatusUpdateBefore = slices != null && slices.startPreventingStatusUpdates();
        if (entityStatusUpdateBefore) {
            EntityLookup.LOGGER.error("Cannot update chunk status for entity " + String.valueOf(entity) + " since entity chunk (" + slices.chunkX + "," + slices.chunkZ + ") is receiving update", new Throwable());
            return;
        }
        try {
            final Boolean ticketBlockBefore = this.blockTicketUpdates();
            try {
                entity.moonrise$setUpdatingSectionStatus(true);
                try {
                    if (created && this.worldCallback != null) {
                        this.worldCallback.onCreated(entity);
                    }
                    if (oldVisibility == newVisibility) {
                        if (moved && newVisibility.isAccessible() && this.worldCallback != null) {
                            this.worldCallback.onSectionChange(entity);
                        }
                        return;
                    }
                    if (newVisibility.ordinal() > oldVisibility.ordinal()) {
                        if (!oldVisibility.isAccessible() && newVisibility.isAccessible()) {
                            this.entityStartLoaded(entity);
                            synchronized (this.accessibleEntities) {
                                this.accessibleEntities.add(entity);
                            }
                            if (this.worldCallback != null) {
                                this.worldCallback.onTrackingStart(entity);
                            }
                        }
                        if (!oldVisibility.isTicking() && newVisibility.isTicking()) {
                            this.entityStartTicking(entity);
                            if (this.worldCallback != null) {
                                this.worldCallback.onTickingStart(entity);
                            }
                        }
                    }
                    else {
                        if (oldVisibility.isTicking() && !newVisibility.isTicking()) {
                            this.entityEndTicking(entity);
                            if (this.worldCallback != null) {
                                this.worldCallback.onTickingEnd(entity);
                            }
                        }
                        if (oldVisibility.isAccessible() && !newVisibility.isAccessible()) {
                            this.entityEndLoaded(entity);
                            synchronized (this.accessibleEntities) {
                                this.accessibleEntities.remove(entity);
                            }
                            if (this.worldCallback != null) {
                                this.worldCallback.onTrackingEnd(entity);
                            }
                        }
                    }
                    if (moved && newVisibility.isAccessible() && this.worldCallback != null) {
                        this.worldCallback.onSectionChange(entity);
                    }
                    if (destroyed && this.worldCallback != null) {
                        this.worldCallback.onDestroyed(entity);
                    }
                }
                finally {
                    entity.moonrise$setUpdatingSectionStatus(false);
                }
            }
            finally {
                this.setBlockTicketUpdates(ticketBlockBefore);
            }
        }
        finally {
            if (slices != null) {
                slices.stopPreventingStatusUpdates(false);
            }
        }
    }
    
    public void chunkStatusChange(final int x, final int z, final FullChunkStatus newStatus) {
        this.getChunk(x, z).updateStatus(newStatus, this);
    }
    
    public void addLegacyChunkEntities(final List<Entity> entities, final ChunkPos forChunk) {
        this.addEntityChunk(entities, forChunk, true);
    }
    
    public void addEntityChunkEntities(final List<Entity> entities, final ChunkPos forChunk) {
        this.addEntityChunk(entities, forChunk, true);
    }
    
    public void addWorldGenChunkEntities(final List<Entity> entities, final ChunkPos forChunk) {
        this.addEntityChunk(entities, forChunk, false);
    }
    
    protected void addRecursivelySafe(final Entity root, final boolean fromDisk) {
        if (!this.addEntity(root, fromDisk, true)) {
            root.stopRiding();
            return;
        }
        for (final Entity passenger : root.getPassengers()) {
            this.addRecursivelySafe(passenger, fromDisk);
        }
    }
    
    protected void addEntityChunk(final List<Entity> entities, final ChunkPos forChunk, final boolean fromDisk) {
        for (int i = 0, len = entities.size(); i < len; ++i) {
            final Entity entity = entities.get(i);
            if (!entity.isPassenger()) {
                if (forChunk != null && !entity.chunkPosition().equals(forChunk)) {
                    EntityLookup.LOGGER.warn("Root entity " + String.valueOf(entity) + " is outside of serialized chunk " + String.valueOf(forChunk));
                }
                else {
                    final Vec3 rootPosition = entity.position();
                    for (final Entity passenger : entity.getIndirectPassengers()) {
                        if (forChunk != null && !passenger.chunkPosition().equals(forChunk)) {
                            passenger.setPosRaw(rootPosition.x, rootPosition.y, rootPosition.z);
                        }
                    }
                    this.addRecursivelySafe(entity, fromDisk);
                }
            }
        }
    }
    
    public boolean addNewEntity(final Entity entity) {
        return this.addNewEntity(entity, true);
    }
    
    public boolean addNewEntity(final Entity entity, final boolean event) {
        return this.addEntity(entity, false, event);
    }
    
    public static Visibility getEntityStatus(final Entity entity) {
        if (entity.isAlwaysTicking()) {
            return Visibility.TICKING;
        }
        final FullChunkStatus entityStatus = entity.moonrise$getChunkStatus();
        if (entityStatus == null) {
            return Visibility.HIDDEN;
        }
        return switch (entityStatus) {
            default -> throw new MatchException(null, null);
            case INACCESSIBLE -> Visibility.HIDDEN;
            case FULL,  BLOCK_TICKING -> Visibility.TRACKED;
            case ENTITY_TICKING -> Visibility.TICKING;
        };
    }
    
    protected boolean addEntity(final Entity entity, final boolean fromDisk, final boolean event) {
        final BlockPos pos = entity.blockPosition();
        final int sectionX = pos.getX() >> 4;
        final int sectionY = Mth.clamp(pos.getY() >> 4, WorldUtil.getMinSection(this.world), WorldUtil.getMaxSection(this.world));
        final int sectionZ = pos.getZ() >> 4;
        this.checkThread(sectionX, sectionZ, "Cannot add entity off-main thread");
        if (entity.isRemoved()) {
            EntityLookup.LOGGER.warn("Refusing to add removed entity: " + String.valueOf(entity));
            return false;
        }
        if (entity.moonrise$isUpdatingSectionStatus()) {
            EntityLookup.LOGGER.warn("Entity " + String.valueOf(entity) + " is currently prevented from being added/removed to world since it is processing section status updates", new Throwable());
            return false;
        }
        if (!this.screenEntity(entity, fromDisk, event)) {
            return false;
        }
        Entity currentlyMapped = this.entityById.putIfAbsent(entity.getId(), entity);
        if (currentlyMapped != null) {
            EntityLookup.LOGGER.warn("Entity id already exists: " + entity.getId() + ", mapped to " + String.valueOf(currentlyMapped) + ", can't add " + String.valueOf(entity));
            return false;
        }
        currentlyMapped = this.entityByUUID.putIfAbsent(entity.getUUID(), entity);
        if (currentlyMapped != null) {
            this.entityById.remove(entity.getId(), entity);
            EntityLookup.LOGGER.warn("Entity uuid already exists: " + String.valueOf(entity.getUUID()) + ", mapped to " + String.valueOf(currentlyMapped) + ", can't add " + String.valueOf(entity));
            return false;
        }
        entity.moonrise$setSectionX(sectionX);
        entity.moonrise$setSectionY(sectionY);
        entity.moonrise$setSectionZ(sectionZ);
        final ChunkEntitySlices slices = this.getOrCreateChunk(sectionX, sectionZ);
        if (!slices.addEntity(entity, sectionY)) {
            EntityLookup.LOGGER.warn("Entity " + String.valueOf(entity) + " added to world '" + WorldUtil.getWorldName(this.world) + "', but was already contained in entity chunk (" + sectionX + "," + sectionZ);
        }
        entity.setLevelCallback(new EntityCallback(entity));
        this.addEntityCallback(entity);
        this.entityStatusChange(entity, slices, Visibility.HIDDEN, getEntityStatus(entity), false, !fromDisk, false);
        return true;
    }
    
    public boolean canRemoveEntity(final Entity entity) {
        if (entity.moonrise$isUpdatingSectionStatus()) {
            return false;
        }
        final int sectionX = entity.moonrise$getSectionX();
        final int sectionZ = entity.moonrise$getSectionZ();
        final ChunkEntitySlices slices = this.getChunk(sectionX, sectionZ);
        return slices == null || !slices.isPreventingStatusUpdates();
    }
    
    protected void removeEntity(final Entity entity) {
        final int sectionX = entity.moonrise$getSectionX();
        final int sectionY = entity.moonrise$getSectionY();
        final int sectionZ = entity.moonrise$getSectionZ();
        this.checkThread(sectionX, sectionZ, "Cannot remove entity off-main");
        if (!entity.isRemoved()) {
            throw new IllegalStateException("Only call Entity#setRemoved to remove an entity");
        }
        final ChunkEntitySlices slices = this.getChunk(sectionX, sectionZ);
        if (slices == null) {
            EntityLookup.LOGGER.warn("Cannot remove entity " + String.valueOf(entity) + " from null entity slices (" + sectionX + "," + sectionZ);
        }
        else {
            if (slices.isPreventingStatusUpdates()) {
                throw new IllegalStateException("Attempting to remove entity " + String.valueOf(entity) + " from entity slices (" + sectionX + "," + sectionZ + ") that is receiving status updates");
            }
            if (!slices.removeEntity(entity, sectionY)) {
                EntityLookup.LOGGER.warn("Failed to remove entity " + String.valueOf(entity) + " from entity slices (" + sectionX + "," + sectionZ);
            }
        }
        entity.moonrise$setSectionX(Integer.MIN_VALUE);
        entity.moonrise$setSectionY(Integer.MIN_VALUE);
        entity.moonrise$setSectionZ(Integer.MIN_VALUE);
        final Entity currentlyMapped;
        if ((currentlyMapped = this.entityById.remove(entity.getId(), entity)) != entity) {
            EntityLookup.LOGGER.warn("Failed to remove entity " + String.valueOf(entity) + " by id, current entity mapped: " + String.valueOf(currentlyMapped));
        }
        final Entity[] currentlyMappedArr = { null };
        this.entityByUUID.compute(entity.getUUID(), (keyInMap, valueInMap) -> {
            currentlyMappedArr[0] = valueInMap;
            if (valueInMap != entity) {
                return valueInMap;
            }
            else {
                return null;
            }
        });
        if (currentlyMappedArr[0] != entity) {
            EntityLookup.LOGGER.warn("Failed to remove entity " + String.valueOf(entity) + " by uuid, current entity mapped: " + String.valueOf(currentlyMappedArr[0]));
        }
        if (slices != null && slices.isEmpty()) {
            this.onEmptySlices(sectionX, sectionZ);
        }
    }
    
    protected ChunkEntitySlices moveEntity(final Entity entity) {
        this.checkThread(entity, "Cannot move entity off-main");
        final int sectionX = entity.moonrise$getSectionX();
        final int sectionY = entity.moonrise$getSectionY();
        final int sectionZ = entity.moonrise$getSectionZ();
        final BlockPos newPos = entity.blockPosition();
        final int newSectionX = newPos.getX() >> 4;
        final int newSectionY = Mth.clamp(newPos.getY() >> 4, WorldUtil.getMinSection(this.world), WorldUtil.getMaxSection(this.world));
        final int newSectionZ = newPos.getZ() >> 4;
        if (newSectionX == sectionX && newSectionY == sectionY && newSectionZ == sectionZ) {
            return null;
        }
        this.checkThread(newSectionX, newSectionZ, "Cannot move entity off-main");
        this.checkThread(sectionX, sectionZ, "Cannot move entity off-main");
        final ChunkEntitySlices old = this.getChunk(sectionX, sectionZ);
        final ChunkEntitySlices slices = this.getOrCreateChunk(newSectionX, newSectionZ);
        if (!old.removeEntity(entity, sectionY)) {
            EntityLookup.LOGGER.warn("Could not remove entity " + String.valueOf(entity) + " from its old chunk section (" + sectionX + "," + sectionY + "," + sectionZ + ") since it was not contained in the section");
        }
        if (!slices.addEntity(entity, newSectionY)) {
            EntityLookup.LOGGER.warn("Could not add entity " + String.valueOf(entity) + " to its new chunk section (" + newSectionX + "," + newSectionY + "," + newSectionZ + ") as it is already contained in the section");
        }
        entity.moonrise$setSectionX(newSectionX);
        entity.moonrise$setSectionY(newSectionY);
        entity.moonrise$setSectionZ(newSectionZ);
        if (old.isEmpty()) {
            this.onEmptySlices(sectionX, sectionZ);
        }
        this.entitySectionChangeCallback(entity, sectionX, sectionY, sectionZ, newSectionX, newSectionY, newSectionZ);
        return slices;
    }
    
    public void getEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    chunk.getEntities(except, box, into, predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void getProjectile(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isAccessible) {
                                    chunk.allProjectileHittableEntities.getEntities(except, box, into, predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void getHardCollidingEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    chunk.getHardCollidingEntities(except, box, into, predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public <T extends Entity> void getEntities(final EntityType<?> type, final AABB box, final List<? super T> into, final Predicate<? super T> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    chunk.getEntities(type, box, (List<? super Entity>)into, (Predicate<? super Entity>)predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public <T extends Entity> void getEntities(final Class<? extends T> clazz, final Entity except, final AABB box, final List<? super T> into, final Predicate<? super T> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    chunk.getEntities((Class<? extends Entity>)clazz, except, box, (List<? super Entity>)into, (Predicate<? super Entity>)predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void getItemEntities(final Class<? extends ItemEntity> clazz, final Entity except, final AABB box, final List<ItemEntity> into, final Predicate<? super ItemEntity> predicate) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfter(FullChunkStatus.FULL)) {
                                    chunk.getEntities((Class<? extends Entity>)clazz, except, box, (List<? super Entity>)into, (Predicate<? super Entity>)predicate);
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void getEntities(final Entity except, final AABB box, final List<Entity> into, final Predicate<? super Entity> predicate, final int maxCount) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    if (chunk.getEntities(except, box, into, predicate, maxCount)) {
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public <T extends Entity> void getEntities(final EntityType<?> type, final AABB box, final List<? super T> into, final Predicate<? super T> predicate, final int maxCount) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    if (chunk.getEntities(type, box, (List<? super Entity>)into, (Predicate<? super Entity>)predicate, maxCount)) {
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public <T extends Entity> void getEntities(final Class<? extends T> clazz, final Entity except, final AABB box, final List<? super T> into, final Predicate<? super T> predicate, final int maxCount) {
        final int minChunkX = Mth.floor(box.minX) - 2 >> 4;
        final int minChunkZ = Mth.floor(box.minZ) - 2 >> 4;
        final int maxChunkX = Mth.floor(box.maxX) + 2 >> 4;
        final int maxChunkZ = Mth.floor(box.maxZ) + 2 >> 4;
        final int minRegionX = minChunkX >> 5;
        final int minRegionZ = minChunkZ >> 5;
        final int maxRegionX = maxChunkX >> 5;
        for (int maxRegionZ = maxChunkZ >> 5, currRegionZ = minRegionZ; currRegionZ <= maxRegionZ; ++currRegionZ) {
            final int minZ = (currRegionZ == minRegionZ) ? (minChunkZ & 0x1F) : 0;
            final int maxZ = (currRegionZ == maxRegionZ) ? (maxChunkZ & 0x1F) : 31;
            for (int currRegionX = minRegionX; currRegionX <= maxRegionX; ++currRegionX) {
                final ChunkSlicesRegion region = this.getRegion(currRegionX, currRegionZ);
                if (region != null) {
                    final int minX = (currRegionX == minRegionX) ? (minChunkX & 0x1F) : 0;
                    final int maxX = (currRegionX == maxRegionX) ? (maxChunkX & 0x1F) : 31;
                    for (int currZ = minZ; currZ <= maxZ; ++currZ) {
                        for (int currX = minX; currX <= maxX; ++currX) {
                            final ChunkEntitySlices chunk = region.get(currX | currZ << 5);
                            if (chunk != null) {
                                if (chunk.status.isOrAfterFull) {
                                    if (chunk.getEntities((Class<? extends Entity>)clazz, except, box, (List<? super Entity>)into, (Predicate<? super Entity>)predicate, maxCount)) {
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void entitySectionLoad(final int chunkX, final int chunkZ, final ChunkEntitySlices slices) {
        this.checkThread(chunkX, chunkZ, "Cannot load in entity section off-main");
        synchronized (this) {
            final ChunkEntitySlices curr = this.getChunk(chunkX, chunkZ);
            if (curr != null) {
                this.removeChunk(chunkX, chunkZ);
                curr.mergeInto(slices);
                this.addChunk(chunkX, chunkZ, slices);
            }
            else {
                this.addChunk(chunkX, chunkZ, slices);
            }
        }
    }
    
    public void entitySectionUnload(final int chunkX, final int chunkZ) {
        this.checkThread(chunkX, chunkZ, "Cannot unload entity section off-main");
        this.removeChunk(chunkX, chunkZ);
    }
    
    public ChunkEntitySlices getChunk(final int chunkX, final int chunkZ) {
        final ChunkSlicesRegion region = this.getRegion(chunkX >> 5, chunkZ >> 5);
        if (region == null) {
            return null;
        }
        return region.get((chunkX & 0x1F) | (chunkZ & 0x1F) << 5);
    }
    
    public ChunkEntitySlices getOrCreateChunk(final int chunkX, final int chunkZ) {
        final ChunkSlicesRegion region = this.getRegion(chunkX >> 5, chunkZ >> 5);
        final ChunkEntitySlices ret;
        if (region == null || (ret = region.get((chunkX & 0x1F) | (chunkZ & 0x1F) << 5)) == null) {
            return this.createEntityChunk(chunkX, chunkZ, true);
        }
        return ret;
    }
    
    public ChunkSlicesRegion getRegion(final int regionX, final int regionZ) {
        final long key = CoordinateUtils.getChunkKey(regionX, regionZ);
        return this.regions.get(key);
    }
    
    protected synchronized void removeChunk(final int chunkX, final int chunkZ) {
        final long key = CoordinateUtils.getChunkKey(chunkX >> 5, chunkZ >> 5);
        final int relIndex = (chunkX & 0x1F) | (chunkZ & 0x1F) << 5;
        final ChunkSlicesRegion region = this.regions.get(key);
        final int remaining = region.remove(relIndex);
        if (remaining == 0) {
            this.regions.remove(key);
        }
    }
    
    public synchronized void addChunk(final int chunkX, final int chunkZ, final ChunkEntitySlices slices) {
        final long key = CoordinateUtils.getChunkKey(chunkX >> 5, chunkZ >> 5);
        final int relIndex = (chunkX & 0x1F) | (chunkZ & 0x1F) << 5;
        ChunkSlicesRegion region = this.regions.get(key);
        if (region != null) {
            region.add(relIndex, slices);
        }
        else {
            region = new ChunkSlicesRegion();
            region.add(relIndex, slices);
            this.regions.put(key, region);
        }
    }
    
    static {
        LOGGER = LoggerFactory.getLogger(EntityLookup.class);
    }
    
    protected static final class ArrayIterable<T> implements Iterable<T>
    {
        private final T[] array;
        private final int off;
        private final int length;
        
        public ArrayIterable(final T[] array, final int off, final int length) {
            this.array = array;
            this.off = off;
            this.length = length;
            if (length > array.length) {
                throw new IllegalArgumentException("Length must be no greater-than the array length");
            }
        }
        
        @Override
        public Iterator<T> iterator() {
            return new ArrayIterator<T>(this.array, this.off, this.length);
        }
        
        protected static final class ArrayIterator<T> implements Iterator<T>
        {
            private final T[] array;
            private int off;
            private final int length;
            
            public ArrayIterator(final T[] array, final int off, final int length) {
                this.array = array;
                this.off = off;
                this.length = length;
            }
            
            @Override
            public boolean hasNext() {
                return this.off < this.length;
            }
            
            @Override
            public T next() {
                if (this.off >= this.length) {
                    throw new NoSuchElementException();
                }
                return this.array[this.off++];
            }
            
            @Override
            public void remove() {
                throw new UnsupportedOperationException();
            }
        }
    }
    
    public static final class ChunkSlicesRegion
    {
        private final ChunkEntitySlices[] slices;
        private int sliceCount;
        
        public ChunkSlicesRegion() {
            this.slices = new ChunkEntitySlices[1024];
        }
        
        public ChunkEntitySlices get(final int index) {
            return this.slices[index];
        }
        
        public int remove(final int index) {
            final ChunkEntitySlices slices = this.slices[index];
            if (slices == null) {
                throw new IllegalStateException();
            }
            this.slices[index] = null;
            return --this.sliceCount;
        }
        
        public void add(final int index, final ChunkEntitySlices slices) {
            final ChunkEntitySlices curr = this.slices[index];
            if (curr != null) {
                throw new IllegalStateException();
            }
            this.slices[index] = slices;
            ++this.sliceCount;
        }
    }
    
    protected final class EntityCallback implements EntityInLevelCallback
    {
        public final Entity entity;
        
        public EntityCallback(final Entity entity) {
            this.entity = entity;
        }
        
        @Override
        public void onMove() {
            final Entity entity = this.entity;
            final Visibility oldVisibility = EntityLookup.getEntityStatus(entity);
            final ChunkEntitySlices newSlices = EntityLookup.this.moveEntity(this.entity);
            if (newSlices == null) {
                return;
            }
            final Visibility newVisibility = EntityLookup.getEntityStatus(entity);
            EntityLookup.this.entityStatusChange(entity, newSlices, oldVisibility, newVisibility, true, false, false);
        }
        
        @Override
        public void onRemove(final Entity.RemovalReason reason) {
            final Entity entity = this.entity;
            EntityLookup.this.checkThread(entity, "Cannot remove entity off-main");
            final Visibility tickingState = EntityLookup.getEntityStatus(entity);
            EntityLookup.this.removeEntity(entity);
            EntityLookup.this.entityStatusChange(entity, null, tickingState, Visibility.HIDDEN, false, false, reason.shouldDestroy());
            EntityLookup.this.removeEntityCallback(entity);
            this.entity.setLevelCallback(NoOpCallback.INSTANCE);
        }
    }
    
    protected static final class NoOpCallback implements EntityInLevelCallback
    {
        public static final NoOpCallback INSTANCE;
        
        @Override
        public void onMove() {
        }
        
        @Override
        public void onRemove(final Entity.RemovalReason reason) {
        }
        
        static {
            INSTANCE = new NoOpCallback();
        }
    }
}

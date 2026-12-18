package ca.spottedleaf.moonrise.patches.chunk_system.level.entity;

import ca.spottedleaf.moonrise.common.PlatformHooks;
import ca.spottedleaf.moonrise.common.list.EntityList;
import ca.spottedleaf.moonrise.patches.chunk_system.level.chunk.ChunkData;
import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.entity.Visibility;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.phys.AABB;
import org.slf4j.Logger;

public final class ChunkEntitySlices {
   private static final Logger LOGGER = LogUtils.getLogger();
   public final int minSection;
   public final int maxSection;
   public final int chunkX;
   public final int chunkZ;
   public final Level world;
   private final ChunkEntitySlices.EntityCollectionBySection allEntities;
   private final ChunkEntitySlices.EntityCollectionBySection hardCollidingEntities;
   public final ChunkEntitySlices.EntityCollectionBySection allProjectileHittableEntities;
   private final Reference2ObjectOpenHashMap<Class<? extends Entity>, ChunkEntitySlices.EntityCollectionBySection> entitiesByClass;
   private final Reference2ObjectOpenHashMap<EntityType<?>, ChunkEntitySlices.EntityCollectionBySection> entitiesByType;
   private final EntityList entities = new EntityList();
   public FullChunkStatus status;
   public final ChunkData chunkData;
   private boolean isTransient;
   private boolean preventStatusUpdates;

   public boolean isTransient() {
      return this.isTransient;
   }

   public void setTransient(boolean value) {
      this.isTransient = value;
   }

   public ChunkEntitySlices(Level world, int chunkX, int chunkZ, FullChunkStatus status, ChunkData chunkData, int minSection, int maxSection) {
      this.minSection = minSection;
      this.maxSection = maxSection;
      this.chunkX = chunkX;
      this.chunkZ = chunkZ;
      this.world = world;
      this.allEntities = new ChunkEntitySlices.EntityCollectionBySection(this);
      this.hardCollidingEntities = new ChunkEntitySlices.EntityCollectionBySection(this);
      this.allProjectileHittableEntities = new ChunkEntitySlices.EntityCollectionBySection(this);
      this.entitiesByClass = new Reference2ObjectOpenHashMap<>();
      this.entitiesByType = new Reference2ObjectOpenHashMap<>();
      this.status = status;
      this.chunkData = chunkData;
   }

   public static List<Entity> readEntities(ServerLevel world, ChunkPos pos, CompoundTag compoundTag) {
      try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(pos), LOGGER)) {
         ValueInput valueinput = TagValueInput.create(scopedCollector, world.registryAccess(), compoundTag);
         return EntityType.loadEntitiesRecursive(valueinput.childrenListOrEmpty("Entities"), world, EntitySpawnReason.LOAD)
            .collect(ImmutableList.toImmutableList());
      }
   }

   public static void copyEntities(CompoundTag from, CompoundTag into) {
      if (from != null) {
         ListTag entitiesFrom = from.getListOrEmpty("Entities");
         if (entitiesFrom != null && !entitiesFrom.isEmpty()) {
            ListTag entitiesInto = into.getListOrEmpty("Entities");
            into.put("Entities", entitiesInto);
            entitiesInto.addAll(0, entitiesFrom);
         }
      }
   }

   public static CompoundTag saveEntityChunk(List<Entity> entities, ChunkPos chunkPos, ServerLevel world) {
      return saveEntityChunk0(entities, chunkPos, world, false);
   }

   public static CompoundTag saveEntityChunk0(List<Entity> entities, ChunkPos chunkPos, ServerLevel world, boolean force) {
      if (!force && entities.isEmpty()) {
         return null;
      }

      ListTag entitiesTag = new ListTag();
      Map<EntityType<?>, Integer> savedEntityCounts = new HashMap<>();

      try (ProblemReporter.ScopedCollector scopedCollector = new ProblemReporter.ScopedCollector(ChunkAccess.problemPath(chunkPos), LOGGER)) {
         for (Entity entity : PlatformHooks.get().modifySavedEntities(world, chunkPos.x, chunkPos.z, entities)) {
            EntityType<?> entityType = entity.getType();
            int saveLimit = world.paperConfig().chunks.entityPerChunkSaveLimit.getOrDefault(entityType, -1);
            if (saveLimit > -1) {
               if (savedEntityCounts.getOrDefault(entityType, 0) >= saveLimit) {
                  continue;
               }

               savedEntityCounts.merge(entityType, 1, Integer::sum);
            }

            TagValueOutput savedEntity = TagValueOutput.createWithContext(scopedCollector.forChild(entity.problemPath()), entity.registryAccess());

            try {
               if (entity.save(savedEntity)) {
                  entitiesTag.add(savedEntity.buildResult());
               }
            } catch (Exception ex) {
               LOGGER.error("Entity type " + entity.getType() + " failed to serialize", ex);
            }
         }
      }

      CompoundTag ret = NbtUtils.addCurrentDataVersion(new CompoundTag());
      ret.put("Entities", entitiesTag);
      ret.store("Position", ChunkPos.CODEC, chunkPos);
      return !force && entitiesTag.isEmpty() ? null : ret;
   }

   public CompoundTag save() {
      int len = this.entities.size();
      if (len == 0) {
         return null;
      }

      Entity[] rawData = this.entities.getRawData();
      List<Entity> collectedEntities = new ArrayList<>(len);

      for (int i = 0; i < len; i++) {
         Entity entity = rawData[i];
         if (entity.shouldBeSaved()) {
            collectedEntities.add(entity);
         }
      }

      return collectedEntities.isEmpty() ? null : saveEntityChunk(collectedEntities, new ChunkPos(this.chunkX, this.chunkZ), (ServerLevel)this.world);
   }

   public boolean unload() {
      int len = this.entities.size();
      Entity[] collectedEntities = Arrays.copyOf(this.entities.getRawData(), len);

      for (int i = 0; i < len; i++) {
         Entity entity = collectedEntities[i];
         if (!entity.isRemoved() && entity.shouldBeSaved()) {
            PlatformHooks.get().unloadEntity(entity);
            if (entity.isVehicle()) {
               for (Entity passenger : entity.getIndirectPassengers()) {
                  PlatformHooks.get().unloadEntity(passenger);
               }
            }
         }
      }

      return this.entities.size() != 0;
   }

   public List<Entity> getAllEntities() {
      int len = this.entities.size();
      if (len == 0) {
         return new ArrayList<>();
      }

      Entity[] rawData = this.entities.getRawData();
      List<Entity> collectedEntities = new ArrayList<>(len);

      for (int i = 0; i < len; i++) {
         collectedEntities.add(rawData[i]);
      }

      return collectedEntities;
   }

   public boolean isEmpty() {
      return this.entities.size() == 0;
   }

   public void mergeInto(ChunkEntitySlices slices) {
      Entity[] entities = this.entities.getRawData();
      int i = 0;

      for (int size = Math.min(entities.length, this.entities.size()); i < size; i++) {
         Entity entity = entities[i];
         slices.addEntity(entity, entity.moonrise$getSectionY());
      }
   }

   public boolean startPreventingStatusUpdates() {
      boolean ret = this.preventStatusUpdates;
      this.preventStatusUpdates = true;
      return ret;
   }

   public boolean isPreventingStatusUpdates() {
      return this.preventStatusUpdates;
   }

   public void stopPreventingStatusUpdates(boolean prev) {
      this.preventStatusUpdates = prev;
   }

   public void updateStatus(FullChunkStatus status, EntityLookup lookup) {
      this.status = status;
      Entity[] entities = this.entities.getRawData();
      int i = 0;

      for (int size = this.entities.size(); i < size; i++) {
         Entity entity = entities[i];
         Visibility oldVisibility = EntityLookup.getEntityStatus(entity);
         entity.moonrise$setChunkStatus(status);
         Visibility newVisibility = EntityLookup.getEntityStatus(entity);
         lookup.entityStatusChange(entity, this, oldVisibility, newVisibility, false, false, false);
      }
   }

   public boolean addEntity(Entity entity, int chunkSection) {
      if (!this.entities.add(entity)) {
         return false;
      }

      entity.moonrise$setChunkStatus(this.status);
      entity.moonrise$setChunkData(this.chunkData);
      int sectionIndex = chunkSection - this.minSection;
      this.allEntities.addEntity(entity, sectionIndex);
      if (entity.hittableByProjectile) {
         this.allProjectileHittableEntities.addEntity(entity, sectionIndex);
      }

      if (entity.moonrise$isHardColliding()) {
         this.hardCollidingEntities.addEntity(entity, sectionIndex);
      }

      Iterator<Reference2ObjectMap.Entry<Class<? extends Entity>, ChunkEntitySlices.EntityCollectionBySection>> iterator = this.entitiesByClass
         .reference2ObjectEntrySet()
         .fastIterator();

      while (iterator.hasNext()) {
         Reference2ObjectMap.Entry<Class<? extends Entity>, ChunkEntitySlices.EntityCollectionBySection> entry = iterator.next();
         if (entry.getKey().isInstance(entity)) {
            entry.getValue().addEntity(entity, sectionIndex);
         }
      }

      ChunkEntitySlices.EntityCollectionBySection byType = this.entitiesByType.get(entity.getType());
      if (byType != null) {
         byType.addEntity(entity, sectionIndex);
      } else {
         ChunkEntitySlices.EntityCollectionBySection var7;
         this.entitiesByType.put(entity.getType(), var7 = new ChunkEntitySlices.EntityCollectionBySection(this));
         var7.addEntity(entity, sectionIndex);
      }

      return true;
   }

   public boolean removeEntity(Entity entity, int chunkSection) {
      if (!this.entities.remove(entity)) {
         return false;
      }

      entity.moonrise$setChunkStatus(null);
      entity.moonrise$setChunkData(null);
      int sectionIndex = chunkSection - this.minSection;
      this.allEntities.removeEntity(entity, sectionIndex);
      if (entity.hittableByProjectile) {
         this.allProjectileHittableEntities.removeEntity(entity, sectionIndex);
      }

      if (entity.moonrise$isHardColliding()) {
         this.hardCollidingEntities.removeEntity(entity, sectionIndex);
      }

      Iterator<Reference2ObjectMap.Entry<Class<? extends Entity>, ChunkEntitySlices.EntityCollectionBySection>> iterator = this.entitiesByClass
         .reference2ObjectEntrySet()
         .fastIterator();

      while (iterator.hasNext()) {
         Reference2ObjectMap.Entry<Class<? extends Entity>, ChunkEntitySlices.EntityCollectionBySection> entry = iterator.next();
         if (entry.getKey().isInstance(entity)) {
            entry.getValue().removeEntity(entity, sectionIndex);
         }
      }

      ChunkEntitySlices.EntityCollectionBySection byType = this.entitiesByType.get(entity.getType());
      byType.removeEntity(entity, sectionIndex);
      return true;
   }

   public void getHardCollidingEntities(Entity except, AABB box, List<Entity> into, Predicate<? super Entity> predicate) {
      this.hardCollidingEntities.getEntities(except, box, into, predicate);
   }

   public void getEntities(Entity except, AABB box, List<Entity> into, Predicate<? super Entity> predicate) {
      this.allEntities.getEntities(except, box, into, predicate);
   }

   public boolean getEntities(Entity except, AABB box, List<Entity> into, Predicate<? super Entity> predicate, int maxCount) {
      return this.allEntities.getEntitiesLimited(except, box, into, predicate, maxCount);
   }

   public <T extends Entity> void getEntities(EntityType<?> type, AABB box, List<? super T> into, Predicate<? super T> predicate) {
      ChunkEntitySlices.EntityCollectionBySection byType = this.entitiesByType.get(type);
      if (byType != null) {
         byType.getEntities((Entity)null, box, into, predicate);
      }
   }

   public <T extends Entity> boolean getEntities(EntityType<?> type, AABB box, List<? super T> into, Predicate<? super T> predicate, int maxCount) {
      ChunkEntitySlices.EntityCollectionBySection byType = this.entitiesByType.get(type);
      return byType != null ? byType.getEntitiesLimited((Entity)null, box, into, predicate, maxCount) : false;
   }

   protected ChunkEntitySlices.EntityCollectionBySection initClass(Class<? extends Entity> clazz) {
      ChunkEntitySlices.EntityCollectionBySection ret = new ChunkEntitySlices.EntityCollectionBySection(this);

      for (int sectionIndex = 0; sectionIndex < this.allEntities.entitiesBySection.length; sectionIndex++) {
         ChunkEntitySlices.BasicEntityList<Entity> sectionEntities = this.allEntities.entitiesBySection[sectionIndex];
         if (sectionEntities != null) {
            Entity[] storage = sectionEntities.storage;
            int i = 0;

            for (int len = Math.min(storage.length, sectionEntities.size()); i < len; i++) {
               Entity entity = storage[i];
               if (clazz.isInstance(entity)) {
                  ret.addEntity(entity, sectionIndex);
               }
            }
         }
      }

      return ret;
   }

   public <T extends Entity> void getEntities(Class<? extends T> clazz, Entity except, AABB box, List<? super T> into, Predicate<? super T> predicate) {
      ChunkEntitySlices.EntityCollectionBySection collection = this.entitiesByClass.get(clazz);
      if (collection != null) {
         collection.getEntities(except, box, into, predicate);
      } else {
         this.entitiesByClass.put(clazz, collection = this.initClass(clazz));
         collection.getEntities(except, box, into, predicate);
      }
   }

   public <T extends Entity> boolean getEntities(
      Class<? extends T> clazz, Entity except, AABB box, List<? super T> into, Predicate<? super T> predicate, int maxCount
   ) {
      ChunkEntitySlices.EntityCollectionBySection collection = this.entitiesByClass.get(clazz);
      if (collection != null) {
         return collection.getEntitiesLimited(except, box, into, predicate, maxCount);
      }

      this.entitiesByClass.put(clazz, collection = this.initClass(clazz));
      return collection.getEntitiesLimited(except, box, into, predicate, maxCount);
   }

   private static final class BasicEntityList<E extends Entity> {
      private static final Entity[] EMPTY = new Entity[0];
      private static final int DEFAULT_CAPACITY = 4;
      private E[] storage;
      private int size;
      private Int2IntOpenHashMap entityToIndex = null;

      private void setupIndexMap() {
         this.entityToIndex = new Int2IntOpenHashMap(2, 0.8F);
         this.entityToIndex.defaultReturnValue(Integer.MIN_VALUE);
      }

      public BasicEntityList() {
         this(0);
      }

      public BasicEntityList(int cap) {
         this.storage = (E[])(cap <= 0 ? EMPTY : new Entity[cap]);
      }

      public boolean isEmpty() {
         return this.size == 0;
      }

      public int size() {
         return this.size;
      }

      private void resize() {
         if (this.storage == EMPTY) {
            this.storage = (E[])(new Entity[4]);
            this.setupIndexMap();
         } else {
            this.storage = Arrays.copyOf(this.storage, this.storage.length * 2);
         }
      }

      public void add(E entity) {
         int idx = this.size++;
         if (idx >= this.storage.length) {
            this.resize();
            this.storage[idx] = entity;
         } else {
            this.storage[idx] = entity;
         }

         this.entityToIndex.put(entity.getId(), idx);
      }

      public int indexOf(E entity) {
         E[] storage = this.storage;
         int i = 0;

         for (int len = Math.min(this.storage.length, this.size); i < len; i++) {
            if (storage[i] == entity) {
               return i;
            }
         }

         return -1;
      }

      public boolean remove(E entity) {
         if (this.entityToIndex == null) {
            return false;
         }

         int index = this.entityToIndex.remove(entity.getId());
         if (index == Integer.MIN_VALUE) {
            return false;
         }

         int endIndex = --this.size;
         if (index != endIndex) {
            E end = this.storage[endIndex];
            this.storage[index] = end;
            this.entityToIndex.put(end.getId(), index);
         }

         this.storage[endIndex] = null;
         return true;
      }

      public boolean has(E entity) {
         return this.entityToIndex != null && this.entityToIndex.containsKey(entity.getId());
      }
   }

   public static final class EntityCollectionBySection {
      private final ChunkEntitySlices slices;
      private final ChunkEntitySlices.BasicEntityList<Entity>[] entitiesBySection;
      private int count;

      public EntityCollectionBySection(ChunkEntitySlices slices) {
         this.slices = slices;
         int sectionCount = slices.maxSection - slices.minSection + 1;
         this.entitiesBySection = new ChunkEntitySlices.BasicEntityList[sectionCount];
      }

      public void addEntity(Entity entity, int sectionIndex) {
         ChunkEntitySlices.BasicEntityList<Entity> list = this.entitiesBySection[sectionIndex];
         if (list == null || !list.has(entity)) {
            if (list == null) {
               this.entitiesBySection[sectionIndex] = list = new ChunkEntitySlices.BasicEntityList<>();
            }

            list.add(entity);
            this.count++;
         }
      }

      public void removeEntity(Entity entity, int sectionIndex) {
         ChunkEntitySlices.BasicEntityList<Entity> list = this.entitiesBySection[sectionIndex];
         if (list != null && list.remove(entity)) {
            this.count--;
            if (list.isEmpty()) {
               this.entitiesBySection[sectionIndex] = null;
            }
         }
      }

      public void getEntities(Entity except, AABB box, List<Entity> into, Predicate<? super Entity> predicate) {
         if (this.count != 0) {
            int minSection = this.slices.minSection;
            int maxSection = this.slices.maxSection;
            double boxMinX = box.minX;
            double boxMinY = box.minY;
            double boxMinZ = box.minZ;
            double boxMaxX = box.maxX;
            double boxMaxY = box.maxY;
            double boxMaxZ = box.maxZ;
            int min = Mth.clamp(Mth.floor(boxMinY - 2.0) >> 4, minSection, maxSection);
            int max = Mth.clamp(Mth.floor(boxMaxY + 2.0) >> 4, minSection, maxSection);
            ChunkEntitySlices.BasicEntityList<Entity>[] entitiesBySection = this.entitiesBySection;

            for (int section = min; section <= max; section++) {
               ChunkEntitySlices.BasicEntityList<Entity> list = entitiesBySection[section - minSection];
               if (list != null) {
                  Entity[] storage = list.storage;
                  int i = 0;

                  for (int len = Math.min(storage.length, list.size()); i < len; i++) {
                     Entity entity = storage[i];
                     if (entity != null && entity != except) {
                        AABB entityBB = entity.getBoundingBox();
                        if (!(entityBB.maxX <= boxMinX)
                           && !(entityBB.minX >= boxMaxX)
                           && !(entityBB.maxY <= boxMinY)
                           && !(entityBB.minY >= boxMaxY)
                           && !(entityBB.maxZ <= boxMinZ)
                           && !(entityBB.minZ >= boxMaxZ)
                           && (predicate == null || predicate.test(entity))) {
                           into.add(entity);
                        }
                     }
                  }
               }
            }
         }
      }

      public boolean getEntitiesLimited(Entity except, AABB box, List<Entity> into, Predicate<? super Entity> predicate, int maxCount) {
         if (this.count == 0) {
            return false;
         }

         int minSection = this.slices.minSection;
         int maxSection = this.slices.maxSection;
         double boxMinX = box.minX;
         double boxMinY = box.minY;
         double boxMinZ = box.minZ;
         double boxMaxX = box.maxX;
         double boxMaxY = box.maxY;
         double boxMaxZ = box.maxZ;
         int min = Mth.clamp(Mth.floor(boxMinY - 2.0) >> 4, minSection, maxSection);
         int max = Mth.clamp(Mth.floor(boxMaxY + 2.0) >> 4, minSection, maxSection);
         ChunkEntitySlices.BasicEntityList<Entity>[] entitiesBySection = this.entitiesBySection;

         for (int section = min; section <= max; section++) {
            ChunkEntitySlices.BasicEntityList<Entity> list = entitiesBySection[section - minSection];
            if (list != null) {
               Entity[] storage = list.storage;
               int i = 0;

               for (int len = Math.min(storage.length, list.size()); i < len; i++) {
                  Entity entity = storage[i];
                  if (entity != null && entity != except) {
                     AABB entityBB = entity.getBoundingBox();
                     if (!(entityBB.maxX <= boxMinX)
                        && !(entityBB.minX >= boxMaxX)
                        && !(entityBB.maxY <= boxMinY)
                        && !(entityBB.minY >= boxMaxY)
                        && !(entityBB.maxZ <= boxMinZ)
                        && !(entityBB.minZ >= boxMaxZ)
                        && (predicate == null || predicate.test(entity))) {
                        into.add(entity);
                        if (into.size() >= maxCount) {
                           return true;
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

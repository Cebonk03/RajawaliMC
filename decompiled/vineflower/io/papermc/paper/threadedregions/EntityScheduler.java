package io.papermc.paper.threadedregions;

import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.util.TickThread;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import org.bukkit.craftbukkit.entity.CraftEntity;

public final class EntityScheduler {
   public final CraftEntity entity;
   private long tickCount = 0L;
   private static final long RETIRED_TICK_COUNT = -1L;
   private final Object stateLock = new Object();
   private final Long2ObjectOpenHashMap<List<EntityScheduler.ScheduledTask>> oneTimeDelayed = new Long2ObjectOpenHashMap<>();
   private EntityScheduler.EntitySchedulerTickList scheduledList;
   private boolean insideScheduledList;
   private final ArrayDeque<EntityScheduler.ScheduledTask> currentlyExecuting = new ArrayDeque<>();

   public EntityScheduler(CraftEntity entity) {
      this.entity = Objects.requireNonNull(entity);
   }

   private boolean hasTasks() {
      return !this.currentlyExecuting.isEmpty() || !this.oneTimeDelayed.isEmpty();
   }

   public void registerTo(EntityScheduler.EntitySchedulerTickList newTickList) {
      synchronized (this.stateLock) {
         EntityScheduler.EntitySchedulerTickList prevList = this.scheduledList;
         if (prevList != newTickList) {
            this.scheduledList = newTickList;
            if (prevList == null && this.hasTasks()) {
               this.insideScheduledList = true;
            }

            if (this.insideScheduledList) {
               if (prevList != null) {
                  prevList.remove(this);
               }

               if (newTickList != null) {
                  newTickList.add(this);
               } else {
                  this.insideScheduledList = false;
               }
            }
         }
      }
   }

   public boolean isRetired() {
      return this.tickCount == -1L;
   }

   public void retire() {
      synchronized (this.stateLock) {
         if (this.tickCount == -1L) {
            throw new IllegalStateException("Already retired");
         }

         this.tickCount = -1L;
         this.registerTo(null);
      }

      Entity thisEntity = this.entity.getHandleRaw();
      int i = 0;

      for (int len = this.currentlyExecuting.size(); i < len; i++) {
         EntityScheduler.ScheduledTask task = this.currentlyExecuting.pollFirst();
         Consumer<Entity> retireTask = task.retired;
         if (retireTask != null) {
            retireTask.accept(thisEntity);
         }
      }

      for (List<EntityScheduler.ScheduledTask> tasks : this.oneTimeDelayed.values()) {
         int ix = 0;

         for (int len = tasks.size(); ix < len; ix++) {
            EntityScheduler.ScheduledTask task = tasks.get(ix);
            Consumer<Entity> retireTask = task.retired;
            if (retireTask != null) {
               retireTask.accept(thisEntity);
            }
         }
      }
   }

   public boolean schedule(Consumer<? extends Entity> run, Consumer<? extends Entity> retired, long delay) {
      Objects.requireNonNull(run, "Run task may not be null");
      EntityScheduler.ScheduledTask task = new EntityScheduler.ScheduledTask(run, retired);
      synchronized (this.stateLock) {
         if (this.tickCount == -1L) {
            return false;
         }

         this.oneTimeDelayed.computeIfAbsent(this.tickCount + Math.max(1L, delay), keyInMap -> new ArrayList<>()).add(task);
         if (!this.insideScheduledList && this.scheduledList != null) {
            this.scheduledList.add(this);
            this.insideScheduledList = true;
         }

         return true;
      }
   }

   public void executeTick() {
      Entity thisEntity = this.entity.getHandleRaw();
      TickThread.ensureTickThread(thisEntity, "May not tick entity scheduler asynchronously");
      List<EntityScheduler.ScheduledTask> toRun;
      synchronized (this.stateLock) {
         if (this.tickCount == -1L) {
            throw new IllegalStateException("Ticking retired scheduler");
         }

         this.tickCount++;
         if (this.scheduledList != null && !this.hasTasks()) {
            this.scheduledList.remove(this);
            this.insideScheduledList = false;
         }

         if (this.oneTimeDelayed.isEmpty()) {
            toRun = null;
         } else {
            toRun = this.oneTimeDelayed.remove(this.tickCount);
         }
      }

      if (toRun != null) {
         int i = 0;

         for (int len = toRun.size(); i < len; i++) {
            this.currentlyExecuting.addLast(toRun.get(i));
         }
      }

      int i = 0;

      for (int len = this.currentlyExecuting.size(); i < len && TickThread.isTickThreadFor(thisEntity); i++) {
         EntityScheduler.ScheduledTask task = this.currentlyExecuting.pollFirst();
         if (this.tickCount == -1L) {
            break;
         }

         task.run.accept(thisEntity);
      }
   }

   public static final class EntitySchedulerTickList {
      private static final EntityScheduler[] ENTITY_SCHEDULER_ARRAY = new EntityScheduler[0];
      private final ReferenceList<EntityScheduler> entitySchedulers = new ReferenceList<>(ENTITY_SCHEDULER_ARRAY);

      public boolean add(EntityScheduler scheduler) {
         synchronized (this) {
            return this.entitySchedulers.add(scheduler);
         }
      }

      public void remove(EntityScheduler scheduler) {
         synchronized (this) {
            this.entitySchedulers.remove(scheduler);
         }
      }

      public EntityScheduler[] getAllSchedulers() {
         EntityScheduler[] ret = new EntityScheduler[this.entitySchedulers.size()];
         synchronized (this) {
            if (ret.length != this.entitySchedulers.size()) {
               ret = new EntityScheduler[this.entitySchedulers.size()];
            }

            System.arraycopy(this.entitySchedulers.getRawDataUnchecked(), 0, ret, 0, this.entitySchedulers.size());
            return ret;
         }
      }
   }

   private record ScheduledTask(Consumer<? extends Entity> run, Consumer<? extends Entity> retired) {
   }
}

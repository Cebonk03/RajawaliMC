// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.threadedregions;

import ca.spottedleaf.moonrise.common.list.ReferenceList;
import ca.spottedleaf.moonrise.common.util.TickThread;
import java.util.ArrayList;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import java.util.Objects;
import java.util.ArrayDeque;
import java.util.List;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import org.bukkit.craftbukkit.entity.CraftEntity;

public final class EntityScheduler
{
    public final CraftEntity entity;
    private long tickCount;
    private static final long RETIRED_TICK_COUNT = -1L;
    private final Object stateLock;
    private final Long2ObjectOpenHashMap<List<ScheduledTask>> oneTimeDelayed;
    private EntitySchedulerTickList scheduledList;
    private boolean insideScheduledList;
    private final ArrayDeque<ScheduledTask> currentlyExecuting;
    
    public EntityScheduler(final CraftEntity entity) {
        this.tickCount = 0L;
        this.stateLock = new Object();
        this.oneTimeDelayed = new Long2ObjectOpenHashMap<List<ScheduledTask>>();
        this.currentlyExecuting = new ArrayDeque<ScheduledTask>();
        this.entity = Objects.requireNonNull(entity);
    }
    
    private boolean hasTasks() {
        return !this.currentlyExecuting.isEmpty() || !this.oneTimeDelayed.isEmpty();
    }
    
    public void registerTo(final EntitySchedulerTickList newTickList) {
        synchronized (this.stateLock) {
            final EntitySchedulerTickList prevList = this.scheduledList;
            if (prevList == newTickList) {
                return;
            }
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
                }
                else {
                    this.insideScheduledList = false;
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
        final Entity thisEntity = this.entity.getHandleRaw();
        for (int i = 0, len = this.currentlyExecuting.size(); i < len; ++i) {
            final ScheduledTask task = this.currentlyExecuting.pollFirst();
            final Consumer<Entity> retireTask = (Consumer<Entity>)task.retired;
            if (retireTask != null) {
                retireTask.accept(thisEntity);
            }
        }
        for (final List<ScheduledTask> tasks : this.oneTimeDelayed.values()) {
            for (int j = 0, len2 = tasks.size(); j < len2; ++j) {
                final ScheduledTask task2 = tasks.get(j);
                final Consumer<Entity> retireTask2 = (Consumer<Entity>)task2.retired;
                if (retireTask2 != null) {
                    retireTask2.accept(thisEntity);
                }
            }
        }
    }
    
    public boolean schedule(final Consumer<? extends Entity> run, final Consumer<? extends Entity> retired, final long delay) {
        Objects.requireNonNull(run, "Run task may not be null");
        final ScheduledTask task = new ScheduledTask(run, retired);
        synchronized (this.stateLock) {
            if (this.tickCount == -1L) {
                return false;
            }
            this.oneTimeDelayed.computeIfAbsent(this.tickCount + Math.max(1L, delay), keyInMap -> new ArrayList()).add(task);
            if (!this.insideScheduledList && this.scheduledList != null) {
                this.scheduledList.add(this);
                this.insideScheduledList = true;
            }
        }
        return true;
    }
    
    public void executeTick() {
        final Entity thisEntity = this.entity.getHandleRaw();
        TickThread.ensureTickThread(thisEntity, "May not tick entity scheduler asynchronously");
        List<ScheduledTask> toRun;
        synchronized (this.stateLock) {
            if (this.tickCount == -1L) {
                throw new IllegalStateException("Ticking retired scheduler");
            }
            ++this.tickCount;
            if (this.scheduledList != null && !this.hasTasks()) {
                this.scheduledList.remove(this);
                this.insideScheduledList = false;
            }
            if (this.oneTimeDelayed.isEmpty()) {
                toRun = null;
            }
            else {
                toRun = this.oneTimeDelayed.remove(this.tickCount);
            }
        }
        if (toRun != null) {
            for (int i = 0, len = toRun.size(); i < len; ++i) {
                this.currentlyExecuting.addLast(toRun.get(i));
            }
        }
        for (int i = 0, len = this.currentlyExecuting.size(); i < len; ++i) {
            if (!TickThread.isTickThreadFor(thisEntity)) {
                break;
            }
            final ScheduledTask task = this.currentlyExecuting.pollFirst();
            if (this.tickCount == -1L) {
                break;
            }
            task.run.accept((Entity)thisEntity);
        }
    }
    
    record ScheduledTask(Consumer<? extends Entity> run, Consumer<? extends Entity> retired) {}
    
    public static final class EntitySchedulerTickList
    {
        private static final EntityScheduler[] ENTITY_SCHEDULER_ARRAY;
        private final ReferenceList<EntityScheduler> entitySchedulers;
        
        public EntitySchedulerTickList() {
            this.entitySchedulers = new ReferenceList<EntityScheduler>(EntitySchedulerTickList.ENTITY_SCHEDULER_ARRAY);
        }
        
        public boolean add(final EntityScheduler scheduler) {
            synchronized (this) {
                return this.entitySchedulers.add(scheduler);
            }
        }
        
        public void remove(final EntityScheduler scheduler) {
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
        
        static {
            ENTITY_SCHEDULER_ARRAY = new EntityScheduler[0];
        }
    }
}

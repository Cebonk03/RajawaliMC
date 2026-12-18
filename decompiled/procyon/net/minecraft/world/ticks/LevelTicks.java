// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import java.util.LongSummaryStatistics;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.core.Vec3i;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import java.util.Collection;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.PriorityQueue;
import net.minecraft.util.Util;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.function.BiConsumer;
import java.util.Set;
import java.util.List;
import java.util.Queue;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.function.LongPredicate;
import java.util.Comparator;

public class LevelTicks<T> implements LevelTickAccess<T>
{
    private static final Comparator<LevelChunkTicks<?>> CONTAINER_DRAIN_ORDER;
    private final LongPredicate tickCheck;
    private final Long2ObjectMap<LevelChunkTicks<T>> allContainers;
    private final Long2LongMap nextTickForContainer;
    private final Queue<LevelChunkTicks<T>> containersToTick;
    private final Queue<ScheduledTick<T>> toRunThisTick;
    private final List<ScheduledTick<T>> alreadyRunThisTick;
    private final Set<ScheduledTick<?>> toRunThisTickSet;
    private final BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> chunkScheduleUpdater;
    
    public LevelTicks(final LongPredicate tickCheck) {
        this.allContainers = new Long2ObjectOpenHashMap<LevelChunkTicks<T>>();
        this.nextTickForContainer = Util.make(new Long2LongOpenHashMap(), map -> map.defaultReturnValue(Long.MAX_VALUE));
        this.containersToTick = new PriorityQueue<LevelChunkTicks<T>>(LevelTicks.CONTAINER_DRAIN_ORDER);
        this.toRunThisTick = new ArrayDeque<ScheduledTick<T>>();
        this.alreadyRunThisTick = new ArrayList<ScheduledTick<T>>();
        this.toRunThisTickSet = new ObjectOpenCustomHashSet<ScheduledTick<?>>(ScheduledTick.UNIQUE_TICK_HASH);
        this.chunkScheduleUpdater = ((levelChunkTicks, scheduledTick) -> {
            if (scheduledTick.equals(levelChunkTicks.peek())) {
                this.updateContainerScheduling(scheduledTick);
            }
            return;
        });
        this.tickCheck = tickCheck;
    }
    
    public void addContainer(final ChunkPos chunkPos, final LevelChunkTicks<T> chunkTicks) {
        final long packedChunkPos = chunkPos.toLong();
        this.allContainers.put(packedChunkPos, chunkTicks);
        final ScheduledTick<T> scheduledTick = chunkTicks.peek();
        if (scheduledTick != null) {
            this.nextTickForContainer.put(packedChunkPos, scheduledTick.triggerTick());
        }
        chunkTicks.setOnTickAdded(this.chunkScheduleUpdater);
    }
    
    public void removeContainer(final ChunkPos chunkPos) {
        final long packedChunkPos = chunkPos.toLong();
        final LevelChunkTicks<T> levelChunkTicks = this.allContainers.remove(packedChunkPos);
        this.nextTickForContainer.remove(packedChunkPos);
        if (levelChunkTicks != null) {
            levelChunkTicks.setOnTickAdded(null);
        }
    }
    
    @Override
    public void schedule(final ScheduledTick<T> tick) {
        final long packedChunkPos = ChunkPos.asLong(tick.pos());
        final LevelChunkTicks<T> levelChunkTicks = this.allContainers.get(packedChunkPos);
        if (levelChunkTicks == null) {
            Util.logAndPauseIfInIde("Trying to schedule tick in not loaded position " + String.valueOf(tick.pos()));
        }
        else {
            levelChunkTicks.schedule(tick);
        }
    }
    
    public void tick(final long gameTime, final int maxAllowedTicks, final BiConsumer<BlockPos, T> ticker) {
        this.collectTicks(gameTime, maxAllowedTicks, null);
        this.runCollectedTicks(ticker);
        this.cleanupAfterTick();
    }
    
    private void collectTicks(final long gameTime, final int maxAllowedTicks, final ProfilerFiller profiler) {
        this.sortContainersToTick(gameTime);
        this.drainContainers(gameTime, maxAllowedTicks);
        this.rescheduleLeftoverContainers();
    }
    
    private void sortContainersToTick(final long gameTime) {
        final ObjectIterator<Long2LongMap.Entry> objectIterator = Long2LongMaps.fastIterator(this.nextTickForContainer);
        while (objectIterator.hasNext()) {
            final Long2LongMap.Entry entry = objectIterator.next();
            final long longKey = entry.getLongKey();
            final long longValue = entry.getLongValue();
            if (longValue <= gameTime) {
                final LevelChunkTicks<T> levelChunkTicks = this.allContainers.get(longKey);
                if (levelChunkTicks == null) {
                    objectIterator.remove();
                }
                else {
                    final ScheduledTick<T> scheduledTick = levelChunkTicks.peek();
                    if (scheduledTick == null) {
                        objectIterator.remove();
                    }
                    else if (scheduledTick.triggerTick() > gameTime) {
                        entry.setValue(scheduledTick.triggerTick());
                    }
                    else {
                        if (!this.tickCheck.test(longKey)) {
                            continue;
                        }
                        objectIterator.remove();
                        this.containersToTick.add(levelChunkTicks);
                    }
                }
            }
        }
    }
    
    private void drainContainers(final long gameTime, final int maxAllowedTicks) {
        LevelChunkTicks<T> levelChunkTicks;
        while (this.canScheduleMoreTicks(maxAllowedTicks) && (levelChunkTicks = this.containersToTick.poll()) != null) {
            final ScheduledTick<T> scheduledTick = levelChunkTicks.poll();
            this.scheduleForThisTick(scheduledTick);
            this.drainFromCurrentContainer(this.containersToTick, levelChunkTicks, gameTime, maxAllowedTicks);
            final ScheduledTick<T> scheduledTick2 = levelChunkTicks.peek();
            if (scheduledTick2 != null) {
                if (scheduledTick2.triggerTick() <= gameTime && this.canScheduleMoreTicks(maxAllowedTicks)) {
                    this.containersToTick.add(levelChunkTicks);
                }
                else {
                    this.updateContainerScheduling(scheduledTick2);
                }
            }
        }
    }
    
    private void rescheduleLeftoverContainers() {
        for (final LevelChunkTicks<T> levelChunkTicks : this.containersToTick) {
            this.updateContainerScheduling(levelChunkTicks.peek());
        }
    }
    
    private void updateContainerScheduling(final ScheduledTick<T> tick) {
        this.nextTickForContainer.put(ChunkPos.asLong(tick.pos()), tick.triggerTick());
    }
    
    private void drainFromCurrentContainer(final Queue<LevelChunkTicks<T>> containersToTick, final LevelChunkTicks<T> levelChunkTicks, final long gameTime, final int maxAllowedTicks) {
        if (this.canScheduleMoreTicks(maxAllowedTicks)) {
            final LevelChunkTicks<T> levelChunkTicks2 = containersToTick.peek();
            final ScheduledTick<T> scheduledTick = (levelChunkTicks2 != null) ? levelChunkTicks2.peek() : null;
            while (this.canScheduleMoreTicks(maxAllowedTicks)) {
                final ScheduledTick<T> scheduledTick2 = levelChunkTicks.peek();
                if (scheduledTick2 == null || scheduledTick2.triggerTick() > gameTime) {
                    break;
                }
                if (scheduledTick != null && ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(scheduledTick2, scheduledTick) > 0) {
                    break;
                }
                levelChunkTicks.poll();
                this.scheduleForThisTick(scheduledTick2);
            }
        }
    }
    
    private void scheduleForThisTick(final ScheduledTick<T> tick) {
        this.toRunThisTick.add(tick);
    }
    
    private boolean canScheduleMoreTicks(final int maxAllowedTicks) {
        return this.toRunThisTick.size() < maxAllowedTicks;
    }
    
    private void runCollectedTicks(final BiConsumer<BlockPos, T> ticker) {
        while (!this.toRunThisTick.isEmpty()) {
            final ScheduledTick<T> scheduledTick = this.toRunThisTick.poll();
            if (!this.toRunThisTickSet.isEmpty()) {
                this.toRunThisTickSet.remove(scheduledTick);
            }
            this.alreadyRunThisTick.add(scheduledTick);
            ticker.accept(scheduledTick.pos(), scheduledTick.type());
        }
    }
    
    private void cleanupAfterTick() {
        this.toRunThisTick.clear();
        this.containersToTick.clear();
        this.alreadyRunThisTick.clear();
        this.toRunThisTickSet.clear();
    }
    
    @Override
    public boolean hasScheduledTick(final BlockPos pos, final T type) {
        final LevelChunkTicks<T> levelChunkTicks = this.allContainers.get(ChunkPos.asLong(pos));
        return levelChunkTicks != null && levelChunkTicks.hasScheduledTick(pos, type);
    }
    
    @Override
    public boolean willTickThisTick(final BlockPos pos, final T type) {
        this.calculateTickSetIfNeeded();
        return this.toRunThisTickSet.contains(ScheduledTick.probe(type, pos));
    }
    
    private void calculateTickSetIfNeeded() {
        if (this.toRunThisTickSet.isEmpty() && !this.toRunThisTick.isEmpty()) {
            this.toRunThisTickSet.addAll(this.toRunThisTick);
        }
    }
    
    private void forContainersInArea(final BoundingBox area, final PosAndContainerConsumer<T> action) {
        final int sectionPosMinX = SectionPos.posToSectionCoord(area.minX());
        final int sectionPosMinZ = SectionPos.posToSectionCoord(area.minZ());
        final int sectionPosMaxX = SectionPos.posToSectionCoord(area.maxX());
        final int sectionPosMaxZ = SectionPos.posToSectionCoord(area.maxZ());
        for (int i = sectionPosMinX; i <= sectionPosMaxX; ++i) {
            for (int i2 = sectionPosMinZ; i2 <= sectionPosMaxZ; ++i2) {
                final long packedChunkPos = ChunkPos.asLong(i, i2);
                final LevelChunkTicks<T> levelChunkTicks = this.allContainers.get(packedChunkPos);
                if (levelChunkTicks != null) {
                    action.accept(packedChunkPos, levelChunkTicks);
                }
            }
        }
    }
    
    public void clearArea(final BoundingBox area) {
        final Predicate<ScheduledTick<T>> predicate = scheduledTick -> area.isInside(scheduledTick.pos());
        this.forContainersInArea(area, (pos, container) -> {
            final ScheduledTick<T> scheduledTick2 = container.peek();
            container.removeIf(predicate);
            final ScheduledTick<T> scheduledTick3 = container.peek();
            if (scheduledTick3 != scheduledTick2) {
                if (scheduledTick3 != null) {
                    this.updateContainerScheduling(scheduledTick3);
                }
                else {
                    this.nextTickForContainer.remove(pos);
                }
            }
            return;
        });
        this.alreadyRunThisTick.removeIf(predicate);
        this.toRunThisTick.removeIf(predicate);
    }
    
    public void copyArea(final BoundingBox area, final Vec3i offset) {
        this.copyAreaFrom(this, area, offset);
    }
    
    public void copyAreaFrom(final LevelTicks<T> levelTicks, final BoundingBox area, final Vec3i offset) {
        final List<ScheduledTick<T>> list = new ArrayList<ScheduledTick<T>>();
        final Predicate<ScheduledTick<T>> predicate = scheduledTick -> area.isInside(scheduledTick.pos());
        final Stream<Object> filter = levelTicks.alreadyRunThisTick.stream().filter((Predicate<? super Object>)predicate);
        final List<ScheduledTick<T>> obj = list;
        Objects.requireNonNull((ArrayList)obj);
        filter.forEach(obj::add);
        final Stream<Object> filter2 = levelTicks.toRunThisTick.stream().filter((Predicate<? super Object>)predicate);
        final List<ScheduledTick<T>> obj2 = list;
        Objects.requireNonNull((ArrayList)obj2);
        filter2.forEach(obj2::add);
        levelTicks.forContainersInArea(area, (pos, container) -> {
            container.getAll().filter(predicate);
            Objects.requireNonNull(list);
            final Stream stream;
            stream.forEach(list::add);
            return;
        });
        final LongSummaryStatistics longSummaryStatistics = list.stream().mapToLong(ScheduledTick::subTickOrder).summaryStatistics();
        final long min = longSummaryStatistics.getMin();
        final long max = longSummaryStatistics.getMax();
        list.forEach(scheduledTick -> this.schedule(new ScheduledTick<T>(scheduledTick.type(), scheduledTick.pos().offset(offset), scheduledTick.triggerTick(), scheduledTick.priority(), scheduledTick.subTickOrder() - min + max + 1L)));
    }
    
    @Override
    public int count() {
        return this.allContainers.values().stream().mapToInt(TickAccess::count).sum();
    }
    
    static {
        CONTAINER_DRAIN_ORDER = ((levelChunkTicks, levelChunkTicks1) -> ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(levelChunkTicks.peek(), levelChunkTicks1.peek()));
    }
    
    @FunctionalInterface
    interface PosAndContainerConsumer<T>
    {
        void accept(final long p0, final LevelChunkTicks<T> p1);
    }
}

/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongMaps;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.LongSummaryStatistics;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.LongPredicate;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Util;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.LevelTickAccess;
import net.minecraft.world.ticks.ScheduledTick;
import net.minecraft.world.ticks.TickAccess;

public class LevelTicks<T>
implements LevelTickAccess<T> {
    private static final Comparator<LevelChunkTicks<?>> CONTAINER_DRAIN_ORDER = (levelChunkTicks, levelChunkTicks1) -> ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(levelChunkTicks.peek(), levelChunkTicks1.peek());
    private final LongPredicate tickCheck;
    private final Long2ObjectMap<LevelChunkTicks<T>> allContainers = new Long2ObjectOpenHashMap<LevelChunkTicks<T>>();
    private final Long2LongMap nextTickForContainer = Util.make(new Long2LongOpenHashMap(), map -> map.defaultReturnValue(Long.MAX_VALUE));
    private final Queue<LevelChunkTicks<T>> containersToTick = new PriorityQueue(CONTAINER_DRAIN_ORDER);
    private final Queue<ScheduledTick<T>> toRunThisTick = new ArrayDeque<ScheduledTick<T>>();
    private final List<ScheduledTick<T>> alreadyRunThisTick = new ArrayList<ScheduledTick<T>>();
    private final Set<ScheduledTick<?>> toRunThisTickSet = new ObjectOpenCustomHashSet(ScheduledTick.UNIQUE_TICK_HASH);
    private final BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> chunkScheduleUpdater = (levelChunkTicks, scheduledTick) -> {
        if (scheduledTick.equals(levelChunkTicks.peek())) {
            this.updateContainerScheduling((ScheduledTick<T>)scheduledTick);
        }
    };
    private static transient /* synthetic */ String OlNYUUcOas = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LevelTicks(LongPredicate tickCheck) {
        this.tickCheck = tickCheck;
    }

    public void addContainer(ChunkPos chunkPos, LevelChunkTicks<T> chunkTicks) {
        long packedChunkPos = chunkPos.toLong();
        this.allContainers.put(packedChunkPos, chunkTicks);
        ScheduledTick<T> scheduledTick = chunkTicks.peek();
        if (scheduledTick != null) {
            this.nextTickForContainer.put(packedChunkPos, scheduledTick.triggerTick());
        }
        chunkTicks.setOnTickAdded(this.chunkScheduleUpdater);
    }

    public void removeContainer(ChunkPos chunkPos) {
        long packedChunkPos = chunkPos.toLong();
        LevelChunkTicks levelChunkTicks = (LevelChunkTicks)this.allContainers.remove(packedChunkPos);
        this.nextTickForContainer.remove(packedChunkPos);
        if (levelChunkTicks != null) {
            levelChunkTicks.setOnTickAdded(null);
        }
    }

    @Override
    public void schedule(ScheduledTick<T> tick) {
        long packedChunkPos = ChunkPos.asLong(tick.pos());
        LevelChunkTicks levelChunkTicks = (LevelChunkTicks)this.allContainers.get(packedChunkPos);
        if (levelChunkTicks == null) {
            Util.logAndPauseIfInIde("Trying to schedule tick in not loaded position " + String.valueOf(tick.pos()));
        } else {
            levelChunkTicks.schedule(tick);
        }
    }

    public void tick(long gameTime, int maxAllowedTicks, BiConsumer<BlockPos, T> ticker) {
        this.collectTicks(gameTime, maxAllowedTicks, null);
        this.runCollectedTicks(ticker);
        this.cleanupAfterTick();
    }

    private void collectTicks(long gameTime, int maxAllowedTicks, ProfilerFiller profiler) {
        this.sortContainersToTick(gameTime);
        this.drainContainers(gameTime, maxAllowedTicks);
        this.rescheduleLeftoverContainers();
    }

    private void sortContainersToTick(long gameTime) {
        ObjectIterator<Long2LongMap.Entry> objectIterator = Long2LongMaps.fastIterator(this.nextTickForContainer);
        while (objectIterator.hasNext()) {
            Long2LongMap.Entry entry = (Long2LongMap.Entry)objectIterator.next();
            long longKey = entry.getLongKey();
            long longValue = entry.getLongValue();
            if (longValue > gameTime) continue;
            LevelChunkTicks levelChunkTicks = (LevelChunkTicks)this.allContainers.get(longKey);
            if (levelChunkTicks == null) {
                objectIterator.remove();
                continue;
            }
            ScheduledTick scheduledTick = levelChunkTicks.peek();
            if (scheduledTick == null) {
                objectIterator.remove();
                continue;
            }
            if (scheduledTick.triggerTick() > gameTime) {
                entry.setValue(scheduledTick.triggerTick());
                continue;
            }
            if (!this.tickCheck.test(longKey)) continue;
            objectIterator.remove();
            this.containersToTick.add(levelChunkTicks);
        }
    }

    private void drainContainers(long gameTime, int maxAllowedTicks) {
        LevelChunkTicks<T> levelChunkTicks;
        while (this.canScheduleMoreTicks(maxAllowedTicks) && (levelChunkTicks = this.containersToTick.poll()) != null) {
            ScheduledTick<T> scheduledTick = levelChunkTicks.poll();
            this.scheduleForThisTick(scheduledTick);
            this.drainFromCurrentContainer(this.containersToTick, levelChunkTicks, gameTime, maxAllowedTicks);
            ScheduledTick<T> scheduledTick1 = levelChunkTicks.peek();
            if (scheduledTick1 == null) continue;
            if (scheduledTick1.triggerTick() <= gameTime && this.canScheduleMoreTicks(maxAllowedTicks)) {
                this.containersToTick.add(levelChunkTicks);
                continue;
            }
            this.updateContainerScheduling(scheduledTick1);
        }
    }

    private void rescheduleLeftoverContainers() {
        for (LevelChunkTicks levelChunkTicks : this.containersToTick) {
            this.updateContainerScheduling(levelChunkTicks.peek());
        }
    }

    private void updateContainerScheduling(ScheduledTick<T> tick) {
        this.nextTickForContainer.put(ChunkPos.asLong(tick.pos()), tick.triggerTick());
    }

    private void drainFromCurrentContainer(Queue<LevelChunkTicks<T>> containersToTick, LevelChunkTicks<T> levelChunkTicks, long gameTime, int maxAllowedTicks) {
        if (this.canScheduleMoreTicks(maxAllowedTicks)) {
            ScheduledTick<T> scheduledTick1;
            ScheduledTick<T> scheduledTick;
            LevelChunkTicks<T> levelChunkTicks1 = containersToTick.peek();
            ScheduledTick<T> scheduledTick2 = scheduledTick = levelChunkTicks1 != null ? levelChunkTicks1.peek() : null;
            while (this.canScheduleMoreTicks(maxAllowedTicks) && (scheduledTick1 = levelChunkTicks.peek()) != null && scheduledTick1.triggerTick() <= gameTime && (scheduledTick == null || ScheduledTick.INTRA_TICK_DRAIN_ORDER.compare(scheduledTick1, scheduledTick) <= 0)) {
                levelChunkTicks.poll();
                this.scheduleForThisTick(scheduledTick1);
            }
        }
    }

    private void scheduleForThisTick(ScheduledTick<T> tick) {
        this.toRunThisTick.add(tick);
    }

    private boolean canScheduleMoreTicks(int maxAllowedTicks) {
        return this.toRunThisTick.size() < maxAllowedTicks;
    }

    private void runCollectedTicks(BiConsumer<BlockPos, T> ticker) {
        while (!this.toRunThisTick.isEmpty()) {
            ScheduledTick<T> scheduledTick = this.toRunThisTick.poll();
            if (!this.toRunThisTickSet.isEmpty()) {
                this.toRunThisTickSet.remove(scheduledTick);
            }
            this.alreadyRunThisTick.add(scheduledTick);
            ticker.accept(scheduledTick.pos(), (BlockPos)scheduledTick.type());
        }
    }

    private void cleanupAfterTick() {
        this.toRunThisTick.clear();
        this.containersToTick.clear();
        this.alreadyRunThisTick.clear();
        this.toRunThisTickSet.clear();
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, T type) {
        LevelChunkTicks levelChunkTicks = (LevelChunkTicks)this.allContainers.get(ChunkPos.asLong(pos));
        return levelChunkTicks != null && levelChunkTicks.hasScheduledTick(pos, type);
    }

    @Override
    public boolean willTickThisTick(BlockPos pos, T type) {
        this.calculateTickSetIfNeeded();
        return this.toRunThisTickSet.contains(ScheduledTick.probe(type, pos));
    }

    private void calculateTickSetIfNeeded() {
        if (this.toRunThisTickSet.isEmpty() && !this.toRunThisTick.isEmpty()) {
            this.toRunThisTickSet.addAll(this.toRunThisTick);
        }
    }

    private void forContainersInArea(BoundingBox area, PosAndContainerConsumer<T> action) {
        int sectionPosMinX = SectionPos.posToSectionCoord(area.minX());
        int sectionPosMinZ = SectionPos.posToSectionCoord(area.minZ());
        int sectionPosMaxX = SectionPos.posToSectionCoord(area.maxX());
        int sectionPosMaxZ = SectionPos.posToSectionCoord(area.maxZ());
        for (int i = sectionPosMinX; i <= sectionPosMaxX; ++i) {
            for (int i1 = sectionPosMinZ; i1 <= sectionPosMaxZ; ++i1) {
                long packedChunkPos = ChunkPos.asLong(i, i1);
                LevelChunkTicks levelChunkTicks = (LevelChunkTicks)this.allContainers.get(packedChunkPos);
                if (levelChunkTicks == null) continue;
                action.accept(packedChunkPos, levelChunkTicks);
            }
        }
    }

    public void clearArea(BoundingBox area) {
        Predicate<ScheduledTick> predicate = scheduledTick -> area.isInside(scheduledTick.pos());
        this.forContainersInArea(area, (pos, container) -> {
            ScheduledTick scheduledTick = container.peek();
            container.removeIf(predicate);
            ScheduledTick scheduledTick1 = container.peek();
            if (scheduledTick1 != scheduledTick) {
                if (scheduledTick1 != null) {
                    this.updateContainerScheduling(scheduledTick1);
                } else {
                    this.nextTickForContainer.remove(pos);
                }
            }
        });
        this.alreadyRunThisTick.removeIf(predicate);
        this.toRunThisTick.removeIf(predicate);
    }

    public void copyArea(BoundingBox area, Vec3i offset) {
        this.copyAreaFrom(this, area, offset);
    }

    public void copyAreaFrom(LevelTicks<T> levelTicks, BoundingBox area, Vec3i offset) {
        ArrayList list = new ArrayList();
        Predicate<ScheduledTick> predicate = scheduledTick -> area.isInside(scheduledTick.pos());
        levelTicks.alreadyRunThisTick.stream().filter(predicate).forEach(list::add);
        levelTicks.toRunThisTick.stream().filter(predicate).forEach(list::add);
        levelTicks.forContainersInArea(area, (pos, container) -> container.getAll().filter(predicate).forEach(list::add));
        LongSummaryStatistics longSummaryStatistics = list.stream().mapToLong(ScheduledTick::subTickOrder).summaryStatistics();
        long min = longSummaryStatistics.getMin();
        long max = longSummaryStatistics.getMax();
        list.forEach(scheduledTick -> this.schedule(new ScheduledTick(scheduledTick.type(), scheduledTick.pos().offset(offset), scheduledTick.triggerTick(), scheduledTick.priority(), scheduledTick.subTickOrder() - min + max + 1L)));
    }

    @Override
    public int count() {
        return this.allContainers.values().stream().mapToInt(TickAccess::count).sum();
    }

    @FunctionalInterface
    static interface PosAndContainerConsumer<T> {
        public void accept(long var1, LevelChunkTicks<T> var3);
    }
}


// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import java.util.Collection;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import java.util.Iterator;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.function.BiConsumer;
import java.util.Set;
import java.util.List;
import java.util.Queue;
import ca.spottedleaf.moonrise.patches.chunk_system.ticks.ChunkSystemLevelChunkTicks;

public class LevelChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T>, ChunkSystemLevelChunkTicks
{
    private final Queue<ScheduledTick<T>> tickQueue;
    private List<SavedTick<T>> pendingTicks;
    private final Set<ScheduledTick<?>> ticksPerPosition;
    private BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> onTickAdded;
    private boolean dirty;
    private long lastSaved;
    
    @Override
    public final boolean moonrise$isDirty(final long tick) {
        return this.dirty || (!this.tickQueue.isEmpty() && tick != this.lastSaved);
    }
    
    @Override
    public final void moonrise$clearDirty() {
        this.dirty = false;
    }
    
    public LevelChunkTicks() {
        this.tickQueue = new PriorityQueue<ScheduledTick<T>>(ScheduledTick.DRAIN_ORDER);
        this.ticksPerPosition = new ObjectOpenCustomHashSet<ScheduledTick<?>>(ScheduledTick.UNIQUE_TICK_HASH);
        this.lastSaved = Long.MIN_VALUE;
    }
    
    public LevelChunkTicks(final List<SavedTick<T>> pendingTicks) {
        this.tickQueue = new PriorityQueue<ScheduledTick<T>>(ScheduledTick.DRAIN_ORDER);
        this.ticksPerPosition = new ObjectOpenCustomHashSet<ScheduledTick<?>>(ScheduledTick.UNIQUE_TICK_HASH);
        this.lastSaved = Long.MIN_VALUE;
        this.pendingTicks = pendingTicks;
        for (final SavedTick<T> savedTick : pendingTicks) {
            this.ticksPerPosition.add(ScheduledTick.probe((Object)savedTick.type(), savedTick.pos()));
        }
    }
    
    public void setOnTickAdded(final BiConsumer<LevelChunkTicks<T>, ScheduledTick<T>> onTickAdded) {
        this.onTickAdded = onTickAdded;
    }
    
    public ScheduledTick<T> peek() {
        return this.tickQueue.peek();
    }
    
    public ScheduledTick<T> poll() {
        final ScheduledTick<T> scheduledTick = this.tickQueue.poll();
        if (scheduledTick != null) {
            this.ticksPerPosition.remove(scheduledTick);
            this.dirty = true;
        }
        return scheduledTick;
    }
    
    @Override
    public void schedule(final ScheduledTick<T> tick) {
        if (this.ticksPerPosition.add(tick)) {
            this.scheduleUnchecked(tick);
            this.dirty = true;
        }
    }
    
    private void scheduleUnchecked(final ScheduledTick<T> tick) {
        this.tickQueue.add(tick);
        if (this.onTickAdded != null) {
            this.onTickAdded.accept(this, tick);
        }
    }
    
    @Override
    public boolean hasScheduledTick(final BlockPos pos, final T type) {
        return this.ticksPerPosition.contains(ScheduledTick.probe(type, pos));
    }
    
    public void removeIf(final Predicate<ScheduledTick<T>> predicate) {
        final Iterator<ScheduledTick<T>> iterator = this.tickQueue.iterator();
        while (iterator.hasNext()) {
            final ScheduledTick<T> scheduledTick = iterator.next();
            if (predicate.test(scheduledTick)) {
                iterator.remove();
                this.dirty = true;
                this.ticksPerPosition.remove(scheduledTick);
            }
        }
    }
    
    public Stream<ScheduledTick<T>> getAll() {
        return this.tickQueue.stream();
    }
    
    @Override
    public int count() {
        return this.tickQueue.size() + ((this.pendingTicks != null) ? this.pendingTicks.size() : 0);
    }
    
    @Override
    public List<SavedTick<T>> pack(final long gameTime) {
        this.lastSaved = gameTime;
        final List<SavedTick<T>> list = new ArrayList<SavedTick<T>>(this.tickQueue.size());
        if (this.pendingTicks != null) {
            list.addAll(this.pendingTicks);
        }
        for (final ScheduledTick<T> scheduledTick : this.tickQueue) {
            list.add(scheduledTick.toSavedTick(gameTime));
        }
        return list;
    }
    
    public void unpack(final long gameTime) {
        if (this.pendingTicks != null) {
            this.lastSaved = gameTime;
            int i = -this.pendingTicks.size();
            for (final SavedTick<T> savedTick : this.pendingTicks) {
                this.scheduleUnchecked(savedTick.unpack(gameTime, i++));
            }
        }
        this.pendingTicks = null;
    }
}

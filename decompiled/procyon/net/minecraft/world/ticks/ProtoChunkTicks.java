// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import java.util.function.Consumer;
import java.util.Objects;
import java.util.Collection;
import net.minecraft.core.BlockPos;
import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import com.google.common.collect.Lists;
import java.util.Set;
import java.util.List;

public class ProtoChunkTicks<T> implements SerializableTickContainer<T>, TickContainerAccess<T>
{
    private final List<SavedTick<T>> ticks;
    private final Set<SavedTick<?>> ticksPerPosition;
    
    public ProtoChunkTicks() {
        this.ticks = (List<SavedTick<T>>)Lists.newArrayList();
        this.ticksPerPosition = new ObjectOpenCustomHashSet<SavedTick<?>>(SavedTick.UNIQUE_TICK_HASH);
    }
    
    @Override
    public void schedule(final ScheduledTick<T> tick) {
        final SavedTick<T> savedTick = new SavedTick<T>(tick.type(), tick.pos(), 0, tick.priority());
        this.schedule(savedTick);
    }
    
    private void schedule(final SavedTick<T> tick) {
        if (this.ticksPerPosition.add(tick)) {
            this.ticks.add(tick);
        }
    }
    
    @Override
    public boolean hasScheduledTick(final BlockPos pos, final T type) {
        return this.ticksPerPosition.contains(SavedTick.probe(type, pos));
    }
    
    @Override
    public int count() {
        return this.ticks.size();
    }
    
    @Override
    public List<SavedTick<T>> pack(final long gameTime) {
        return this.ticks;
    }
    
    public List<SavedTick<T>> scheduledTicks() {
        return List.copyOf((Collection<? extends SavedTick<T>>)this.ticks);
    }
    
    public static <T> ProtoChunkTicks<T> load(final List<SavedTick<T>> ticks) {
        final ProtoChunkTicks obj;
        final ProtoChunkTicks<T> protoChunkTicks = (ProtoChunkTicks<T>)(obj = new ProtoChunkTicks());
        Objects.requireNonNull(obj);
        ticks.forEach(obj::schedule);
        return protoChunkTicks;
    }
}

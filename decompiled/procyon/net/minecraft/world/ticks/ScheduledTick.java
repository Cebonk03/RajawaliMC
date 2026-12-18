// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.ticks;

import it.unimi.dsi.fastutil.Hash;
import java.util.Comparator;
import net.minecraft.core.BlockPos;

record ScheduledTick<T>(T type, BlockPos pos, long triggerTick, TickPriority priority, long subTickOrder) {
    public static final Comparator<ScheduledTick<?>> DRAIN_ORDER;
    public static final Comparator<ScheduledTick<?>> INTRA_TICK_DRAIN_ORDER;
    public static final Hash.Strategy<ScheduledTick<?>> UNIQUE_TICK_HASH;
    
    public ScheduledTick(final T type, final BlockPos pos, final long triggerTick, final long subTickOrder) {
        this(type, pos, triggerTick, TickPriority.NORMAL, subTickOrder);
    }
    
    public ScheduledTick {
        pos = pos.immutable();
    }
    
    public static <T> ScheduledTick<T> probe(final T type, final BlockPos pos) {
        return new ScheduledTick<T>(type, pos, 0L, TickPriority.NORMAL, 0L);
    }
    
    public SavedTick<T> toSavedTick(final long gameTime) {
        return new SavedTick<T>(this.type, this.pos, (int)(this.triggerTick - gameTime), this.priority);
    }
    
    static {
        DRAIN_ORDER = ((scheduledTick, scheduledTick1) -> {
            final int i = Long.compare(scheduledTick.triggerTick, scheduledTick1.triggerTick);
            if (i != 0) {
                return i;
            }
            else {
                final int j = scheduledTick.priority.compareTo(scheduledTick1.priority);
                return (j != 0) ? j : Long.compare(scheduledTick.subTickOrder, scheduledTick1.subTickOrder);
            }
        });
        INTRA_TICK_DRAIN_ORDER = ((scheduledTick, scheduledTick1) -> {
            final int k = scheduledTick.priority.compareTo(scheduledTick1.priority);
            return (k != 0) ? k : Long.compare(scheduledTick.subTickOrder, scheduledTick1.subTickOrder);
        });
        UNIQUE_TICK_HASH = new Hash.Strategy<ScheduledTick<?>>() {
            @Override
            public int hashCode(final ScheduledTick<?> scheduledTick) {
                return 31 * scheduledTick.pos().hashCode() + scheduledTick.type().hashCode();
            }
            
            @Override
            public boolean equals(final ScheduledTick<?> first, final ScheduledTick<?> second) {
                return first == second || (first != null && second != null && first.type() == second.type() && first.pos().equals(second.pos()));
            }
        };
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.timers;

import com.mojang.logging.LogUtils;
import java.util.function.Function;
import net.minecraft.nbt.ListTag;
import java.util.Collections;
import java.util.Set;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.Objects;
import com.google.common.collect.HashBasedTable;
import java.util.PriorityQueue;
import net.minecraft.nbt.CompoundTag;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import com.mojang.serialization.Dynamic;
import java.util.stream.Stream;
import java.util.Comparator;
import com.google.common.collect.Table;
import com.google.common.primitives.UnsignedLong;
import java.util.Queue;
import org.slf4j.Logger;

public class TimerQueue<T>
{
    private static final Logger LOGGER;
    private static final String CALLBACK_DATA_TAG = "Callback";
    private static final String TIMER_NAME_TAG = "Name";
    private static final String TIMER_TRIGGER_TIME_TAG = "TriggerTime";
    private final TimerCallbacks<T> callbacksRegistry;
    private final Queue<Event<T>> queue;
    private UnsignedLong sequentialId;
    private final Table<String, Long, Event<T>> events;
    
    private static <T> Comparator<Event<T>> createComparator() {
        return Comparator.comparingLong(event -> event.triggerTime).thenComparing(event -> event.sequentialId);
    }
    
    public TimerQueue(final TimerCallbacks<T> callbacksRegistry, final Stream<? extends Dynamic<?>> scheduledEventsDynamic) {
        this(callbacksRegistry);
        this.queue.clear();
        this.events.clear();
        this.sequentialId = UnsignedLong.ZERO;
        scheduledEventsDynamic.forEach(scheduledEventDynamic -> {
            final Tag tag = scheduledEventDynamic.convert(NbtOps.INSTANCE).getValue();
            if (tag instanceof final CompoundTag compoundTag) {
                this.loadEvent(compoundTag);
            }
            else {
                TimerQueue.LOGGER.warn("Invalid format of events: {}", tag);
            }
        });
    }
    
    public TimerQueue(final TimerCallbacks<T> callbacksRegistry) {
        this.queue = new PriorityQueue<Event<T>>((Comparator<? super Event<T>>)createComparator());
        this.sequentialId = UnsignedLong.ZERO;
        this.events = (Table<String, Long, Event<T>>)HashBasedTable.create();
        this.callbacksRegistry = callbacksRegistry;
    }
    
    public void tick(final T obj, final long gameTime) {
        while (true) {
            final Event<T> event = this.queue.peek();
            if (event == null || event.triggerTime > gameTime) {
                break;
            }
            this.queue.remove();
            this.events.remove(event.id, gameTime);
            event.callback.handle(obj, this, gameTime);
        }
    }
    
    public void schedule(final String id, final long triggerTime, final TimerCallback<T> callback) {
        if (!this.events.contains(id, triggerTime)) {
            this.sequentialId = this.sequentialId.plus(UnsignedLong.ONE);
            final Event<T> event = new Event<T>(triggerTime, this.sequentialId, id, callback);
            this.events.put(id, triggerTime, event);
            this.queue.add(event);
        }
    }
    
    public int remove(final String eventId) {
        final Collection<Event<T>> values;
        final Collection<Event<T>> collection = values = this.events.row(eventId).values();
        final Queue<Event<T>> queue = this.queue;
        Objects.requireNonNull(queue);
        values.forEach(queue::remove);
        final int size = collection.size();
        collection.clear();
        return size;
    }
    
    public Set<String> getEventsIds() {
        return Collections.unmodifiableSet((Set<? extends String>)this.events.rowKeySet());
    }
    
    private void loadEvent(final CompoundTag tag) {
        final TimerCallback<T> timerCallback = tag.read("Callback", this.callbacksRegistry.codec()).orElse(null);
        if (timerCallback != null) {
            final String stringOr = tag.getStringOr("Name", "");
            final long longOr = tag.getLongOr("TriggerTime", 0L);
            this.schedule(stringOr, longOr, timerCallback);
        }
    }
    
    private CompoundTag storeEvent(final Event<T> event) {
        final CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("Name", event.id);
        compoundTag.putLong("TriggerTime", event.triggerTime);
        compoundTag.store("Callback", this.callbacksRegistry.codec(), event.callback);
        return compoundTag;
    }
    
    public ListTag store() {
        final ListTag listTag = new ListTag();
        final Stream<Object> map = this.queue.stream().sorted((Comparator<? super Object>)createComparator()).map((Function<? super Object, ?>)this::storeEvent);
        final ListTag obj = listTag;
        Objects.requireNonNull(obj);
        map.forEach(obj::add);
        return listTag;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
    
    public static class Event<T>
    {
        public final long triggerTime;
        public final UnsignedLong sequentialId;
        public final String id;
        public final TimerCallback<T> callback;
        
        Event(final long triggerTime, final UnsignedLong sequentialId, final String id, final TimerCallback<T> callback) {
            this.triggerTime = triggerTime;
            this.sequentialId = sequentialId;
            this.id = id;
            this.callback = callback;
        }
    }
}

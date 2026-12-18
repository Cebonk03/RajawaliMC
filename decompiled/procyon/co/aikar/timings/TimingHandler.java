// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.timings;

import java.util.ArrayDeque;
import org.jetbrains.annotations.Nullable;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.bukkit.Bukkit;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import co.aikar.util.LoadingIntMap;
import org.jetbrains.annotations.NotNull;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;

class TimingHandler implements Timing
{
    private static AtomicInteger idPool;
    private static Deque<TimingHandler> TIMING_STACK;
    final int id;
    final TimingIdentifier identifier;
    private final boolean verbose;
    private final Int2ObjectOpenHashMap<TimingData> children;
    final TimingData record;
    private TimingHandler startParent;
    private final TimingHandler groupHandler;
    private long start;
    private int timingDepth;
    private boolean added;
    private boolean timed;
    private boolean enabled;
    
    TimingHandler(@NotNull final TimingIdentifier id) {
        this.id = TimingHandler.idPool.getAndIncrement();
        this.children = new LoadingIntMap<TimingData>(TimingData::new);
        this.start = 0L;
        this.timingDepth = 0;
        this.identifier = id;
        this.verbose = id.name.startsWith("##");
        this.record = new TimingData(this.id);
        this.groupHandler = id.groupHandler;
        TimingIdentifier.getGroup(id.group).handlers.add(this);
        this.checkEnabled();
    }
    
    final void checkEnabled() {
        this.enabled = (Timings.timingsEnabled && (!this.verbose || Timings.verboseEnabled));
    }
    
    void processTick(final boolean violated) {
        if (this.timingDepth != 0 || this.record.getCurTickCount() == 0) {
            this.timingDepth = 0;
            this.start = 0L;
            return;
        }
        this.record.processTick(violated);
        for (final TimingData handler : this.children.values()) {
            handler.processTick(violated);
        }
    }
    
    @NotNull
    @Override
    public Timing startTimingIfSync() {
        this.startTiming();
        return this;
    }
    
    @Override
    public void stopTimingIfSync() {
        this.stopTiming();
    }
    
    @NotNull
    @Override
    public Timing startTiming() {
        if (!this.enabled || !Bukkit.isPrimaryThread()) {
            return this;
        }
        if (++this.timingDepth == 1) {
            this.startParent = TimingHandler.TIMING_STACK.peekLast();
            this.start = System.nanoTime();
        }
        TimingHandler.TIMING_STACK.addLast(this);
        return this;
    }
    
    @Override
    public void stopTiming() {
        if (!this.enabled || this.timingDepth <= 0 || this.start == 0L || !Bukkit.isPrimaryThread()) {
            return;
        }
        this.popTimingStack();
        if (--this.timingDepth == 0) {
            this.addDiff(System.nanoTime() - this.start, this.startParent);
            this.startParent = null;
            this.start = 0L;
        }
    }
    
    private void popTimingStack() {
        TimingHandler last;
        while ((last = TimingHandler.TIMING_STACK.removeLast()) != this) {
            last.timingDepth = 0;
            if ("Minecraft".equalsIgnoreCase(last.identifier.group)) {
                Logger.getGlobal().log(Level.SEVERE, "TIMING_STACK_CORRUPTION - Look above this for any errors and report this to Paper unless it has a plugin in the stack trace (" + String.valueOf(last.identifier) + " did not stopTiming)");
            }
            else {
                Logger.getGlobal().log(Level.SEVERE, "TIMING_STACK_CORRUPTION - Report this to the plugin " + last.identifier.group + " (Look for errors above this in the logs) (" + String.valueOf(last.identifier) + " did not stopTiming)", new Throwable());
            }
            final boolean found = TimingHandler.TIMING_STACK.contains(this);
            if (!found) {
                TimingHandler.TIMING_STACK.addLast(last);
                break;
            }
        }
    }
    
    @Override
    public final void abort() {
    }
    
    void addDiff(final long diff, @Nullable final TimingHandler parent) {
        if (parent != null) {
            parent.children.get(this.id).add(diff);
        }
        this.record.add(diff);
        if (!this.added) {
            this.added = true;
            this.timed = true;
            TimingsManager.HANDLERS.add(this);
        }
        if (this.groupHandler != null) {
            this.groupHandler.addDiff(diff, parent);
            this.groupHandler.children.get(this.id).add(diff);
        }
    }
    
    void reset(final boolean full) {
        this.record.reset();
        if (full) {
            this.timed = false;
        }
        this.start = 0L;
        this.timingDepth = 0;
        this.added = false;
        this.children.clear();
        this.checkEnabled();
    }
    
    @NotNull
    @Override
    public TimingHandler getTimingHandler() {
        return this;
    }
    
    @Override
    public boolean equals(final Object o) {
        return this == o;
    }
    
    @Override
    public int hashCode() {
        return this.id;
    }
    
    @Override
    public void close() {
        this.stopTimingIfSync();
    }
    
    public boolean isSpecial() {
        return this == TimingsManager.FULL_SERVER_TICK || this == TimingsManager.TIMINGS_TICK;
    }
    
    boolean isTimed() {
        return this.timed;
    }
    
    public boolean isEnabled() {
        return this.enabled;
    }
    
    @NotNull
    TimingData[] cloneChildren() {
        final TimingData[] clonedChildren = new TimingData[this.children.size()];
        int i = 0;
        for (final TimingData child : this.children.values()) {
            clonedChildren[i++] = child.clone();
        }
        return clonedChildren;
    }
    
    static {
        TimingHandler.idPool = new AtomicInteger(1);
        TimingHandler.TIMING_STACK = new ArrayDeque<TimingHandler>();
    }
}

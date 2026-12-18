// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import com.mojang.jtracy.Plot;
import java.util.Set;
import com.mojang.logging.LogUtils;
import java.util.stream.Stream;
import net.minecraft.util.profiling.metrics.MetricCategory;
import java.util.function.Supplier;
import com.mojang.jtracy.TracyClient;
import java.util.Optional;
import net.minecraft.SharedConstants;
import java.util.Iterator;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;
import com.mojang.jtracy.Zone;
import java.util.List;
import org.slf4j.Logger;

public class TracyZoneFiller implements ProfilerFiller
{
    private static final Logger LOGGER;
    private static final StackWalker STACK_WALKER;
    private final List<Zone> activeZones;
    private final Map<String, PlotAndValue> plots;
    private final String name;
    
    public TracyZoneFiller() {
        this.activeZones = new ArrayList<Zone>();
        this.plots = new HashMap<String, PlotAndValue>();
        this.name = Thread.currentThread().getName();
    }
    
    @Override
    public void startTick() {
    }
    
    @Override
    public void endTick() {
        for (final PlotAndValue plotAndValue : this.plots.values()) {
            plotAndValue.set(0);
        }
    }
    
    @Override
    public void push(final String name) {
        String string = "";
        String string2 = "";
        int i = 0;
        if (SharedConstants.IS_RUNNING_IN_IDE) {
            final Optional<StackWalker.StackFrame> optional = TracyZoneFiller.STACK_WALKER.walk(stream -> stream.filter(stackFrame1 -> stackFrame1.getDeclaringClass() != TracyZoneFiller.class && stackFrame1.getDeclaringClass() != CombinedProfileFiller.class).findFirst());
            if (optional.isPresent()) {
                final StackWalker.StackFrame stackFrame = optional.get();
                string = stackFrame.getMethodName();
                string2 = stackFrame.getFileName();
                i = stackFrame.getLineNumber();
            }
        }
        final Zone zone = TracyClient.beginZone(name, string, string2, i);
        this.activeZones.add(zone);
    }
    
    @Override
    public void push(final Supplier<String> nameSupplier) {
        this.push(nameSupplier.get());
    }
    
    @Override
    public void pop() {
        if (this.activeZones.isEmpty()) {
            TracyZoneFiller.LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
        }
        else {
            final Zone zone = this.activeZones.removeLast();
            zone.close();
        }
    }
    
    @Override
    public void popPush(final String name) {
        this.pop();
        this.push(name);
    }
    
    @Override
    public void popPush(final Supplier<String> nameSupplier) {
        this.pop();
        this.push(nameSupplier.get());
    }
    
    @Override
    public void markForCharting(final MetricCategory category) {
    }
    
    @Override
    public void incrementCounter(final String counterName, final int increment) {
        this.plots.computeIfAbsent(counterName, string -> new PlotAndValue(this.name + " " + counterName)).add(increment);
    }
    
    @Override
    public void incrementCounter(final Supplier<String> counterNameSupplier, final int increment) {
        this.incrementCounter(counterNameSupplier.get(), increment);
    }
    
    private Zone activeZone() {
        return this.activeZones.getLast();
    }
    
    @Override
    public void addZoneText(final String text) {
        this.activeZone().addText(text);
    }
    
    @Override
    public void addZoneValue(final long value) {
        this.activeZone().addValue(value);
    }
    
    @Override
    public void setZoneColor(final int color) {
        this.activeZone().setColor(color);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        STACK_WALKER = StackWalker.getInstance(Set.of(StackWalker.Option.RETAIN_CLASS_REFERENCE), 5);
    }
    
    static final class PlotAndValue
    {
        private final Plot plot;
        private int value;
        
        PlotAndValue(final String name) {
            this.plot = TracyClient.createPlot(name);
            this.value = 0;
        }
        
        void set(final int value) {
            this.value = value;
            this.plot.setValue((double)value);
        }
        
        void add(final int value) {
            this.set(this.value + value);
        }
    }
}

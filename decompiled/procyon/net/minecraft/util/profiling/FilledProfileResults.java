// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util.profiling;

import it.unimi.dsi.fastutil.objects.Object2LongMaps;
import com.mojang.logging.LogUtils;
import org.apache.commons.lang3.ObjectUtils;
import java.util.Locale;
import net.minecraft.SharedConstants;
import net.minecraft.ReportType;
import java.io.Writer;
import org.apache.commons.io.IOUtils;
import java.nio.file.OpenOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.Path;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.ObjectLongBiConsumer;
import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Collections;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Map;
import java.util.Comparator;
import com.google.common.base.Splitter;
import org.slf4j.Logger;

public class FilledProfileResults implements ProfileResults
{
    private static final Logger LOGGER;
    private static final ProfilerPathEntry EMPTY;
    private static final Splitter SPLITTER;
    private static final Comparator<Map.Entry<String, CounterCollector>> COUNTER_ENTRY_COMPARATOR;
    private final Map<String, ? extends ProfilerPathEntry> entries;
    private final long startTimeNano;
    private final int startTimeTicks;
    private final long endTimeNano;
    private final int endTimeTicks;
    private final int tickDuration;
    
    public FilledProfileResults(final Map<String, ? extends ProfilerPathEntry> entries, final long startTimeNano, final int startTimeTicks, final long endTimeNano, final int endTimeTicks) {
        this.entries = entries;
        this.startTimeNano = startTimeNano;
        this.startTimeTicks = startTimeTicks;
        this.endTimeNano = endTimeNano;
        this.endTimeTicks = endTimeTicks;
        this.tickDuration = endTimeTicks - startTimeTicks;
    }
    
    private ProfilerPathEntry getEntry(final String key) {
        final ProfilerPathEntry profilerPathEntry = (ProfilerPathEntry)this.entries.get(key);
        return (profilerPathEntry != null) ? profilerPathEntry : FilledProfileResults.EMPTY;
    }
    
    @Override
    public List<ResultField> getTimes(String sectionPath) {
        final String string = sectionPath;
        final ProfilerPathEntry entry = this.getEntry("root");
        long duration = entry.getDuration();
        final ProfilerPathEntry entry2 = this.getEntry(sectionPath);
        final long duration2 = entry2.getDuration();
        final long count = entry2.getCount();
        final List<ResultField> list = (List<ResultField>)Lists.newArrayList();
        if (!sectionPath.isEmpty()) {
            sectionPath = sectionPath;
        }
        long l = 0L;
        for (final String string2 : this.entries.keySet()) {
            if (isDirectChild(sectionPath, string2)) {
                l += this.getEntry(string2).getDuration();
            }
        }
        final float f = (float)l;
        if (l < duration2) {
            l = duration2;
        }
        if (duration < l) {
            duration = l;
        }
        for (final String string3 : this.entries.keySet()) {
            if (isDirectChild(sectionPath, string3)) {
                final ProfilerPathEntry entry3 = this.getEntry(string3);
                final long duration3 = entry3.getDuration();
                final double d = duration3 * 100.0 / l;
                final double d2 = duration3 * 100.0 / duration;
                final String sub = string3.substring(sectionPath.length());
                list.add(new ResultField(sub, d, d2, entry3.getCount()));
            }
        }
        if (l > f) {
            list.add(new ResultField("unspecified", (l - f) * 100.0 / l, (l - f) * 100.0 / duration, count));
        }
        Collections.sort(list);
        list.add(0, new ResultField(string, 100.0, l * 100.0 / duration, count));
        return list;
    }
    
    private static boolean isDirectChild(final String sectionPath, final String entry) {
        return entry.length() > sectionPath.length() && entry.startsWith(sectionPath) && entry.indexOf(30, sectionPath.length() + 1) < 0;
    }
    
    private Map<String, CounterCollector> getCounterValues() {
        final Map<String, CounterCollector> map = (Map<String, CounterCollector>)Maps.newTreeMap();
        this.entries.forEach((string, profilerPathEntry) -> {
            final Object2LongMap<String> counters = profilerPathEntry.getCounters();
            if (!counters.isEmpty()) {
                final List<String> parts = FilledProfileResults.SPLITTER.splitToList(string);
                counters.forEach((it.unimi.dsi.fastutil.objects.ObjectLongBiConsumer<? super String>)((string1, l) -> map.computeIfAbsent(string1, string2 -> new CounterCollector()).addValue(parts.iterator(), l)));
            }
            return;
        });
        return map;
    }
    
    @Override
    public long getStartTimeNano() {
        return this.startTimeNano;
    }
    
    @Override
    public int getStartTimeTicks() {
        return this.startTimeTicks;
    }
    
    @Override
    public long getEndTimeNano() {
        return this.endTimeNano;
    }
    
    @Override
    public int getEndTimeTicks() {
        return this.endTimeTicks;
    }
    
    @Override
    public boolean saveResults(final Path path) {
        Writer writer = null;
        boolean var9;
        try {
            Files.createDirectories(path.getParent(), (FileAttribute<?>[])new FileAttribute[0]);
            writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, new OpenOption[0]);
            writer.write(this.getProfilerResults(this.getNanoDuration(), this.getTickDuration()));
            return true;
        }
        catch (final Throwable var8) {
            FilledProfileResults.LOGGER.error("Could not save profiler results to {}", path, var8);
            var9 = false;
        }
        finally {
            IOUtils.closeQuietly(writer);
        }
        return var9;
    }
    
    protected String getProfilerResults(final long timeSpan, final int tickSpan) {
        final StringBuilder stringBuilder = new StringBuilder();
        ReportType.PROFILE.appendHeader(stringBuilder, List.of());
        stringBuilder.append("Version: ").append(SharedConstants.getCurrentVersion().id()).append('\n');
        stringBuilder.append("Time span: ").append(timeSpan / 1000000L).append(" ms\n");
        stringBuilder.append("Tick span: ").append(tickSpan).append(" ticks\n");
        stringBuilder.append("// This is approximately ").append(String.format(Locale.ROOT, "%.2f", tickSpan / (timeSpan / 1.0E9f))).append(" ticks per second. It should be ").append(20).append("""
                                                                                                                                                                                                   ticks per second
                                                                                                                                                                                                  
                                                                                                                                                                                                  """);
        stringBuilder.append("""
                             --- BEGIN PROFILE DUMP ---
                             
                             """);
        this.appendProfilerResults(0, "root", stringBuilder);
        stringBuilder.append("""
                             --- END PROFILE DUMP ---
                             
                             """);
        final Map<String, CounterCollector> counterValues = this.getCounterValues();
        if (!counterValues.isEmpty()) {
            stringBuilder.append("""
                                 --- BEGIN COUNTER DUMP ---
                                 
                                 """);
            this.appendCounters(counterValues, stringBuilder, tickSpan);
            stringBuilder.append("""
                                 --- END COUNTER DUMP ---
                                 
                                 """);
        }
        return stringBuilder.toString();
    }
    
    @Override
    public String getProfilerResults() {
        final StringBuilder stringBuilder = new StringBuilder();
        this.appendProfilerResults(0, "root", stringBuilder);
        return stringBuilder.toString();
    }
    
    private static StringBuilder indentLine(final StringBuilder builder, final int indents) {
        builder.append(String.format(Locale.ROOT, "[%02d] ", indents));
        for (int i = 0; i < indents; ++i) {
            builder.append("|   ");
        }
        return builder;
    }
    
    private void appendProfilerResults(final int depth, final String sectionPath, final StringBuilder builder) {
        final List<ResultField> times = this.getTimes(sectionPath);
        final Object2LongMap<String> counters = ((ProfilerPathEntry)ObjectUtils.firstNonNull((Object[])new ProfilerPathEntry[] { (ProfilerPathEntry)this.entries.get(sectionPath), FilledProfileResults.EMPTY })).getCounters();
        counters.forEach((it.unimi.dsi.fastutil.objects.ObjectLongBiConsumer<? super String>)((string, l) -> indentLine(builder, depth).append('#').append(string).append(' ').append(l).append('/').append(l / this.tickDuration).append('\n')));
        if (times.size() >= 3) {
            for (int i = 1; i < times.size(); ++i) {
                final ResultField resultField = times.get(i);
                indentLine(builder, depth).append(resultField.name).append('(').append(resultField.count).append('/').append(String.format(Locale.ROOT, "%.0f", resultField.count / (float)this.tickDuration)).append(')').append(" - ").append(String.format(Locale.ROOT, "%.2f", resultField.percentage)).append("%/").append(String.format(Locale.ROOT, "%.2f", resultField.globalPercentage)).append("%\n");
                if (!"unspecified".equals(resultField.name)) {
                    try {
                        this.appendProfilerResults(depth + 1, sectionPath + "\u001e" + resultField.name, builder);
                    }
                    catch (final Exception var9) {
                        builder.append("[[ EXCEPTION ").append(var9).append(" ]]");
                    }
                }
            }
        }
    }
    
    private void appendCounterResults(final int indents, final String name, final CounterCollector collector, final int tickSpan, final StringBuilder builder) {
        indentLine(builder, indents).append(name).append(" total:").append(collector.selfValue).append('/').append(collector.totalValue).append(" average: ").append(collector.selfValue / tickSpan).append('/').append(collector.totalValue / tickSpan).append('\n');
        collector.children.entrySet().stream().sorted((Comparator<? super Object>)FilledProfileResults.COUNTER_ENTRY_COMPARATOR).forEach(entry -> this.appendCounterResults(indents + 1, entry.getKey(), entry.getValue(), tickSpan, builder));
    }
    
    private void appendCounters(final Map<String, CounterCollector> counters, final StringBuilder builder, final int tickSpan) {
        counters.forEach((string, counterCollector) -> {
            builder.append("-- Counter: ").append(string).append(" --\n");
            this.appendCounterResults(0, "root", counterCollector.children.get("root"), tickSpan, builder);
            builder.append("\n\n");
        });
    }
    
    @Override
    public int getTickDuration() {
        return this.tickDuration;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        EMPTY = new ProfilerPathEntry() {
            @Override
            public long getDuration() {
                return 0L;
            }
            
            @Override
            public long getMaxDuration() {
                return 0L;
            }
            
            @Override
            public long getCount() {
                return 0L;
            }
            
            @Override
            public Object2LongMap<String> getCounters() {
                return Object2LongMaps.emptyMap();
            }
        };
        SPLITTER = Splitter.on('\u001e');
        COUNTER_ENTRY_COMPARATOR = Map.Entry.comparingByValue(Comparator.comparingLong(counterCollector -> counterCollector.totalValue)).reversed();
    }
    
    static class CounterCollector
    {
        long selfValue;
        long totalValue;
        final Map<String, CounterCollector> children;
        
        CounterCollector() {
            this.children = (Map<String, CounterCollector>)Maps.newHashMap();
        }
        
        public void addValue(final Iterator<String> counters, final long value) {
            this.totalValue += value;
            if (!counters.hasNext()) {
                this.selfValue += value;
            }
            else {
                this.children.computeIfAbsent(counters.next(), string -> new CounterCollector()).addValue(counters, value);
            }
        }
    }
}

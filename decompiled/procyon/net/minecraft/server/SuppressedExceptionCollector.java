// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Iterator;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import net.minecraft.util.ArrayListDeque;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import java.util.Queue;

public class SuppressedExceptionCollector
{
    private static final int LATEST_ENTRY_COUNT = 8;
    private final Queue<LongEntry> latestEntries;
    private final Object2IntLinkedOpenHashMap<ShortEntry> entryCounts;
    
    public SuppressedExceptionCollector() {
        this.latestEntries = new ArrayListDeque<LongEntry>();
        this.entryCounts = new Object2IntLinkedOpenHashMap<ShortEntry>();
    }
    
    private static long currentTimeMs() {
        return System.currentTimeMillis();
    }
    
    public synchronized void addEntry(final String id, final Throwable throwable) {
        final long l = currentTimeMs();
        final String message = throwable.getMessage();
        this.latestEntries.add(new LongEntry(l, id, throwable.getClass(), message));
        while (this.latestEntries.size() > 8) {
            this.latestEntries.remove();
        }
        final ShortEntry shortEntry = new ShortEntry(id, throwable.getClass());
        final int _int = this.entryCounts.getInt(shortEntry);
        this.entryCounts.putAndMoveToFirst(shortEntry, _int + 1);
    }
    
    public synchronized String dump() {
        final long l = currentTimeMs();
        final StringBuilder stringBuilder = new StringBuilder();
        if (!this.latestEntries.isEmpty()) {
            stringBuilder.append("\n\t\tLatest entries:\n");
            for (final LongEntry longEntry : this.latestEntries) {
                stringBuilder.append("\t\t\t").append(longEntry.location).append(":").append(longEntry.cls).append(": ").append(longEntry.message).append(" (").append(l - longEntry.timestampMs).append("ms ago)").append("\n");
            }
        }
        if (!this.entryCounts.isEmpty()) {
            if (stringBuilder.isEmpty()) {
                stringBuilder.append("\n");
            }
            stringBuilder.append("\t\tEntry counts:\n");
            for (final Object2IntMap.Entry<ShortEntry> entry : Object2IntMaps.fastIterable(this.entryCounts)) {
                stringBuilder.append("\t\t\t").append(entry.getKey().location).append(":").append(entry.getKey().cls).append(" x ").append(entry.getIntValue()).append("\n");
            }
        }
        return stringBuilder.isEmpty() ? "~~NONE~~" : stringBuilder.toString();
    }
    
    record LongEntry(long timestampMs, String location, Class<? extends Throwable> cls, String message) {}
    
    record ShortEntry(String location, Class<? extends Throwable> cls) {}
}

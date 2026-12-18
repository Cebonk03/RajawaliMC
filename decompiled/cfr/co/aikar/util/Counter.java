/*
 * Decompiled with CFR 0.152.
 */
package co.aikar.util;

import com.google.common.collect.ForwardingMap;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public class Counter<T>
extends ForwardingMap<T, Long> {
    private final Map<T, Long> counts = new HashMap<T, Long>();
    private static transient /* synthetic */ String PhVoVbodcF = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public long decrement(@Nullable T key) {
        return this.increment(key, -1L);
    }

    public long increment(@Nullable T key) {
        return this.increment(key, 1L);
    }

    public long decrement(@Nullable T key, long amount) {
        return this.increment(key, -amount);
    }

    public long increment(@Nullable T key, long amount) {
        Long count = this.getCount(key);
        count = count + amount;
        this.counts.put(key, count);
        return count;
    }

    public long getCount(@Nullable T key) {
        return this.counts.getOrDefault(key, 0L);
    }

    @Override
    @NotNull
    protected Map<T, Long> delegate() {
        return this.counts;
    }
}


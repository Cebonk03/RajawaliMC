// 
// Decompiled by Procyon v0.6.0
// 

package co.aikar.util;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.HashMap;
import java.util.Map;
import com.google.common.collect.ForwardingMap;

@Deprecated(forRemoval = true)
public class Counter<T> extends ForwardingMap<T, Long>
{
    private final Map<T, Long> counts;
    
    public Counter() {
        this.counts = new HashMap<T, Long>();
    }
    
    public long decrement(@Nullable final T key) {
        return this.increment(key, -1L);
    }
    
    public long increment(@Nullable final T key) {
        return this.increment(key, 1L);
    }
    
    public long decrement(@Nullable final T key, final long amount) {
        return this.increment(key, -amount);
    }
    
    public long increment(@Nullable final T key, final long amount) {
        Long count = this.getCount(key);
        count += amount;
        this.counts.put(key, count);
        return count;
    }
    
    public long getCount(@Nullable final T key) {
        return this.counts.getOrDefault(key, 0L);
    }
    
    @NotNull
    protected Map<T, Long> delegate() {
        return this.counts;
    }
}

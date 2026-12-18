// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.cache;

import com.google.common.base.Suppliers;
import com.google.common.base.Ascii;
import java.util.logging.Level;
import java.util.concurrent.TimeUnit;
import java.time.Duration;
import com.google.common.base.MoreObjects;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.base.Equivalence;
import com.google.common.base.Ticker;
import com.google.common.base.Supplier;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class CacheBuilder<K, V>
{
    private static final int DEFAULT_INITIAL_CAPACITY = 16;
    private static final int DEFAULT_CONCURRENCY_LEVEL = 4;
    private static final int DEFAULT_EXPIRATION_NANOS = 0;
    private static final int DEFAULT_REFRESH_NANOS = 0;
    static final Supplier<? extends AbstractCache.StatsCounter> NULL_STATS_COUNTER;
    static final CacheStats EMPTY_STATS;
    static final Supplier<AbstractCache.StatsCounter> CACHE_STATS_COUNTER;
    static final Ticker NULL_TICKER;
    static final int UNSET_INT = -1;
    boolean strictParsing;
    int initialCapacity;
    int concurrencyLevel;
    long maximumSize;
    long maximumWeight;
    Weigher<? super K, ? super V> weigher;
    LocalCache.Strength keyStrength;
    LocalCache.Strength valueStrength;
    long expireAfterWriteNanos;
    long expireAfterAccessNanos;
    long refreshNanos;
    Equivalence<Object> keyEquivalence;
    Equivalence<Object> valueEquivalence;
    RemovalListener<? super K, ? super V> removalListener;
    Ticker ticker;
    Supplier<? extends AbstractCache.StatsCounter> statsCounterSupplier;
    
    private CacheBuilder() {
        this.strictParsing = true;
        this.initialCapacity = -1;
        this.concurrencyLevel = -1;
        this.maximumSize = -1L;
        this.maximumWeight = -1L;
        this.expireAfterWriteNanos = -1L;
        this.expireAfterAccessNanos = -1L;
        this.refreshNanos = -1L;
        this.statsCounterSupplier = CacheBuilder.NULL_STATS_COUNTER;
    }
    
    public static CacheBuilder<Object, Object> newBuilder() {
        return new CacheBuilder<Object, Object>();
    }
    
    @GwtIncompatible
    public static CacheBuilder<Object, Object> from(final CacheBuilderSpec spec) {
        return spec.toCacheBuilder().lenientParsing();
    }
    
    @GwtIncompatible
    public static CacheBuilder<Object, Object> from(final String spec) {
        return from(CacheBuilderSpec.parse(spec));
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    CacheBuilder<K, V> lenientParsing() {
        this.strictParsing = false;
        return this;
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    CacheBuilder<K, V> keyEquivalence(final Equivalence<Object> equivalence) {
        Preconditions.checkState(this.keyEquivalence == null, "key equivalence was already set to %s", this.keyEquivalence);
        this.keyEquivalence = Preconditions.checkNotNull(equivalence);
        return this;
    }
    
    Equivalence<Object> getKeyEquivalence() {
        return MoreObjects.firstNonNull(this.keyEquivalence, this.getKeyStrength().defaultEquivalence());
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    CacheBuilder<K, V> valueEquivalence(final Equivalence<Object> equivalence) {
        Preconditions.checkState(this.valueEquivalence == null, "value equivalence was already set to %s", this.valueEquivalence);
        this.valueEquivalence = Preconditions.checkNotNull(equivalence);
        return this;
    }
    
    Equivalence<Object> getValueEquivalence() {
        return MoreObjects.firstNonNull(this.valueEquivalence, this.getValueStrength().defaultEquivalence());
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> initialCapacity(final int initialCapacity) {
        Preconditions.checkState(this.initialCapacity == -1, "initial capacity was already set to %s", this.initialCapacity);
        Preconditions.checkArgument(initialCapacity >= 0);
        this.initialCapacity = initialCapacity;
        return this;
    }
    
    int getInitialCapacity() {
        return (this.initialCapacity == -1) ? 16 : this.initialCapacity;
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> concurrencyLevel(final int concurrencyLevel) {
        Preconditions.checkState(this.concurrencyLevel == -1, "concurrency level was already set to %s", this.concurrencyLevel);
        Preconditions.checkArgument(concurrencyLevel > 0);
        this.concurrencyLevel = concurrencyLevel;
        return this;
    }
    
    int getConcurrencyLevel() {
        return (this.concurrencyLevel == -1) ? 4 : this.concurrencyLevel;
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> maximumSize(final long maximumSize) {
        Preconditions.checkState(this.maximumSize == -1L, "maximum size was already set to %s", this.maximumSize);
        Preconditions.checkState(this.maximumWeight == -1L, "maximum weight was already set to %s", this.maximumWeight);
        Preconditions.checkState(this.weigher == null, (Object)"maximum size can not be combined with weigher");
        Preconditions.checkArgument(maximumSize >= 0L, (Object)"maximum size must not be negative");
        this.maximumSize = maximumSize;
        return this;
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> maximumWeight(final long maximumWeight) {
        Preconditions.checkState(this.maximumWeight == -1L, "maximum weight was already set to %s", this.maximumWeight);
        Preconditions.checkState(this.maximumSize == -1L, "maximum size was already set to %s", this.maximumSize);
        Preconditions.checkArgument(maximumWeight >= 0L, (Object)"maximum weight must not be negative");
        this.maximumWeight = maximumWeight;
        return this;
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public <K1 extends K, V1 extends V> CacheBuilder<K1, V1> weigher(final Weigher<? super K1, ? super V1> weigher) {
        Preconditions.checkState(this.weigher == null);
        if (this.strictParsing) {
            Preconditions.checkState(this.maximumSize == -1L, "weigher can not be combined with maximum size (%s provided)", this.maximumSize);
        }
        final CacheBuilder<K1, V1> me = (CacheBuilder<K1, V1>)this;
        me.weigher = Preconditions.checkNotNull(weigher);
        return me;
    }
    
    long getMaximumWeight() {
        if (this.expireAfterWriteNanos == 0L || this.expireAfterAccessNanos == 0L) {
            return 0L;
        }
        return (this.weigher == null) ? this.maximumSize : this.maximumWeight;
    }
    
     <K1 extends K, V1 extends V> Weigher<K1, V1> getWeigher() {
        return MoreObjects.firstNonNull((Weigher<K1, V1>)this.weigher, (Weigher<K1, V1>)OneWeigher.INSTANCE);
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> weakKeys() {
        return this.setKeyStrength(LocalCache.Strength.WEAK);
    }
    
    @CanIgnoreReturnValue
    CacheBuilder<K, V> setKeyStrength(final LocalCache.Strength strength) {
        Preconditions.checkState(this.keyStrength == null, "Key strength was already set to %s", this.keyStrength);
        this.keyStrength = Preconditions.checkNotNull(strength);
        return this;
    }
    
    LocalCache.Strength getKeyStrength() {
        return MoreObjects.firstNonNull(this.keyStrength, LocalCache.Strength.STRONG);
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> weakValues() {
        return this.setValueStrength(LocalCache.Strength.WEAK);
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> softValues() {
        return this.setValueStrength(LocalCache.Strength.SOFT);
    }
    
    @CanIgnoreReturnValue
    CacheBuilder<K, V> setValueStrength(final LocalCache.Strength strength) {
        Preconditions.checkState(this.valueStrength == null, "Value strength was already set to %s", this.valueStrength);
        this.valueStrength = Preconditions.checkNotNull(strength);
        return this;
    }
    
    LocalCache.Strength getValueStrength() {
        return MoreObjects.firstNonNull(this.valueStrength, LocalCache.Strength.STRONG);
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> expireAfterWrite(final Duration duration) {
        return this.expireAfterWrite(toNanosSaturated(duration), TimeUnit.NANOSECONDS);
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> expireAfterWrite(final long duration, final TimeUnit unit) {
        Preconditions.checkState(this.expireAfterWriteNanos == -1L, "expireAfterWrite was already set to %s ns", this.expireAfterWriteNanos);
        Preconditions.checkArgument(duration >= 0L, "duration cannot be negative: %s %s", duration, unit);
        this.expireAfterWriteNanos = unit.toNanos(duration);
        return this;
    }
    
    long getExpireAfterWriteNanos() {
        return (this.expireAfterWriteNanos == -1L) ? 0L : this.expireAfterWriteNanos;
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> expireAfterAccess(final Duration duration) {
        return this.expireAfterAccess(toNanosSaturated(duration), TimeUnit.NANOSECONDS);
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> expireAfterAccess(final long duration, final TimeUnit unit) {
        Preconditions.checkState(this.expireAfterAccessNanos == -1L, "expireAfterAccess was already set to %s ns", this.expireAfterAccessNanos);
        Preconditions.checkArgument(duration >= 0L, "duration cannot be negative: %s %s", duration, unit);
        this.expireAfterAccessNanos = unit.toNanos(duration);
        return this;
    }
    
    long getExpireAfterAccessNanos() {
        return (this.expireAfterAccessNanos == -1L) ? 0L : this.expireAfterAccessNanos;
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> refreshAfterWrite(final Duration duration) {
        return this.refreshAfterWrite(toNanosSaturated(duration), TimeUnit.NANOSECONDS);
    }
    
    @GwtIncompatible
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> refreshAfterWrite(final long duration, final TimeUnit unit) {
        Preconditions.checkNotNull(unit);
        Preconditions.checkState(this.refreshNanos == -1L, "refresh was already set to %s ns", this.refreshNanos);
        Preconditions.checkArgument(duration > 0L, "duration must be positive: %s %s", duration, unit);
        this.refreshNanos = unit.toNanos(duration);
        return this;
    }
    
    long getRefreshNanos() {
        return (this.refreshNanos == -1L) ? 0L : this.refreshNanos;
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> ticker(final Ticker ticker) {
        Preconditions.checkState(this.ticker == null);
        this.ticker = Preconditions.checkNotNull(ticker);
        return this;
    }
    
    Ticker getTicker(final boolean recordsTime) {
        if (this.ticker != null) {
            return this.ticker;
        }
        return recordsTime ? Ticker.systemTicker() : CacheBuilder.NULL_TICKER;
    }
    
    public <K1 extends K, V1 extends V> CacheBuilder<K1, V1> removalListener(final RemovalListener<? super K1, ? super V1> listener) {
        Preconditions.checkState(this.removalListener == null);
        final CacheBuilder<K1, V1> me = (CacheBuilder<K1, V1>)this;
        me.removalListener = Preconditions.checkNotNull(listener);
        return me;
    }
    
     <K1 extends K, V1 extends V> RemovalListener<K1, V1> getRemovalListener() {
        return MoreObjects.firstNonNull((RemovalListener<K1, V1>)this.removalListener, (RemovalListener<K1, V1>)NullListener.INSTANCE);
    }
    
    @CanIgnoreReturnValue
    public CacheBuilder<K, V> recordStats() {
        this.statsCounterSupplier = CacheBuilder.CACHE_STATS_COUNTER;
        return this;
    }
    
    boolean isRecordingStats() {
        return this.statsCounterSupplier == CacheBuilder.CACHE_STATS_COUNTER;
    }
    
    Supplier<? extends AbstractCache.StatsCounter> getStatsCounterSupplier() {
        return this.statsCounterSupplier;
    }
    
    public <K1 extends K, V1 extends V> LoadingCache<K1, V1> build(final CacheLoader<? super K1, V1> loader) {
        this.checkWeightWithWeigher();
        return new LocalCache.LocalLoadingCache<K1, V1>(this, loader);
    }
    
    public <K1 extends K, V1 extends V> Cache<K1, V1> build() {
        this.checkWeightWithWeigher();
        this.checkNonLoadingCache();
        return new LocalCache.LocalManualCache<K1, V1>(this);
    }
    
    private void checkNonLoadingCache() {
        Preconditions.checkState(this.refreshNanos == -1L, (Object)"refreshAfterWrite requires a LoadingCache");
    }
    
    private void checkWeightWithWeigher() {
        if (this.weigher == null) {
            Preconditions.checkState(this.maximumWeight == -1L, (Object)"maximumWeight requires weigher");
        }
        else if (this.strictParsing) {
            Preconditions.checkState(this.maximumWeight != -1L, (Object)"weigher requires maximumWeight");
        }
        else if (this.maximumWeight == -1L) {
            CacheBuilder.LoggerHolder.logger.log(Level.WARNING, "ignoring weigher specified without maximumWeight");
        }
    }
    
    @Override
    public String toString() {
        final MoreObjects.ToStringHelper s = MoreObjects.toStringHelper(this);
        if (this.initialCapacity != -1) {
            s.add("initialCapacity", this.initialCapacity);
        }
        if (this.concurrencyLevel != -1) {
            s.add("concurrencyLevel", this.concurrencyLevel);
        }
        if (this.maximumSize != -1L) {
            s.add("maximumSize", this.maximumSize);
        }
        if (this.maximumWeight != -1L) {
            s.add("maximumWeight", this.maximumWeight);
        }
        if (this.expireAfterWriteNanos != -1L) {
            s.add("expireAfterWrite", (Object)(this.expireAfterWriteNanos + "ns"));
        }
        if (this.expireAfterAccessNanos != -1L) {
            s.add("expireAfterAccess", (Object)(this.expireAfterAccessNanos + "ns"));
        }
        if (this.keyStrength != null) {
            s.add("keyStrength", (Object)Ascii.toLowerCase(this.keyStrength.toString()));
        }
        if (this.valueStrength != null) {
            s.add("valueStrength", (Object)Ascii.toLowerCase(this.valueStrength.toString()));
        }
        if (this.keyEquivalence != null) {
            s.addValue((Object)"keyEquivalence");
        }
        if (this.valueEquivalence != null) {
            s.addValue((Object)"valueEquivalence");
        }
        if (this.removalListener != null) {
            s.addValue((Object)"removalListener");
        }
        return s.toString();
    }
    
    @GwtIncompatible
    private static long toNanosSaturated(final Duration duration) {
        try {
            return duration.toNanos();
        }
        catch (final ArithmeticException tooBig) {
            return duration.isNegative() ? Long.MIN_VALUE : Long.MAX_VALUE;
        }
    }
    
    static {
        NULL_STATS_COUNTER = Suppliers.ofInstance(new AbstractCache.StatsCounter() {
            public void recordHits(final int count) {
            }
            
            public void recordMisses(final int count) {
            }
            
            public void recordLoadSuccess(final long loadTime) {
            }
            
            public void recordLoadException(final long loadTime) {
            }
            
            public void recordEviction() {
            }
            
            public CacheStats snapshot() {
                return CacheBuilder.EMPTY_STATS;
            }
        });
        EMPTY_STATS = new CacheStats(0L, 0L, 0L, 0L, 0L, 0L);
        CACHE_STATS_COUNTER = new Supplier<AbstractCache.StatsCounter>() {
            @Override
            public AbstractCache.StatsCounter get() {
                return (AbstractCache.StatsCounter)new AbstractCache.SimpleStatsCounter();
            }
        };
        NULL_TICKER = new Ticker() {
            @Override
            public long read() {
                return 0L;
            }
        };
    }
    
    enum NullListener implements RemovalListener<Object, Object>
    {
        INSTANCE;
        
        @Override
        public void onRemoval(final RemovalNotification<Object, Object> notification) {
        }
    }
    
    enum OneWeigher implements Weigher<Object, Object>
    {
        INSTANCE;
        
        @Override
        public int weigh(final Object key, final Object value) {
            return 1;
        }
    }
}

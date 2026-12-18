// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.base.Equivalence;
import com.google.common.annotations.VisibleForTesting;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.common.base.Preconditions;
import com.google.common.base.Function;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;

@J2ktIncompatible
@GwtIncompatible
public final class Interners
{
    private Interners() {
    }
    
    public static InternerBuilder newBuilder() {
        return new InternerBuilder(null);
    }
    
    public static <E> Interner<E> newStrongInterner() {
        return newBuilder().strong().build();
    }
    
    @GwtIncompatible("java.lang.ref.WeakReference")
    public static <E> Interner<E> newWeakInterner() {
        return newBuilder().weak().build();
    }
    
    public static <E> Function<E, E> asFunction(final Interner<E> interner) {
        return (Function<E, E>)new Interners.InternerFunction((Interner)Preconditions.checkNotNull(interner));
    }
    
    public static class InternerBuilder
    {
        private final MapMaker mapMaker;
        private boolean strong;
        
        private InternerBuilder() {
            this.mapMaker = new MapMaker();
            this.strong = true;
        }
        
        @CanIgnoreReturnValue
        public InternerBuilder strong() {
            this.strong = true;
            return this;
        }
        
        @CanIgnoreReturnValue
        @GwtIncompatible("java.lang.ref.WeakReference")
        public InternerBuilder weak() {
            this.strong = false;
            return this;
        }
        
        @CanIgnoreReturnValue
        public InternerBuilder concurrencyLevel(final int concurrencyLevel) {
            this.mapMaker.concurrencyLevel(concurrencyLevel);
            return this;
        }
        
        public <E> Interner<E> build() {
            if (!this.strong) {
                this.mapMaker.weakKeys();
            }
            return new InternerImpl<E>(this.mapMaker, null);
        }
    }
    
    @VisibleForTesting
    static final class InternerImpl<E> implements Interner<E>
    {
        @VisibleForTesting
        final MapMakerInternalMap<E, MapMaker.Dummy, ?, ?> map;
        
        private InternerImpl(final MapMaker mapMaker) {
            this.map = MapMakerInternalMap.createWithDummyValues(mapMaker.keyEquivalence(Equivalence.equals()));
        }
        
        @Override
        public E intern(final E sample) {
            while (true) {
                final MapMakerInternalMap.InternalEntry entry = (MapMakerInternalMap.InternalEntry)this.map.getEntry(sample);
                if (entry != null) {
                    final Object canonical = entry.getKey();
                    if (canonical != null) {
                        final E result = (E)canonical;
                        return result;
                    }
                }
                final MapMaker.Dummy sneaky = this.map.putIfAbsent(sample, MapMaker.Dummy.VALUE);
                if (sneaky == null) {
                    return sample;
                }
            }
        }
    }
}

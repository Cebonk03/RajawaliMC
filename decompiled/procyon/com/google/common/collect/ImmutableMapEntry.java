// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.annotations.GwtIncompatible;
import java.util.AbstractMap;

@GwtIncompatible
class ImmutableMapEntry<K, V> extends AbstractMap.SimpleImmutableEntry<K, V>
{
    static <K, V> ImmutableMapEntry<K, V>[] createEntryArray(final int size) {
        return new ImmutableMapEntry[size];
    }
    
    ImmutableMapEntry(final K key, final V value) {
        super(key, value);
        CollectPreconditions.checkEntryNotNull(key, value);
    }
    
    @ParametricNullness
    @Override
    public final K getKey() {
        return super.getKey();
    }
    
    @ParametricNullness
    @Override
    public final V getValue() {
        return super.getValue();
    }
    
    @ParametricNullness
    @Override
    public final V setValue(@ParametricNullness final V value) {
        return super.setValue(value);
    }
    
    ImmutableMapEntry<K, V> getNextInKeyBucket() {
        return null;
    }
    
    ImmutableMapEntry<K, V> getNextInValueBucket() {
        return null;
    }
    
    boolean isReusable() {
        return true;
    }
    
    static class NonTerminalImmutableMapEntry<K, V> extends ImmutableMapEntry<K, V>
    {
        private final transient ImmutableMapEntry<K, V> nextInKeyBucket;
        
        NonTerminalImmutableMapEntry(final K key, final V value, final ImmutableMapEntry<K, V> nextInKeyBucket) {
            super(key, value);
            this.nextInKeyBucket = nextInKeyBucket;
        }
        
        @Override
        final ImmutableMapEntry<K, V> getNextInKeyBucket() {
            return this.nextInKeyBucket;
        }
        
        @Override
        final boolean isReusable() {
            return false;
        }
    }
    
    static final class NonTerminalImmutableBiMapEntry<K, V> extends NonTerminalImmutableMapEntry<K, V>
    {
        private final transient ImmutableMapEntry<K, V> nextInValueBucket;
        
        NonTerminalImmutableBiMapEntry(final K key, final V value, final ImmutableMapEntry<K, V> nextInKeyBucket, final ImmutableMapEntry<K, V> nextInValueBucket) {
            super(key, value, nextInKeyBucket);
            this.nextInValueBucket = nextInValueBucket;
        }
        
        @Override
        ImmutableMapEntry<K, V> getNextInValueBucket() {
            return this.nextInValueBucket;
        }
    }
}

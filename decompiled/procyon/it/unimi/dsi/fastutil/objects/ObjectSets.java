// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.stream.Stream;
import java.util.function.Consumer;
import java.util.Collection;
import java.util.function.Predicate;
import java.util.Set;
import java.io.Serializable;

public final class ObjectSets
{
    static final int ARRAY_SET_CUTOFF = 4;
    public static final EmptySet EMPTY_SET;
    static final ObjectSet UNMODIFIABLE_EMPTY_SET;
    
    private ObjectSets() {
    }
    
    public static <K> ObjectSet<K> emptySet() {
        return ObjectSets.EMPTY_SET;
    }
    
    public static <K> ObjectSet<K> singleton(final K element) {
        return (ObjectSet<K>)new ObjectSets.Singleton((Object)element);
    }
    
    public static <K> ObjectSet<K> synchronize(final ObjectSet<K> s) {
        return (ObjectSet<K>)new ObjectSets.SynchronizedSet((ObjectSet)s);
    }
    
    public static <K> ObjectSet<K> synchronize(final ObjectSet<K> s, final Object sync) {
        return (ObjectSet<K>)new ObjectSets.SynchronizedSet((ObjectSet)s, sync);
    }
    
    public static <K> ObjectSet<K> unmodifiable(final ObjectSet<? extends K> s) {
        return new UnmodifiableSet<K>(s);
    }
    
    static {
        EMPTY_SET = new EmptySet();
        UNMODIFIABLE_EMPTY_SET = unmodifiable((ObjectSet<?>)new ObjectArraySet<Object>(ObjectArrays.EMPTY_ARRAY));
    }
    
    public static class EmptySet<K> extends ObjectCollections.EmptyCollection<K> implements ObjectSet<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptySet() {
        }
        
        public boolean remove(final Object ok) {
            throw new UnsupportedOperationException();
        }
        
        public Object clone() {
            return ObjectSets.EMPTY_SET;
        }
        
        public boolean equals(final Object o) {
            return o instanceof Set && ((Set)o).isEmpty();
        }
        
        private Object readResolve() {
            return ObjectSets.EMPTY_SET;
        }
    }
    
    public static class UnmodifiableSet<K> extends ObjectCollections.UnmodifiableCollection<K> implements ObjectSet<K>, Serializable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected UnmodifiableSet(final ObjectSet<? extends K> s) {
            super((ObjectCollection)s);
        }
        
        public boolean remove(final Object k) {
            throw new UnsupportedOperationException();
        }
        
        public boolean equals(final Object o) {
            return o == this || this.collection.equals(o);
        }
        
        public int hashCode() {
            return this.collection.hashCode();
        }
    }
}

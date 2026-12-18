// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.SortedSet;
import java.util.NoSuchElementException;
import java.io.Serializable;
import java.util.Comparator;

public final class ReferenceSortedSets
{
    public static final EmptySet EMPTY_SET;
    
    private ReferenceSortedSets() {
    }
    
    public static <K> ReferenceSortedSet<K> emptySet() {
        return ReferenceSortedSets.EMPTY_SET;
    }
    
    public static <K> ReferenceSortedSet<K> singleton(final K element) {
        return (ReferenceSortedSet<K>)new ReferenceSortedSets.Singleton((Object)element);
    }
    
    public static <K> ReferenceSortedSet<K> singleton(final K element, final Comparator<? super K> comparator) {
        return (ReferenceSortedSet<K>)new ReferenceSortedSets.Singleton((Object)element, (Comparator)comparator);
    }
    
    public static <K> ReferenceSortedSet<K> synchronize(final ReferenceSortedSet<K> s) {
        return (ReferenceSortedSet<K>)new ReferenceSortedSets.SynchronizedSortedSet((ReferenceSortedSet)s);
    }
    
    public static <K> ReferenceSortedSet<K> synchronize(final ReferenceSortedSet<K> s, final Object sync) {
        return (ReferenceSortedSet<K>)new ReferenceSortedSets.SynchronizedSortedSet((ReferenceSortedSet)s, sync);
    }
    
    public static <K> ReferenceSortedSet<K> unmodifiable(final ReferenceSortedSet<K> s) {
        return (ReferenceSortedSet<K>)new ReferenceSortedSets.UnmodifiableSortedSet((ReferenceSortedSet)s);
    }
    
    static {
        EMPTY_SET = new EmptySet();
    }
    
    public static class EmptySet<K> extends ReferenceSets.EmptySet<K> implements ReferenceSortedSet<K>, Serializable, Cloneable
    {
        private static final long serialVersionUID = -7046029254386353129L;
        
        protected EmptySet() {
        }
        
        public ObjectBidirectionalIterator<K> iterator(final K from) {
            return ObjectIterators.EMPTY_ITERATOR;
        }
        
        public ReferenceSortedSet<K> subSet(final K from, final K to) {
            return ReferenceSortedSets.EMPTY_SET;
        }
        
        public ReferenceSortedSet<K> headSet(final K from) {
            return ReferenceSortedSets.EMPTY_SET;
        }
        
        public ReferenceSortedSet<K> tailSet(final K to) {
            return ReferenceSortedSets.EMPTY_SET;
        }
        
        public K first() {
            throw new NoSuchElementException();
        }
        
        public K last() {
            throw new NoSuchElementException();
        }
        
        public Comparator<? super K> comparator() {
            return null;
        }
        
        public Object clone() {
            return ReferenceSortedSets.EMPTY_SET;
        }
        
        private Object readResolve() {
            return ReferenceSortedSets.EMPTY_SET;
        }
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.ConcurrentModificationException;
import java.util.AbstractCollection;
import java.util.function.BiConsumer;
import java.util.Spliterator;
import java.util.SortedMap;
import java.util.NavigableMap;
import java.util.Set;
import java.util.RandomAccess;
import java.util.List;
import java.util.Collections;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import java.util.Collection;
import java.util.Map;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
abstract class AbstractMapBasedMultimap<K, V> extends AbstractMultimap<K, V> implements Serializable
{
    private transient Map<K, Collection<V>> map;
    private transient int totalSize;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 2447537837011683357L;
    
    protected AbstractMapBasedMultimap(final Map<K, Collection<V>> map) {
        Preconditions.checkArgument(map.isEmpty());
        this.map = map;
    }
    
    final void setMap(final Map<K, Collection<V>> map) {
        this.map = map;
        this.totalSize = 0;
        for (final Collection<V> values : map.values()) {
            Preconditions.checkArgument(!values.isEmpty());
            this.totalSize += values.size();
        }
    }
    
    Collection<V> createUnmodifiableEmptyCollection() {
        return this.unmodifiableCollectionSubclass(this.createCollection());
    }
    
    abstract Collection<V> createCollection();
    
    Collection<V> createCollection(@ParametricNullness final K key) {
        return this.createCollection();
    }
    
    Map<K, Collection<V>> backingMap() {
        return this.map;
    }
    
    @Override
    public int size() {
        return this.totalSize;
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.map.containsKey(key);
    }
    
    @Override
    public boolean put(@ParametricNullness final K key, @ParametricNullness final V value) {
        Collection<V> collection = this.map.get(key);
        if (collection == null) {
            collection = this.createCollection(key);
            if (collection.add(value)) {
                ++this.totalSize;
                this.map.put(key, collection);
                return true;
            }
            throw new AssertionError((Object)"New Collection violated the Collection spec");
        }
        else {
            if (collection.add(value)) {
                ++this.totalSize;
                return true;
            }
            return false;
        }
    }
    
    private Collection<V> getOrCreateCollection(@ParametricNullness final K key) {
        Collection<V> collection = this.map.get(key);
        if (collection == null) {
            collection = this.createCollection(key);
            this.map.put(key, collection);
        }
        return collection;
    }
    
    @Override
    public Collection<V> replaceValues(@ParametricNullness final K key, final Iterable<? extends V> values) {
        final Iterator<? extends V> iterator = values.iterator();
        if (!iterator.hasNext()) {
            return this.removeAll(key);
        }
        final Collection<V> collection = this.getOrCreateCollection(key);
        final Collection<V> oldValues = this.createCollection();
        oldValues.addAll((Collection<? extends V>)collection);
        this.totalSize -= collection.size();
        collection.clear();
        while (iterator.hasNext()) {
            if (collection.add((V)iterator.next())) {
                ++this.totalSize;
            }
        }
        return this.unmodifiableCollectionSubclass(oldValues);
    }
    
    @Override
    public Collection<V> removeAll(final Object key) {
        final Collection<V> collection = this.map.remove(key);
        if (collection == null) {
            return this.createUnmodifiableEmptyCollection();
        }
        final Collection<V> output = this.createCollection();
        output.addAll((Collection<? extends V>)collection);
        this.totalSize -= collection.size();
        collection.clear();
        return this.unmodifiableCollectionSubclass(output);
    }
    
     <E> Collection<E> unmodifiableCollectionSubclass(final Collection<E> collection) {
        return Collections.unmodifiableCollection((Collection<? extends E>)collection);
    }
    
    @Override
    public void clear() {
        for (final Collection<V> collection : this.map.values()) {
            collection.clear();
        }
        this.map.clear();
        this.totalSize = 0;
    }
    
    @Override
    public Collection<V> get(@ParametricNullness final K key) {
        Collection<V> collection = this.map.get(key);
        if (collection == null) {
            collection = this.createCollection(key);
        }
        return this.wrapCollection(key, collection);
    }
    
    Collection<V> wrapCollection(@ParametricNullness final K key, final Collection<V> collection) {
        return new WrappedCollection(key, collection, null);
    }
    
    final List<V> wrapList(@ParametricNullness final K key, final List<V> list, final WrappedCollection ancestor) {
        return (List<V>)((list instanceof RandomAccess) ? new AbstractMapBasedMultimap.RandomAccessWrappedList(this, (Object)key, (List)list, ancestor) : new AbstractMapBasedMultimap.WrappedList(this, (Object)key, (List)list, ancestor));
    }
    
    private static <E> Iterator<E> iteratorOrListIterator(final Collection<E> collection) {
        return (collection instanceof List) ? ((List)collection).listIterator() : collection.iterator();
    }
    
    @Override
    Set<K> createKeySet() {
        return (Set<K>)new AbstractMapBasedMultimap.KeySet(this, (Map)this.map);
    }
    
    final Set<K> createMaybeNavigableKeySet() {
        if (this.map instanceof NavigableMap) {
            return (Set<K>)new AbstractMapBasedMultimap.NavigableKeySet(this, (NavigableMap)this.map);
        }
        if (this.map instanceof SortedMap) {
            return (Set<K>)new AbstractMapBasedMultimap.SortedKeySet(this, (SortedMap)this.map);
        }
        return (Set<K>)new AbstractMapBasedMultimap.KeySet(this, (Map)this.map);
    }
    
    private void removeValuesForKey(final Object key) {
        final Collection<V> collection = Maps.safeRemove(this.map, key);
        if (collection != null) {
            final int count = collection.size();
            collection.clear();
            this.totalSize -= count;
        }
    }
    
    @Override
    public Collection<V> values() {
        return super.values();
    }
    
    @Override
    Collection<V> createValues() {
        return (Collection<V>)new AbstractMultimap.Values((AbstractMultimap)this);
    }
    
    @Override
    Iterator<V> valueIterator() {
        return (Iterator<V>)new AbstractMapBasedMultimap.AbstractMapBasedMultimap$1(this);
    }
    
    @Override
    Spliterator<V> valueSpliterator() {
        return CollectSpliterators.flatMap(this.map.values().spliterator(), Collection::spliterator, 64, this.size());
    }
    
    @Override
    Multiset<K> createKeys() {
        return (Multiset<K>)new Multimaps.Keys((Multimap)this);
    }
    
    @Override
    public Collection<Map.Entry<K, V>> entries() {
        return super.entries();
    }
    
    @Override
    Collection<Map.Entry<K, V>> createEntries() {
        if (this instanceof SetMultimap) {
            return (Collection<Map.Entry<K, V>>)new AbstractMultimap.EntrySet((AbstractMultimap)this);
        }
        return (Collection<Map.Entry<K, V>>)new AbstractMultimap.Entries((AbstractMultimap)this);
    }
    
    @Override
    Iterator<Map.Entry<K, V>> entryIterator() {
        return (Iterator<Map.Entry<K, V>>)new AbstractMapBasedMultimap.AbstractMapBasedMultimap$2(this);
    }
    
    @Override
    Spliterator<Map.Entry<K, V>> entrySpliterator() {
        return CollectSpliterators.flatMap(this.map.entrySet().spliterator(), keyToValueCollectionEntry -> {
            final K key = keyToValueCollectionEntry.getKey();
            final Collection<V> valueCollection = keyToValueCollectionEntry.getValue();
            return CollectSpliterators.map(valueCollection.spliterator(), value -> Maps.immutableEntry(key, value));
        }, 64, this.size());
    }
    
    @Override
    public void forEach(final BiConsumer<? super K, ? super V> action) {
        Preconditions.checkNotNull(action);
        this.map.forEach((key, valueCollection) -> valueCollection.forEach(value -> action.accept(key, value)));
    }
    
    @Override
    Map<K, Collection<V>> createAsMap() {
        return (Map<K, Collection<V>>)new AbstractMapBasedMultimap.AsMap(this, (Map)this.map);
    }
    
    final Map<K, Collection<V>> createMaybeNavigableAsMap() {
        if (this.map instanceof NavigableMap) {
            return (Map<K, Collection<V>>)new AbstractMapBasedMultimap.NavigableAsMap(this, (NavigableMap)this.map);
        }
        if (this.map instanceof SortedMap) {
            return (Map<K, Collection<V>>)new AbstractMapBasedMultimap.SortedAsMap(this, (SortedMap)this.map);
        }
        return (Map<K, Collection<V>>)new AbstractMapBasedMultimap.AsMap(this, (Map)this.map);
    }
    
    class WrappedCollection extends AbstractCollection<V>
    {
        @ParametricNullness
        final K key;
        Collection<V> delegate;
        final WrappedCollection ancestor;
        final Collection<V> ancestorDelegate;
        
        WrappedCollection(final K key, final Collection<V> delegate, final WrappedCollection ancestor) {
            this.key = key;
            this.delegate = delegate;
            this.ancestor = ancestor;
            this.ancestorDelegate = ((ancestor == null) ? null : ancestor.getDelegate());
        }
        
        void refreshIfEmpty() {
            if (this.ancestor != null) {
                this.ancestor.refreshIfEmpty();
                if (this.ancestor.getDelegate() != this.ancestorDelegate) {
                    throw new ConcurrentModificationException();
                }
            }
            else if (this.delegate.isEmpty()) {
                final Collection<V> newDelegate = AbstractMapBasedMultimap.this.map.get(this.key);
                if (newDelegate != null) {
                    this.delegate = newDelegate;
                }
            }
        }
        
        void removeIfEmpty() {
            if (this.ancestor != null) {
                this.ancestor.removeIfEmpty();
            }
            else if (this.delegate.isEmpty()) {
                AbstractMapBasedMultimap.this.map.remove(this.key);
            }
        }
        
        @ParametricNullness
        K getKey() {
            return this.key;
        }
        
        void addToMap() {
            if (this.ancestor != null) {
                this.ancestor.addToMap();
            }
            else {
                AbstractMapBasedMultimap.this.map.put(this.key, this.delegate);
            }
        }
        
        @Override
        public int size() {
            this.refreshIfEmpty();
            return this.delegate.size();
        }
        
        @Override
        public boolean equals(final Object object) {
            if (object == this) {
                return true;
            }
            this.refreshIfEmpty();
            return this.delegate.equals(object);
        }
        
        @Override
        public int hashCode() {
            this.refreshIfEmpty();
            return this.delegate.hashCode();
        }
        
        @Override
        public String toString() {
            this.refreshIfEmpty();
            return this.delegate.toString();
        }
        
        Collection<V> getDelegate() {
            return this.delegate;
        }
        
        @Override
        public Iterator<V> iterator() {
            this.refreshIfEmpty();
            return new WrappedIterator();
        }
        
        @Override
        public Spliterator<V> spliterator() {
            this.refreshIfEmpty();
            return this.delegate.spliterator();
        }
        
        @Override
        public boolean add(@ParametricNullness final V value) {
            this.refreshIfEmpty();
            final boolean wasEmpty = this.delegate.isEmpty();
            final boolean changed = this.delegate.add(value);
            if (changed) {
                AbstractMapBasedMultimap.this.totalSize++;
                if (wasEmpty) {
                    this.addToMap();
                }
            }
            return changed;
        }
        
        WrappedCollection getAncestor() {
            return this.ancestor;
        }
        
        @Override
        public boolean addAll(final Collection<? extends V> collection) {
            if (collection.isEmpty()) {
                return false;
            }
            final int oldSize = this.size();
            final boolean changed = this.delegate.addAll(collection);
            if (changed) {
                final int newSize = this.delegate.size();
                AbstractMapBasedMultimap.this.totalSize += newSize - oldSize;
                if (oldSize == 0) {
                    this.addToMap();
                }
            }
            return changed;
        }
        
        @Override
        public boolean contains(final Object o) {
            this.refreshIfEmpty();
            return this.delegate.contains(o);
        }
        
        @Override
        public boolean containsAll(final Collection<?> c) {
            this.refreshIfEmpty();
            return this.delegate.containsAll(c);
        }
        
        @Override
        public void clear() {
            final int oldSize = this.size();
            if (oldSize == 0) {
                return;
            }
            this.delegate.clear();
            AbstractMapBasedMultimap.this.totalSize -= oldSize;
            this.removeIfEmpty();
        }
        
        @Override
        public boolean remove(final Object o) {
            this.refreshIfEmpty();
            final boolean changed = this.delegate.remove(o);
            if (changed) {
                AbstractMapBasedMultimap.this.totalSize--;
                this.removeIfEmpty();
            }
            return changed;
        }
        
        @Override
        public boolean removeAll(final Collection<?> c) {
            if (c.isEmpty()) {
                return false;
            }
            final int oldSize = this.size();
            final boolean changed = this.delegate.removeAll(c);
            if (changed) {
                final int newSize = this.delegate.size();
                AbstractMapBasedMultimap.this.totalSize += newSize - oldSize;
                this.removeIfEmpty();
            }
            return changed;
        }
        
        @Override
        public boolean retainAll(final Collection<?> c) {
            Preconditions.checkNotNull(c);
            final int oldSize = this.size();
            final boolean changed = this.delegate.retainAll(c);
            if (changed) {
                final int newSize = this.delegate.size();
                AbstractMapBasedMultimap.this.totalSize += newSize - oldSize;
                this.removeIfEmpty();
            }
            return changed;
        }
        
        class WrappedIterator implements Iterator<V>
        {
            final Iterator<V> delegateIterator;
            final Collection<V> originalDelegate;
            
            WrappedIterator() {
                this.originalDelegate = WrappedCollection.this.delegate;
                this.delegateIterator = (Iterator<V>)iteratorOrListIterator((Collection<Object>)WrappedCollection.this.delegate);
            }
            
            WrappedIterator(final Iterator<V> delegateIterator) {
                this.originalDelegate = WrappedCollection.this.delegate;
                this.delegateIterator = delegateIterator;
            }
            
            void validateIterator() {
                WrappedCollection.this.refreshIfEmpty();
                if (WrappedCollection.this.delegate != this.originalDelegate) {
                    throw new ConcurrentModificationException();
                }
            }
            
            @Override
            public boolean hasNext() {
                this.validateIterator();
                return this.delegateIterator.hasNext();
            }
            
            @ParametricNullness
            @Override
            public V next() {
                this.validateIterator();
                return this.delegateIterator.next();
            }
            
            @Override
            public void remove() {
                this.delegateIterator.remove();
                AbstractMapBasedMultimap.this.totalSize--;
                WrappedCollection.this.removeIfEmpty();
            }
            
            Iterator<V> getDelegateIterator() {
                this.validateIterator();
                return this.delegateIterator;
            }
        }
    }
    
    final class WrappedSet extends WrappedCollection implements Set<V>
    {
        WrappedSet(final K key, final Set<V> delegate) {
            super(key, delegate, null);
        }
        
        @Override
        public boolean removeAll(final Collection<?> c) {
            if (c.isEmpty()) {
                return false;
            }
            final int oldSize = this.size();
            final boolean changed = Sets.removeAllImpl((Set)this.delegate, c);
            if (changed) {
                final int newSize = this.delegate.size();
                AbstractMapBasedMultimap.this.totalSize += newSize - oldSize;
                this.removeIfEmpty();
            }
            return changed;
        }
    }
}

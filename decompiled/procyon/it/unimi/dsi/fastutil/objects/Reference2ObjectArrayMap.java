// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.NoSuchElementException;
import it.unimi.dsi.fastutil.Pair;
import java.util.Set;
import java.util.Collection;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.Objects;
import java.util.Iterator;
import java.util.Map;
import java.io.Serializable;

public class Reference2ObjectArrayMap<K, V> extends AbstractReference2ObjectMap<K, V> implements Serializable, Cloneable
{
    private static final long serialVersionUID = 1L;
    protected transient Object[] key;
    protected transient Object[] value;
    protected int size;
    protected transient Reference2ObjectMap.FastEntrySet<K, V> entries;
    protected transient ReferenceSet<K> keys;
    protected transient ObjectCollection<V> values;
    
    public Reference2ObjectArrayMap(final Object[] key, final Object[] value) {
        this.key = key;
        this.value = value;
        this.size = key.length;
        if (key.length != value.length) {
            throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        }
    }
    
    public Reference2ObjectArrayMap() {
        this.key = ObjectArrays.EMPTY_ARRAY;
        this.value = ObjectArrays.EMPTY_ARRAY;
    }
    
    public Reference2ObjectArrayMap(final int capacity) {
        this.key = new Object[capacity];
        this.value = new Object[capacity];
    }
    
    public Reference2ObjectArrayMap(final Reference2ObjectMap<K, V> m) {
        this(m.size());
        int i = 0;
        for (final Reference2ObjectMap.Entry<K, V> e : m.reference2ObjectEntrySet()) {
            this.key[i] = e.getKey();
            this.value[i] = e.getValue();
            ++i;
        }
        this.size = i;
    }
    
    public Reference2ObjectArrayMap(final Map<? extends K, ? extends V> m) {
        this(m.size());
        int i = 0;
        for (final Map.Entry<? extends K, ? extends V> e : m.entrySet()) {
            this.key[i] = e.getKey();
            this.value[i] = e.getValue();
            ++i;
        }
        this.size = i;
    }
    
    public Reference2ObjectArrayMap(final Object[] key, final Object[] value, final int size) {
        this.key = key;
        this.value = value;
        this.size = size;
        if (key.length != value.length) {
            throw new IllegalArgumentException("Keys and values have different lengths (" + key.length + ", " + value.length + ")");
        }
        if (size > key.length) {
            throw new IllegalArgumentException("The provided size (" + size + ") is larger than or equal to the backing-arrays size (" + key.length + ")");
        }
    }
    
    @Override
    public Reference2ObjectMap.FastEntrySet<K, V> reference2ObjectEntrySet() {
        if (this.entries == null) {
            this.entries = new EntrySet();
        }
        return this.entries;
    }
    
    private int findKey(final Object k) {
        final Object[] key = this.key;
        int i = this.size;
        while (i-- != 0) {
            if (key[i] == k) {
                return i;
            }
        }
        return -1;
    }
    
    @Override
    public V get(final Object k) {
        final Object[] key = this.key;
        int i = this.size;
        while (i-- != 0) {
            if (key[i] == k) {
                return (V)this.value[i];
            }
        }
        return this.defRetValue;
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public void clear() {
        final Object[] key = this.key;
        final Object[] value = this.value;
        int i = this.size;
        while (i-- != 0) {
            value[i] = (key[i] = null);
        }
        this.size = 0;
    }
    
    @Override
    public boolean containsKey(final Object k) {
        return this.findKey(k) != -1;
    }
    
    @Override
    public boolean containsValue(final Object v) {
        final Object[] value = this.value;
        int i = this.size;
        while (i-- != 0) {
            if (Objects.equals(value[i], v)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    @Override
    public V put(final K k, final V v) {
        final int oldKey = this.findKey(k);
        if (oldKey != -1) {
            final V oldValue = (V)this.value[oldKey];
            this.value[oldKey] = v;
            return oldValue;
        }
        if (this.size == this.key.length) {
            final Object[] newKey = new Object[(this.size == 0) ? 2 : (this.size * 2)];
            final Object[] newValue = new Object[(this.size == 0) ? 2 : (this.size * 2)];
            int i = this.size;
            while (i-- != 0) {
                newKey[i] = this.key[i];
                newValue[i] = this.value[i];
            }
            this.key = newKey;
            this.value = newValue;
        }
        this.key[this.size] = k;
        this.value[this.size] = v;
        ++this.size;
        return this.defRetValue;
    }
    
    @Override
    public V remove(final Object k) {
        final int oldPos = this.findKey(k);
        if (oldPos == -1) {
            return this.defRetValue;
        }
        final V oldValue = (V)this.value[oldPos];
        final int tail = this.size - oldPos - 1;
        System.arraycopy(this.key, oldPos + 1, this.key, oldPos, tail);
        System.arraycopy(this.value, oldPos + 1, this.value, oldPos, tail);
        --this.size;
        this.key[this.size] = null;
        this.value[this.size] = null;
        return oldValue;
    }
    
    @Override
    public ReferenceSet<K> keySet() {
        if (this.keys == null) {
            this.keys = new KeySet();
        }
        return this.keys;
    }
    
    @Override
    public ObjectCollection<V> values() {
        if (this.values == null) {
            this.values = (ObjectCollection<V>)new Reference2ObjectArrayMap.ValuesCollection(this, (Reference2ObjectArrayMap$1)null);
        }
        return this.values;
    }
    
    public Reference2ObjectArrayMap<K, V> clone() {
        Reference2ObjectArrayMap<K, V> c;
        try {
            c = (Reference2ObjectArrayMap)super.clone();
        }
        catch (final CloneNotSupportedException cantHappen) {
            throw new InternalError();
        }
        c.key = this.key.clone();
        c.value = this.value.clone();
        c.entries = null;
        c.keys = null;
        c.values = null;
        return c;
    }
    
    private void writeObject(final ObjectOutputStream s) throws IOException {
        s.defaultWriteObject();
        final Object[] key = this.key;
        final Object[] value = this.value;
        for (int i = 0, max = this.size; i < max; ++i) {
            s.writeObject(key[i]);
            s.writeObject(value[i]);
        }
    }
    
    private void readObject(final ObjectInputStream s) throws IOException, ClassNotFoundException {
        s.defaultReadObject();
        final Object[] key2 = new Object[this.size];
        this.key = key2;
        final Object[] key = key2;
        final Object[] value2 = new Object[this.size];
        this.value = value2;
        final Object[] value = value2;
        for (int i = 0; i < this.size; ++i) {
            key[i] = s.readObject();
            value[i] = s.readObject();
        }
    }
    
    private final class MapEntry implements Reference2ObjectMap.Entry<K, V>, Map.Entry<K, V>, ReferenceObjectPair<K, V>
    {
        int index;
        
        MapEntry() {
        }
        
        MapEntry(final int index) {
            this.index = index;
        }
        
        @Override
        public K getKey() {
            return (K)Reference2ObjectArrayMap.this.key[this.index];
        }
        
        @Override
        public K left() {
            return (K)Reference2ObjectArrayMap.this.key[this.index];
        }
        
        @Override
        public V getValue() {
            return (V)Reference2ObjectArrayMap.this.value[this.index];
        }
        
        @Override
        public V right() {
            return (V)Reference2ObjectArrayMap.this.value[this.index];
        }
        
        @Override
        public V setValue(final V v) {
            final V oldValue = (V)Reference2ObjectArrayMap.this.value[this.index];
            Reference2ObjectArrayMap.this.value[this.index] = v;
            return oldValue;
        }
        
        @Override
        public ReferenceObjectPair<K, V> right(final V v) {
            Reference2ObjectArrayMap.this.value[this.index] = v;
            return this;
        }
        
        @Override
        public boolean equals(final Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            final Map.Entry<K, V> e = (Map.Entry<K, V>)o;
            return Reference2ObjectArrayMap.this.key[this.index] == e.getKey() && Objects.equals(Reference2ObjectArrayMap.this.value[this.index], e.getValue());
        }
        
        @Override
        public int hashCode() {
            return System.identityHashCode(Reference2ObjectArrayMap.this.key[this.index]) ^ ((Reference2ObjectArrayMap.this.value[this.index] == null) ? 0 : Reference2ObjectArrayMap.this.value[this.index].hashCode());
        }
        
        @Override
        public String toString() {
            return Reference2ObjectArrayMap.this.key[this.index] + "=>" + Reference2ObjectArrayMap.this.value[this.index];
        }
    }
    
    private final class EntrySet extends AbstractObjectSet<Reference2ObjectMap.Entry<K, V>> implements Reference2ObjectMap.FastEntrySet<K, V>
    {
        @Override
        public ObjectIterator<Reference2ObjectMap.Entry<K, V>> iterator() {
            return new ObjectIterator<Reference2ObjectMap.Entry<K, V>>() {
                private MapEntry entry;
                int curr = -1;
                int next = 0;
                
                @Override
                public boolean hasNext() {
                    return this.next < Reference2ObjectArrayMap.this.size;
                }
                
                @Override
                public Reference2ObjectMap.Entry<K, V> next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    return this.entry = new MapEntry(this.curr = this.next++);
                }
                
                @Override
                public void remove() {
                    if (this.curr == -1) {
                        throw new IllegalStateException();
                    }
                    this.curr = -1;
                    final int tail = Reference2ObjectArrayMap.this.size-- - this.next--;
                    System.arraycopy(Reference2ObjectArrayMap.this.key, this.next + 1, Reference2ObjectArrayMap.this.key, this.next, tail);
                    System.arraycopy(Reference2ObjectArrayMap.this.value, this.next + 1, Reference2ObjectArrayMap.this.value, this.next, tail);
                    this.entry.index = -1;
                    Reference2ObjectArrayMap.this.key[Reference2ObjectArrayMap.this.size] = null;
                    Reference2ObjectArrayMap.this.value[Reference2ObjectArrayMap.this.size] = null;
                }
                
                @Override
                public int skip(int n) {
                    if (n < 0) {
                        throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                    }
                    n = Math.min(n, Reference2ObjectArrayMap.this.size - this.next);
                    this.next += n;
                    if (n != 0) {
                        this.curr = this.next - 1;
                    }
                    return n;
                }
                
                @Override
                public void forEachRemaining(final Consumer<? super Reference2ObjectMap.Entry<K, V>> action) {
                    final int max = Reference2ObjectArrayMap.this.size;
                    while (this.next < max) {
                        action.accept(this.entry = new MapEntry(this.curr = this.next++));
                    }
                }
            };
        }
        
        @Override
        public ObjectIterator<Reference2ObjectMap.Entry<K, V>> fastIterator() {
            return new ObjectIterator<Reference2ObjectMap.Entry<K, V>>() {
                private MapEntry entry = new MapEntry();
                int next = 0;
                int curr = -1;
                
                @Override
                public boolean hasNext() {
                    return this.next < Reference2ObjectArrayMap.this.size;
                }
                
                @Override
                public Reference2ObjectMap.Entry<K, V> next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    final MapEntry entry = this.entry;
                    final int n = this.next++;
                    this.curr = n;
                    entry.index = n;
                    return this.entry;
                }
                
                @Override
                public void remove() {
                    if (this.curr == -1) {
                        throw new IllegalStateException();
                    }
                    this.curr = -1;
                    final int tail = Reference2ObjectArrayMap.this.size-- - this.next--;
                    System.arraycopy(Reference2ObjectArrayMap.this.key, this.next + 1, Reference2ObjectArrayMap.this.key, this.next, tail);
                    System.arraycopy(Reference2ObjectArrayMap.this.value, this.next + 1, Reference2ObjectArrayMap.this.value, this.next, tail);
                    this.entry.index = -1;
                    Reference2ObjectArrayMap.this.key[Reference2ObjectArrayMap.this.size] = null;
                    Reference2ObjectArrayMap.this.value[Reference2ObjectArrayMap.this.size] = null;
                }
                
                @Override
                public int skip(int n) {
                    if (n < 0) {
                        throw new IllegalArgumentException("Argument must be nonnegative: " + n);
                    }
                    n = Math.min(n, Reference2ObjectArrayMap.this.size - this.next);
                    this.next += n;
                    if (n != 0) {
                        this.curr = this.next - 1;
                    }
                    return n;
                }
                
                @Override
                public void forEachRemaining(final Consumer<? super Reference2ObjectMap.Entry<K, V>> action) {
                    final int max = Reference2ObjectArrayMap.this.size;
                    while (this.next < max) {
                        final MapEntry entry = this.entry;
                        final int n = this.next++;
                        this.curr = n;
                        entry.index = n;
                        action.accept(this.entry);
                    }
                }
            };
        }
        
        @Override
        public ObjectSpliterator<Reference2ObjectMap.Entry<K, V>> spliterator() {
            return (ObjectSpliterator<Reference2ObjectMap.Entry<K, V>>)new EntrySet.EntrySetSpliterator(this, 0, Reference2ObjectArrayMap.this.size);
        }
        
        @Override
        public void forEach(final Consumer<? super Reference2ObjectMap.Entry<K, V>> action) {
            for (int i = 0, max = Reference2ObjectArrayMap.this.size; i < max; ++i) {
                action.accept(new MapEntry(i));
            }
        }
        
        @Override
        public void fastForEach(final Consumer<? super Reference2ObjectMap.Entry<K, V>> action) {
            final MapEntry entry = new MapEntry();
            for (int i = 0, max = Reference2ObjectArrayMap.this.size; i < max; ++i) {
                entry.index = i;
                action.accept(entry);
            }
        }
        
        @Override
        public int size() {
            return Reference2ObjectArrayMap.this.size;
        }
        
        @Override
        public boolean contains(final Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            final Map.Entry<?, ?> e = (Map.Entry<?, ?>)o;
            final K k = (K)e.getKey();
            return Reference2ObjectArrayMap.this.containsKey(k) && Objects.equals(Reference2ObjectArrayMap.this.get(k), e.getValue());
        }
        
        @Override
        public boolean remove(final Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            final Map.Entry<?, ?> e = (Map.Entry<?, ?>)o;
            final K k = (K)e.getKey();
            final V v = (V)e.getValue();
            final int oldPos = Reference2ObjectArrayMap.this.findKey(k);
            if (oldPos == -1 || !Objects.equals(v, Reference2ObjectArrayMap.this.value[oldPos])) {
                return false;
            }
            final int tail = Reference2ObjectArrayMap.this.size - oldPos - 1;
            System.arraycopy(Reference2ObjectArrayMap.this.key, oldPos + 1, Reference2ObjectArrayMap.this.key, oldPos, tail);
            System.arraycopy(Reference2ObjectArrayMap.this.value, oldPos + 1, Reference2ObjectArrayMap.this.value, oldPos, tail);
            final Reference2ObjectArrayMap this$0 = Reference2ObjectArrayMap.this;
            --this$0.size;
            Reference2ObjectArrayMap.this.key[Reference2ObjectArrayMap.this.size] = null;
            Reference2ObjectArrayMap.this.value[Reference2ObjectArrayMap.this.size] = null;
            return true;
        }
    }
    
    private final class KeySet extends AbstractReferenceSet<K>
    {
        @Override
        public boolean contains(final Object k) {
            return Reference2ObjectArrayMap.this.findKey(k) != -1;
        }
        
        @Override
        public boolean remove(final Object k) {
            final int oldPos = Reference2ObjectArrayMap.this.findKey(k);
            if (oldPos == -1) {
                return false;
            }
            final int tail = Reference2ObjectArrayMap.this.size - oldPos - 1;
            System.arraycopy(Reference2ObjectArrayMap.this.key, oldPos + 1, Reference2ObjectArrayMap.this.key, oldPos, tail);
            System.arraycopy(Reference2ObjectArrayMap.this.value, oldPos + 1, Reference2ObjectArrayMap.this.value, oldPos, tail);
            final Reference2ObjectArrayMap this$0 = Reference2ObjectArrayMap.this;
            --this$0.size;
            Reference2ObjectArrayMap.this.key[Reference2ObjectArrayMap.this.size] = null;
            Reference2ObjectArrayMap.this.value[Reference2ObjectArrayMap.this.size] = null;
            return true;
        }
        
        @Override
        public ObjectIterator<K> iterator() {
            return new ObjectIterator<K>() {
                int pos = 0;
                
                @Override
                public boolean hasNext() {
                    return this.pos < Reference2ObjectArrayMap.this.size;
                }
                
                @Override
                public K next() {
                    if (!this.hasNext()) {
                        throw new NoSuchElementException();
                    }
                    return (K)Reference2ObjectArrayMap.this.key[this.pos++];
                }
                
                @Override
                public void remove() {
                    if (this.pos == 0) {
                        throw new IllegalStateException();
                    }
                    final int tail = Reference2ObjectArrayMap.this.size - this.pos;
                    System.arraycopy(Reference2ObjectArrayMap.this.key, this.pos, Reference2ObjectArrayMap.this.key, this.pos - 1, tail);
                    System.arraycopy(Reference2ObjectArrayMap.this.value, this.pos, Reference2ObjectArrayMap.this.value, this.pos - 1, tail);
                    final Reference2ObjectArrayMap this$0 = Reference2ObjectArrayMap.this;
                    --this$0.size;
                    --this.pos;
                    Reference2ObjectArrayMap.this.key[Reference2ObjectArrayMap.this.size] = null;
                    Reference2ObjectArrayMap.this.value[Reference2ObjectArrayMap.this.size] = null;
                }
                
                @Override
                public void forEachRemaining(final Consumer<? super K> action) {
                    final Object[] key = Reference2ObjectArrayMap.this.key;
                    final int max = Reference2ObjectArrayMap.this.size;
                    while (this.pos < max) {
                        action.accept((Object)key[this.pos++]);
                    }
                }
            };
        }
        
        @Override
        public ObjectSpliterator<K> spliterator() {
            return (ObjectSpliterator<K>)new KeySet.KeySetSpliterator(this, 0, Reference2ObjectArrayMap.this.size);
        }
        
        @Override
        public void forEach(final Consumer<? super K> action) {
            final Object[] key = Reference2ObjectArrayMap.this.key;
            for (int i = 0, max = Reference2ObjectArrayMap.this.size; i < max; ++i) {
                action.accept((Object)key[i]);
            }
        }
        
        @Override
        public int size() {
            return Reference2ObjectArrayMap.this.size;
        }
        
        @Override
        public void clear() {
            Reference2ObjectArrayMap.this.clear();
        }
    }
}

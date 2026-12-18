// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Objects;
import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.io.Serializable;

public abstract class AbstractReference2ObjectMap<K, V> extends AbstractReference2ObjectFunction<K, V> implements Reference2ObjectMap<K, V>, Serializable
{
    private static final long serialVersionUID = -4940583368468432370L;
    
    protected AbstractReference2ObjectMap() {
    }
    
    @Override
    public boolean containsKey(final Object k) {
        final ObjectIterator<Entry<K, V>> i = this.reference2ObjectEntrySet().iterator();
        while (i.hasNext()) {
            if (i.next().getKey() == k) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsValue(final Object v) {
        final ObjectIterator<Entry<K, V>> i = this.reference2ObjectEntrySet().iterator();
        while (i.hasNext()) {
            if (i.next().getValue() == v) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }
    
    @Override
    public ReferenceSet<K> keySet() {
        return (ReferenceSet<K>)new AbstractReference2ObjectMap.AbstractReference2ObjectMap$1(this);
    }
    
    @Override
    public ObjectCollection<V> values() {
        return (ObjectCollection<V>)new AbstractReference2ObjectMap.AbstractReference2ObjectMap$2(this);
    }
    
    @Override
    public void putAll(final Map<? extends K, ? extends V> m) {
        if (m instanceof Reference2ObjectMap) {
            final ObjectIterator<Entry<K, V>> i = Reference2ObjectMaps.fastIterator((Reference2ObjectMap<K, V>)(Reference2ObjectMap)m);
            while (i.hasNext()) {
                final Entry<? extends K, ? extends V> e = i.next();
                this.put((K)e.getKey(), (V)e.getValue());
            }
        }
        else {
            int n = m.size();
            final Iterator<? extends Map.Entry<? extends K, ? extends V>> j = m.entrySet().iterator();
            while (n-- != 0) {
                final Map.Entry<? extends K, ? extends V> e2 = (Map.Entry<? extends K, ? extends V>)j.next();
                this.put((K)e2.getKey(), (V)e2.getValue());
            }
        }
    }
    
    @Override
    public int hashCode() {
        int h = 0;
        int n = this.size();
        final ObjectIterator<Entry<K, V>> i = Reference2ObjectMaps.fastIterator((Reference2ObjectMap<K, V>)this);
        while (n-- != 0) {
            h += i.next().hashCode();
        }
        return h;
    }
    
    @Override
    public boolean equals(final Object o) {
        if (o == this) {
            return true;
        }
        if (!(o instanceof Map)) {
            return false;
        }
        final Map<?, ?> m = (Map<?, ?>)o;
        return m.size() == this.size() && this.reference2ObjectEntrySet().containsAll(m.entrySet());
    }
    
    @Override
    public String toString() {
        final StringBuilder s = new StringBuilder();
        final ObjectIterator<Entry<K, V>> i = Reference2ObjectMaps.fastIterator((Reference2ObjectMap<K, V>)this);
        int n = this.size();
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) {
                first = false;
            }
            else {
                s.append(", ");
            }
            final Entry<K, V> e = i.next();
            if (this == e.getKey()) {
                s.append("(this map)");
            }
            else {
                s.append(String.valueOf(e.getKey()));
            }
            s.append("=>");
            if (this == e.getValue()) {
                s.append("(this map)");
            }
            else {
                s.append(String.valueOf(e.getValue()));
            }
        }
        s.append("}");
        return s.toString();
    }
    
    public static class BasicEntry<K, V> implements Entry<K, V>
    {
        protected K key;
        protected V value;
        
        public BasicEntry() {
        }
        
        public BasicEntry(final K key, final V value) {
            this.key = key;
            this.value = value;
        }
        
        @Override
        public K getKey() {
            return this.key;
        }
        
        @Override
        public V getValue() {
            return this.value;
        }
        
        @Override
        public V setValue(final V value) {
            throw new UnsupportedOperationException();
        }
        
        @Override
        public boolean equals(final Object o) {
            if (!(o instanceof Map.Entry)) {
                return false;
            }
            if (o instanceof Entry) {
                final Entry<K, V> e = (Entry<K, V>)o;
                return this.key == e.getKey() && Objects.equals(this.value, e.getValue());
            }
            final Map.Entry<?, ?> e2 = (Map.Entry<?, ?>)o;
            final Object key = e2.getKey();
            final Object value = e2.getValue();
            return this.key == key && Objects.equals(this.value, value);
        }
        
        @Override
        public int hashCode() {
            return System.identityHashCode(this.key) ^ ((this.value == null) ? 0 : this.value.hashCode());
        }
        
        @Override
        public String toString() {
            return this.key + "->" + this.value;
        }
    }
}

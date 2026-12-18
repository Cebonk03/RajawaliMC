// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.objects;

import java.util.Set;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import it.unimi.dsi.fastutil.bytes.ByteCollection;
import java.io.Serializable;

public abstract class AbstractObject2ByteMap<K> extends AbstractObject2ByteFunction<K> implements Object2ByteMap<K>, Serializable
{
    private static final long serialVersionUID = -4940583368468432370L;
    
    protected AbstractObject2ByteMap() {
    }
    
    @Override
    public boolean containsKey(final Object k) {
        final ObjectIterator<Object2ByteMap.Entry<K>> i = this.object2ByteEntrySet().iterator();
        while (i.hasNext()) {
            if (i.next().getKey() == k) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean containsValue(final byte v) {
        final ObjectIterator<Object2ByteMap.Entry<K>> i = this.object2ByteEntrySet().iterator();
        while (i.hasNext()) {
            if (i.next().getByteValue() == v) {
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
    public ObjectSet<K> keySet() {
        return (ObjectSet<K>)new AbstractObject2ByteMap.AbstractObject2ByteMap$1(this);
    }
    
    @Override
    public ByteCollection values() {
        return (ByteCollection)new AbstractObject2ByteMap.AbstractObject2ByteMap$2(this);
    }
    
    @Override
    public void putAll(final Map<? extends K, ? extends Byte> m) {
        if (m instanceof Object2ByteMap) {
            final ObjectIterator<Object2ByteMap.Entry<K>> i = Object2ByteMaps.fastIterator((Object2ByteMap)m);
            while (i.hasNext()) {
                final Object2ByteMap.Entry<? extends K> e = (Object2ByteMap.Entry<? extends K>)i.next();
                this.put((K)e.getKey(), e.getByteValue());
            }
        }
        else {
            int n = m.size();
            final Iterator<? extends Map.Entry<? extends K, ? extends Byte>> j = m.entrySet().iterator();
            while (n-- != 0) {
                final Map.Entry<? extends K, ? extends Byte> e2 = (Map.Entry<? extends K, ? extends Byte>)j.next();
                this.put((K)e2.getKey(), (Byte)e2.getValue());
            }
        }
    }
    
    @Override
    public int hashCode() {
        int h = 0;
        int n = this.size();
        final ObjectIterator<Object2ByteMap.Entry<K>> i = Object2ByteMaps.fastIterator((Object2ByteMap)this);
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
        return m.size() == this.size() && this.object2ByteEntrySet().containsAll(m.entrySet());
    }
    
    @Override
    public String toString() {
        final StringBuilder s = new StringBuilder();
        final ObjectIterator<Object2ByteMap.Entry<K>> i = Object2ByteMaps.fastIterator((Object2ByteMap)this);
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
            final Object2ByteMap.Entry<K> e = (Object2ByteMap.Entry<K>)i.next();
            if (this == e.getKey()) {
                s.append("(this map)");
            }
            else {
                s.append(String.valueOf(e.getKey()));
            }
            s.append("=>");
            s.append(String.valueOf(e.getByteValue()));
        }
        s.append("}");
        return s.toString();
    }
}

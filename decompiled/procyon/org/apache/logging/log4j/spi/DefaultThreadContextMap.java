// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.spi;

import java.util.Objects;
import java.util.HashMap;
import org.apache.logging.log4j.util.TriConsumer;
import org.apache.logging.log4j.util.BiConsumer;
import java.util.Map;
import org.apache.logging.log4j.internal.map.UnmodifiableArrayBackedMap;
import org.apache.logging.log4j.util.PropertiesUtil;
import org.apache.logging.log4j.util.ReadOnlyStringMap;

public class DefaultThreadContextMap implements ThreadContextMap, ReadOnlyStringMap
{
    private static final long serialVersionUID = -2635197170958057849L;
    public static final String INHERITABLE_MAP = "isThreadContextMapInheritable";
    private ThreadLocal<Object[]> localState;
    
    public DefaultThreadContextMap() {
        this(PropertiesUtil.getProperties());
    }
    
    @Deprecated
    public DefaultThreadContextMap(final boolean ignored) {
        this(PropertiesUtil.getProperties());
    }
    
    DefaultThreadContextMap(final PropertiesUtil properties) {
        this.localState = (properties.getBooleanProperty("isThreadContextMapInheritable") ? new InheritableThreadLocal<Object[]>() {
            @Override
            protected Object[] childValue(final Object[] parentValue) {
                return parentValue;
            }
        } : new ThreadLocal<Object[]>());
    }
    
    @Override
    public void put(final String key, final String value) {
        final Object[] state = this.localState.get();
        this.localState.set(UnmodifiableArrayBackedMap.getMap(state).copyAndPut(key, value).getBackingArray());
    }
    
    public void putAll(final Map<String, String> m) {
        final Object[] state = this.localState.get();
        this.localState.set(UnmodifiableArrayBackedMap.getMap(state).copyAndPutAll((Map)m).getBackingArray());
    }
    
    @Override
    public String get(final String key) {
        final Object[] state = this.localState.get();
        return (state == null) ? null : UnmodifiableArrayBackedMap.getMap(state).get((Object)key);
    }
    
    @Override
    public void remove(final String key) {
        final Object[] state = this.localState.get();
        if (state != null) {
            this.localState.set(UnmodifiableArrayBackedMap.getMap(state).copyAndRemove(key).getBackingArray());
        }
    }
    
    public void removeAll(final Iterable<String> keys) {
        final Object[] state = this.localState.get();
        if (state != null) {
            this.localState.set(UnmodifiableArrayBackedMap.getMap(state).copyAndRemoveAll((Iterable)keys).getBackingArray());
        }
    }
    
    @Override
    public void clear() {
        this.localState.remove();
    }
    
    @Override
    public Map<String, String> toMap() {
        return this.getCopy();
    }
    
    @Override
    public boolean containsKey(final String key) {
        final Object[] state = this.localState.get();
        return state != null && UnmodifiableArrayBackedMap.getMap(state).containsKey(key);
    }
    
    @Override
    public <V> void forEach(final BiConsumer<String, ? super V> action) {
        final Object[] state = this.localState.get();
        if (state == null) {
            return;
        }
        UnmodifiableArrayBackedMap.getMap(state).forEach((BiConsumer)action);
    }
    
    @Override
    public <V, S> void forEach(final TriConsumer<String, ? super V, S> action, final S state) {
        final Object[] localState = this.localState.get();
        if (localState == null) {
            return;
        }
        UnmodifiableArrayBackedMap.getMap(localState).forEach((TriConsumer)action, (Object)state);
    }
    
    @Override
    public <V> V getValue(final String key) {
        return (V)this.get(key);
    }
    
    @Override
    public Map<String, String> getCopy() {
        final Object[] state = this.localState.get();
        if (state == null) {
            return new HashMap<String, String>(0);
        }
        return new HashMap<String, String>((Map<? extends String, ? extends String>)UnmodifiableArrayBackedMap.getMap(state));
    }
    
    @Override
    public Map<String, String> getImmutableMapOrNull() {
        final Object[] state = this.localState.get();
        return (Map<String, String>)((state == null) ? null : UnmodifiableArrayBackedMap.getMap(state));
    }
    
    @Override
    public boolean isEmpty() {
        return this.size() == 0;
    }
    
    @Override
    public int size() {
        final Object[] state = this.localState.get();
        return UnmodifiableArrayBackedMap.getMap(state).size();
    }
    
    @Override
    public String toString() {
        final Object[] state = this.localState.get();
        return (state == null) ? "{}" : UnmodifiableArrayBackedMap.getMap(state).toString();
    }
    
    @Override
    public int hashCode() {
        return this.toMap().hashCode();
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (obj instanceof ReadOnlyStringMap) {
            if (this.size() != ((ReadOnlyStringMap)obj).size()) {
                return false;
            }
            obj = ((ReadOnlyStringMap)obj).toMap();
        }
        if (!(obj instanceof ThreadContextMap)) {
            return false;
        }
        final ThreadContextMap other = (ThreadContextMap)obj;
        final Map<String, String> map = (Map<String, String>)UnmodifiableArrayBackedMap.getMap((Object[])this.localState.get());
        final Map<String, String> otherMap = other.getImmutableMapOrNull();
        return Objects.equals(map, otherMap);
    }
}

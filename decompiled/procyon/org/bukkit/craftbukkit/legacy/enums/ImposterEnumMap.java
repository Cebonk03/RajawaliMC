// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.legacy.enums;

import java.util.Collection;
import java.util.Set;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.EnumMap;
import java.util.Map;
import java.util.AbstractMap;

public class ImposterEnumMap extends AbstractMap<Object, Object>
{
    private final Class<?> objectClass;
    private final Map map;
    
    public ImposterEnumMap(final Class<?> objectClass) {
        this.objectClass = objectClass;
        this.map = getMap(objectClass);
    }
    
    public ImposterEnumMap(final EnumMap enumMap) {
        this.objectClass = DummyEnum.class;
        this.map = enumMap.clone();
    }
    
    public ImposterEnumMap(final Map map) {
        if (map instanceof ImposterEnumMap) {
            this.objectClass = ((ImposterEnumMap)map).objectClass;
            this.map = getMap(this.objectClass);
        }
        else {
            this.objectClass = DummyEnum.class;
            this.map = new TreeMap();
        }
        this.map.putAll(map);
    }
    
    private static Map getMap(final Class<?> objectClass) {
        if (objectClass.isEnum()) {
            return new EnumMap(objectClass);
        }
        return new HashMap();
    }
    
    @Override
    public int size() {
        return this.map.size();
    }
    
    @Override
    public boolean containsValue(final Object value) {
        return this.map.containsValue(value);
    }
    
    @Override
    public boolean containsKey(final Object key) {
        return this.map.containsKey(key);
    }
    
    @Override
    public Object get(final Object key) {
        return this.map.get(key);
    }
    
    @Override
    public Object put(final Object key, final Object value) {
        this.typeCheck(key);
        return this.map.put(key, value);
    }
    
    @Override
    public Object remove(final Object key) {
        return this.map.remove(key);
    }
    
    @Override
    public void putAll(final Map<?, ?> m) {
        if (this.map instanceof EnumMap) {
            this.map.putAll(m);
        }
        super.putAll(m);
    }
    
    @Override
    public void clear() {
        this.map.clear();
    }
    
    @Override
    public Set<Object> keySet() {
        return this.map.keySet();
    }
    
    @Override
    public Collection<Object> values() {
        return this.map.values();
    }
    
    @Override
    public Set<Map.Entry<Object, Object>> entrySet() {
        return this.map.entrySet();
    }
    
    @Override
    public boolean equals(final Object o) {
        return this.map.equals(o);
    }
    
    @Override
    public int hashCode() {
        return this.map.hashCode();
    }
    
    public ImposterEnumMap clone() {
        final ImposterEnumMap enumMap = new ImposterEnumMap(this.objectClass);
        enumMap.putAll(this.map);
        return enumMap;
    }
    
    private void typeCheck(final Object object) {
        if (this.objectClass != DummyEnum.class && !this.objectClass.isAssignableFrom(object.getClass())) {
            throw new ClassCastException(String.valueOf(object.getClass()) + " != " + String.valueOf(this.objectClass));
        }
    }
}

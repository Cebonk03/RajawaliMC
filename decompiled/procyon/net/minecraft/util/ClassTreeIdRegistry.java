// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

public class ClassTreeIdRegistry
{
    public static final int NO_ID_VALUE = -1;
    private final Object2IntMap<Class<?>> classToLastIdCache;
    
    public ClassTreeIdRegistry() {
        this.classToLastIdCache = Util.make(new Object2IntOpenHashMap(), map -> map.defaultReturnValue(-1));
    }
    
    public int getLastIdFor(final Class<?> clazz) {
        final int _int = this.classToLastIdCache.getInt(clazz);
        if (_int != -1) {
            return _int;
        }
        Class<?> clazz2 = clazz;
        while ((clazz2 = clazz2.getSuperclass()) != Object.class) {
            final int _int2 = this.classToLastIdCache.getInt(clazz2);
            if (_int2 != -1) {
                return _int2;
            }
        }
        return -1;
    }
    
    public int getCount(final Class<?> clazz) {
        return this.getLastIdFor(clazz) + 1;
    }
    
    public int define(final Class<?> clazz) {
        final int lastIdFor = this.getLastIdFor(clazz);
        final int i = (lastIdFor == -1) ? 0 : (lastIdFor + 1);
        this.classToLastIdCache.put(clazz, i);
        return i;
    }
}

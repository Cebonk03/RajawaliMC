// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.core;

public interface IdMap<T> extends Iterable<T>
{
    public static final int DEFAULT = -1;
    
    int getId(final T p0);
    
    T byId(final int p0);
    
    default T byIdOrThrow(final int id) {
        final T object = this.byId(id);
        if (object == null) {
            throw new IllegalArgumentException("No value with id " + id);
        }
        return object;
    }
    
    default int getIdOrThrow(final T value) {
        final int id = this.getId(value);
        if (id == -1) {
            throw new IllegalArgumentException("Can't find id for '" + String.valueOf(value) + "' in map " + String.valueOf(this));
        }
        return id;
    }
    
    int size();
}

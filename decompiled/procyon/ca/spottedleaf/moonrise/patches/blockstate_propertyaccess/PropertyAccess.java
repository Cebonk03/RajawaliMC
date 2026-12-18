// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.blockstate_propertyaccess;

public interface PropertyAccess<T>
{
    int moonrise$getId();
    
    int moonrise$getIdFor(final T p0);
    
    T moonrise$getById(final int p0);
    
    void moonrise$setById(final T[] p0);
}

// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.types;

public interface TypeUtil<T>
{
    ListType createEmptyList();
    
    MapType createEmptyMap();
    
    default Object convertFromBaseToGeneric(final T input, final TypeUtil<?> to) {
        return this.convertTo(this.baseToGeneric(input), to);
    }
    
    default <D> D convertBaseToBase(final T input, final TypeUtil<D> to) {
        return to.genericToBase(this.convertFromBaseToGeneric(input, to));
    }
    
    default <D> D convertGenericToBase(final Object valueGeneric, final TypeUtil<D> to) {
        return to.genericToBase(this.convertTo(valueGeneric, to));
    }
    
    Object convertTo(final Object p0, final TypeUtil<?> p1);
    
    Object baseToGeneric(final T p0);
    
    T genericToBase(final Object p0);
}

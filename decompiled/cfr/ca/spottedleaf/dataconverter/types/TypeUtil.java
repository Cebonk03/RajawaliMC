/*
 * Decompiled with CFR 0.152.
 */
package ca.spottedleaf.dataconverter.types;

import ca.spottedleaf.dataconverter.types.ListType;
import ca.spottedleaf.dataconverter.types.MapType;

public interface TypeUtil<T> {
    public ListType createEmptyList();

    public MapType createEmptyMap();

    default public Object convertFromBaseToGeneric(T input, TypeUtil<?> to) {
        return this.convertTo(this.baseToGeneric(input), to);
    }

    default public <D> D convertBaseToBase(T input, TypeUtil<D> to) {
        return to.genericToBase(this.convertFromBaseToGeneric(input, to));
    }

    default public <D> D convertGenericToBase(Object valueGeneric, TypeUtil<D> to) {
        return to.genericToBase(this.convertTo(valueGeneric, to));
    }

    public Object convertTo(Object var1, TypeUtil<?> var2);

    public Object baseToGeneric(T var1);

    public T genericToBase(Object var1);
}


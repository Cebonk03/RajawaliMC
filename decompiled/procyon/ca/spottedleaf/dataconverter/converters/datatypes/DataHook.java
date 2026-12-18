// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataHook<T, R>
{
    R preHook(final T p0, final long p1, final long p2);
    
    R postHook(final T p0, final long p1, final long p2);
}

// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.dataconverter.converters.datatypes;

public interface DataWalker<T>
{
    public static final DataWalker<?> NO_OP = (data, fromVersion, toVersion) -> null;
    
    default <T> DataWalker<T> noOp() {
        return (DataWalker<T>)DataWalker.NO_OP;
    }
    
    T walk(final T p0, final long p1, final long p2);
}

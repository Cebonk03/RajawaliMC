// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util;

public interface BooleanSupplier
{
    public static final BooleanSupplier FALSE_SUPPLIER = new BooleanSupplier.BooleanSupplier$1();
    public static final BooleanSupplier TRUE_SUPPLIER = new BooleanSupplier.BooleanSupplier$2();
    
    boolean get() throws Exception;
}

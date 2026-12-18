// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util;

public interface UncheckedBooleanSupplier extends BooleanSupplier
{
    public static final UncheckedBooleanSupplier FALSE_SUPPLIER = new UncheckedBooleanSupplier.UncheckedBooleanSupplier$1();
    public static final UncheckedBooleanSupplier TRUE_SUPPLIER = new UncheckedBooleanSupplier.UncheckedBooleanSupplier$2();
    
    boolean get();
}

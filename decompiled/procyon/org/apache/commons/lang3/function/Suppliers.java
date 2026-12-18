// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3.function;

import java.util.function.Supplier;

public class Suppliers
{
    private static Supplier NUL;
    
    public static <T> T get(final Supplier<T> supplier) {
        return (supplier == null) ? null : supplier.get();
    }
    
    public static <T> Supplier<T> nul() {
        return Suppliers.NUL;
    }
    
    @Deprecated
    public Suppliers() {
    }
    
    static {
        Suppliers.NUL = (() -> null);
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.util;

import java.util.Iterator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class NativeCodeLoader<T> implements Supplier<T>
{
    private final Variant<T> selected;
    static final BooleanSupplier ALWAYS;
    
    NativeCodeLoader(final List<Variant<T>> variants) {
        this.selected = getVariant(variants);
    }
    
    @Override
    public T get() {
        return this.selected.constructed;
    }
    
    private static <T> Variant<T> getVariant(final List<Variant<T>> variants) {
        for (final Variant<T> variant : variants) {
            final T got = variant.get();
            if (got == null) {
                continue;
            }
            return variant;
        }
        throw new IllegalArgumentException("Can't find any suitable variants");
    }
    
    public String getLoadedVariant() {
        return this.selected.name;
    }
    
    static {
        ALWAYS = (() -> true);
    }
    
    static class Variant<T>
    {
        private Status status;
        private final Runnable setup;
        private final String name;
        private final Supplier<T> object;
        private T constructed;
        
        Variant(final BooleanSupplier possiblyAvailable, final Runnable setup, final String name, final T object) {
            this(possiblyAvailable, setup, name, () -> object);
        }
        
        Variant(final BooleanSupplier possiblyAvailable, final Runnable setup, final String name, final Supplier<T> object) {
            this.status = (possiblyAvailable.getAsBoolean() ? Status.POSSIBLY_AVAILABLE : Status.NOT_AVAILABLE);
            this.setup = setup;
            this.name = name;
            this.object = object;
        }
        
        public T get() {
            if (this.status == Status.NOT_AVAILABLE || this.status == Status.SETUP_FAILURE) {
                return null;
            }
            if (this.status == Status.POSSIBLY_AVAILABLE) {
                try {
                    this.setup.run();
                    this.constructed = this.object.get();
                    this.status = Status.SETUP;
                }
                catch (final Exception e) {
                    this.status = Status.SETUP_FAILURE;
                    return null;
                }
            }
            return this.constructed;
        }
    }
    
    private enum Status
    {
        NOT_AVAILABLE, 
        POSSIBLY_AVAILABLE, 
        SETUP, 
        SETUP_FAILURE;
    }
}

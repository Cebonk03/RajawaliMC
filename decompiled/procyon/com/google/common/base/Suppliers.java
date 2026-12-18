// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.Objects;
import java.io.IOException;
import java.io.ObjectInputStream;
import com.google.common.annotations.VisibleForTesting;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.io.Serializable;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Suppliers
{
    private Suppliers() {
    }
    
    public static <F, T> Supplier<T> compose(final Function<? super F, T> function, final Supplier<F> supplier) {
        return (Supplier<T>)new Suppliers.SupplierComposition((Function)function, (Supplier)supplier);
    }
    
    public static <T> Supplier<T> memoize(final Supplier<T> delegate) {
        if (delegate instanceof NonSerializableMemoizingSupplier || delegate instanceof MemoizingSupplier) {
            return delegate;
        }
        return (delegate instanceof Serializable) ? new MemoizingSupplier<T>((Supplier<Object>)delegate) : new NonSerializableMemoizingSupplier<T>((Supplier<Object>)delegate);
    }
    
    public static <T> Supplier<T> memoizeWithExpiration(final Supplier<T> delegate, final long duration, final TimeUnit unit) {
        Preconditions.checkNotNull(delegate);
        Preconditions.checkArgument(duration > 0L, "duration (%s %s) must be > 0", duration, unit);
        return (Supplier<T>)new Suppliers.ExpiringMemoizingSupplier((Supplier)delegate, unit.toNanos(duration));
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @IgnoreJRERequirement
    public static <T> Supplier<T> memoizeWithExpiration(final Supplier<T> delegate, final Duration duration) {
        Preconditions.checkNotNull(delegate);
        Preconditions.checkArgument(!duration.isNegative() && !duration.isZero(), "duration (%s) must be > 0", duration);
        return (Supplier<T>)new Suppliers.ExpiringMemoizingSupplier((Supplier)delegate, Internal.toNanosSaturated(duration));
    }
    
    public static <T> Supplier<T> ofInstance(@ParametricNullness final T instance) {
        return new SupplierOfInstance<T>(instance);
    }
    
    @J2ktIncompatible
    public static <T> Supplier<T> synchronizedSupplier(final Supplier<T> delegate) {
        return (Supplier<T>)new Suppliers.ThreadSafeSupplier((Supplier)delegate);
    }
    
    public static <T> Function<Supplier<T>, T> supplierFunction() {
        final Suppliers.SupplierFunction<T> sf = (Suppliers.SupplierFunction<T>)Suppliers.SupplierFunctionImpl.INSTANCE;
        return (Function<Supplier<T>, T>)sf;
    }
    
    @VisibleForTesting
    static final class MemoizingSupplier<T> implements Supplier<T>, Serializable
    {
        private transient Object lock;
        final Supplier<T> delegate;
        transient volatile boolean initialized;
        transient T value;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        MemoizingSupplier(final Supplier<T> delegate) {
            this.lock = new Object();
            this.delegate = Preconditions.checkNotNull(delegate);
        }
        
        @ParametricNullness
        @Override
        public T get() {
            if (!this.initialized) {
                synchronized (this.lock) {
                    if (!this.initialized) {
                        final T t = this.delegate.get();
                        this.value = t;
                        this.initialized = true;
                        return t;
                    }
                }
            }
            return NullnessCasts.uncheckedCastNullableTToT(this.value);
        }
        
        @Override
        public String toString() {
            return "Suppliers.memoize(" + (this.initialized ? ("<supplier that returned " + this.value + ">") : this.delegate) + ")";
        }
        
        @GwtIncompatible
        @J2ktIncompatible
        private void readObject(final ObjectInputStream in) throws IOException, ClassNotFoundException {
            in.defaultReadObject();
            this.lock = new Object();
        }
    }
    
    private static final class NonSerializableMemoizingSupplier<T> implements Supplier<T>
    {
        private final Object lock;
        private static final Supplier<Void> SUCCESSFULLY_COMPUTED;
        private volatile Supplier<T> delegate;
        private T value;
        
        NonSerializableMemoizingSupplier(final Supplier<T> delegate) {
            this.lock = new Object();
            this.delegate = Preconditions.checkNotNull(delegate);
        }
        
        @ParametricNullness
        @Override
        public T get() {
            if (this.delegate != NonSerializableMemoizingSupplier.SUCCESSFULLY_COMPUTED) {
                synchronized (this.lock) {
                    if (this.delegate != NonSerializableMemoizingSupplier.SUCCESSFULLY_COMPUTED) {
                        final T t = this.delegate.get();
                        this.value = t;
                        this.delegate = (Supplier<T>)NonSerializableMemoizingSupplier.SUCCESSFULLY_COMPUTED;
                        return t;
                    }
                }
            }
            return NullnessCasts.uncheckedCastNullableTToT(this.value);
        }
        
        @Override
        public String toString() {
            final Supplier<T> delegate = this.delegate;
            return "Suppliers.memoize(" + ((delegate == NonSerializableMemoizingSupplier.SUCCESSFULLY_COMPUTED) ? ("<supplier that returned " + this.value + ">") : delegate) + ")";
        }
        
        static {
            SUCCESSFULLY_COMPUTED = (() -> {
                throw new IllegalStateException();
            });
        }
    }
    
    private static final class SupplierOfInstance<T> implements Supplier<T>, Serializable
    {
        @ParametricNullness
        final T instance;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        SupplierOfInstance(@ParametricNullness final T instance) {
            this.instance = instance;
        }
        
        @ParametricNullness
        @Override
        public T get() {
            return this.instance;
        }
        
        @Override
        public boolean equals(final Object obj) {
            if (obj instanceof SupplierOfInstance) {
                final SupplierOfInstance<?> that = (SupplierOfInstance<?>)obj;
                return Objects.equals(this.instance, that.instance);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return Objects.hash(this.instance);
        }
        
        @Override
        public String toString() {
            return "Suppliers.ofInstance(" + this.instance + ")";
        }
    }
}

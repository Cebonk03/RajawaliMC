// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import java.util.concurrent.locks.Lock;

final class LazyUtil
{
    private static final Object NULL;
    
    static Object wrapNull(final Object value) {
        return (value == null) ? LazyUtil.NULL : value;
    }
    
    static <T> T unwrapNull(final Object value) {
        return (value == LazyUtil.NULL) ? null : Cast.cast(value);
    }
    
    static {
        NULL = new Object() {
            @Override
            public String toString() {
                return "null";
            }
        };
    }
    
    static class SafeLazy<T> implements Lazy<T>
    {
        private final Lock lock;
        private final Supplier<T> supplier;
        private volatile Object value;
        
        SafeLazy(final Supplier<T> supplier) {
            this.lock = new ReentrantLock();
            this.supplier = supplier;
        }
        
        @Override
        public T value() {
            Object value = this.value;
            if (value == null) {
                this.lock.lock();
                try {
                    value = this.value;
                    if (value == null) {
                        value = this.supplier.get();
                        this.value = LazyUtil.wrapNull(value);
                    }
                }
                finally {
                    this.lock.unlock();
                }
            }
            return LazyUtil.unwrapNull(value);
        }
        
        @Override
        public void set(final T newValue) {
            this.value = newValue;
        }
        
        public void reset() {
            this.value = null;
        }
        
        @Override
        public boolean isInitialized() {
            return this.value != null;
        }
        
        @Override
        public String toString() {
            return this.isInitialized() ? String.valueOf(this.value) : "Lazy value not initialized";
        }
    }
}

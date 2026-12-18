// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.util;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.Lock;
import java.util.function.BooleanSupplier;

public class LazyBoolean implements BooleanSupplier
{
    private final BooleanSupplier supplier;
    private final Lock lock;
    private volatile boolean initialized;
    private volatile boolean value;
    
    public LazyBoolean(final BooleanSupplier supplier) {
        this.lock = new ReentrantLock();
        this.supplier = supplier;
    }
    
    @Override
    public boolean getAsBoolean() {
        boolean uninitialized = !this.initialized;
        boolean value = this.value;
        if (uninitialized) {
            this.lock.lock();
            try {
                uninitialized = !this.initialized;
                if (uninitialized) {
                    value = (this.value = this.supplier.getAsBoolean());
                    this.initialized = true;
                }
            }
            finally {
                this.lock.unlock();
            }
        }
        return value;
    }
    
    public void setAsBoolean(final boolean b) {
        this.lock.lock();
        try {
            this.initialized = false;
            this.value = b;
            this.initialized = true;
        }
        finally {
            this.lock.unlock();
        }
    }
    
    public void reset() {
        this.initialized = false;
    }
}

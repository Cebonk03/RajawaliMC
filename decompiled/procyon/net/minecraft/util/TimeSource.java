// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.LongSupplier;
import java.util.concurrent.TimeUnit;

@FunctionalInterface
public interface TimeSource
{
    long get(final TimeUnit p0);
    
    public interface NanoTimeSource extends TimeSource, LongSupplier
    {
        default long get(final TimeUnit unit) {
            return unit.convert(this.getAsLong(), TimeUnit.NANOSECONDS);
        }
    }
}

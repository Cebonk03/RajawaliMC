// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util.internal;

import io.netty.util.IllegalReferenceCountException;
import io.netty.util.ReferenceCounted;

public abstract class ReferenceCountUpdater<T extends ReferenceCounted>
{
    protected ReferenceCountUpdater() {
    }
    
    protected abstract void safeInitializeRawRefCnt(final T p0, final int p1);
    
    protected abstract int getAndAddRawRefCnt(final T p0, final int p1);
    
    protected abstract int getRawRefCnt(final T p0);
    
    protected abstract int getAcquireRawRefCnt(final T p0);
    
    protected abstract void setReleaseRawRefCnt(final T p0, final int p1);
    
    protected abstract boolean casRawRefCnt(final T p0, final int p1, final int p2);
    
    public final int initialValue() {
        return 2;
    }
    
    public final void setInitialValue(final T instance) {
        this.safeInitializeRawRefCnt(instance, this.initialValue());
    }
    
    private static int realRefCnt(final int rawCnt) {
        return (rawCnt != 2 && rawCnt != 4 && (rawCnt & 0x1) != 0x0) ? 0 : (rawCnt >>> 1);
    }
    
    private static int toLiveRealRefCnt(final int rawCnt, final int decrement) {
        if (rawCnt == 2 || rawCnt == 4 || (rawCnt & 0x1) == 0x0) {
            return rawCnt >>> 1;
        }
        throw new IllegalReferenceCountException(0, -decrement);
    }
    
    public final int refCnt(final T instance) {
        return realRefCnt(this.getAcquireRawRefCnt(instance));
    }
    
    public final boolean isLiveNonVolatile(final T instance) {
        final int rawCnt = this.getRawRefCnt(instance);
        return rawCnt == 2 || rawCnt == 4 || rawCnt == 6 || rawCnt == 8 || (rawCnt & 0x1) == 0x0;
    }
    
    public final void setRefCnt(final T instance, final int refCnt) {
        final int rawRefCnt = (refCnt > 0) ? (refCnt << 1) : 1;
        this.setReleaseRawRefCnt(instance, rawRefCnt);
    }
    
    public final void resetRefCnt(final T instance) {
        this.setReleaseRawRefCnt(instance, this.initialValue());
    }
    
    public final T retain(final T instance) {
        return this.retain0(instance, 1, 2);
    }
    
    public final T retain(final T instance, final int increment) {
        final int rawIncrement = ObjectUtil.checkPositive(increment, "increment") << 1;
        return this.retain0(instance, increment, rawIncrement);
    }
    
    private T retain0(final T instance, final int increment, final int rawIncrement) {
        final int oldRef = this.getAndAddRawRefCnt(instance, rawIncrement);
        if (oldRef != 2 && oldRef != 4 && (oldRef & 0x1) != 0x0) {
            throw new IllegalReferenceCountException(0, increment);
        }
        if ((oldRef <= 0 && oldRef + rawIncrement >= 0) || (oldRef >= 0 && oldRef + rawIncrement < oldRef)) {
            this.getAndAddRawRefCnt(instance, -rawIncrement);
            throw new IllegalReferenceCountException(realRefCnt(oldRef), increment);
        }
        return instance;
    }
    
    public final boolean release(final T instance) {
        final int rawCnt = this.getRawRefCnt(instance);
        return (rawCnt == 2) ? (this.tryFinalRelease0(instance, 2) || this.retryRelease0(instance, 1)) : this.nonFinalRelease0(instance, 1, rawCnt, toLiveRealRefCnt(rawCnt, 1));
    }
    
    public final boolean release(final T instance, final int decrement) {
        final int rawCnt = this.getRawRefCnt(instance);
        final int realCnt = toLiveRealRefCnt(rawCnt, ObjectUtil.checkPositive(decrement, "decrement"));
        return (decrement == realCnt) ? (this.tryFinalRelease0(instance, rawCnt) || this.retryRelease0(instance, decrement)) : this.nonFinalRelease0(instance, decrement, rawCnt, realCnt);
    }
    
    private boolean tryFinalRelease0(final T instance, final int expectRawCnt) {
        return this.casRawRefCnt(instance, expectRawCnt, 1);
    }
    
    private boolean nonFinalRelease0(final T instance, final int decrement, final int rawCnt, final int realCnt) {
        return (decrement >= realCnt || !this.casRawRefCnt(instance, rawCnt, rawCnt - (decrement << 1))) && this.retryRelease0(instance, decrement);
    }
    
    private boolean retryRelease0(final T instance, final int decrement) {
        while (true) {
            final int rawCnt = this.getRawRefCnt(instance);
            final int realCnt = toLiveRealRefCnt(rawCnt, decrement);
            if (decrement == realCnt) {
                if (this.tryFinalRelease0(instance, rawCnt)) {
                    return true;
                }
            }
            else {
                if (decrement >= realCnt) {
                    throw new IllegalReferenceCountException(realCnt, -decrement);
                }
                if (this.casRawRefCnt(instance, rawCnt, rawCnt - (decrement << 1))) {
                    return false;
                }
            }
            Thread.yield();
        }
    }
    
    public static <T extends ReferenceCounted> UpdaterType updaterTypeOf(final Class<T> clz, final String fieldName) {
        final long fieldOffset = getUnsafeOffset(clz, fieldName);
        if (fieldOffset >= 0L) {
            return UpdaterType.Unsafe;
        }
        if (PlatformDependent.hasVarHandle()) {
            return UpdaterType.VarHandle;
        }
        return UpdaterType.Atomic;
    }
    
    public static long getUnsafeOffset(final Class<? extends ReferenceCounted> clz, final String fieldName) {
        try {
            if (PlatformDependent.hasUnsafe()) {
                return PlatformDependent.objectFieldOffset(clz.getDeclaredField(fieldName));
            }
        }
        catch (final Throwable t) {}
        return -1L;
    }
    
    public enum UpdaterType
    {
        Unsafe, 
        VarHandle, 
        Atomic;
    }
}

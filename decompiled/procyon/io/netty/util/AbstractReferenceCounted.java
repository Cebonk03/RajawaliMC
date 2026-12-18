// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.util;

import java.lang.invoke.VarHandle;
import io.netty.util.internal.VarHandleReferenceCountUpdater;
import io.netty.util.internal.PlatformDependent;
import java.lang.invoke.MethodHandles;
import io.netty.util.internal.UnsafeReferenceCountUpdater;
import io.netty.util.internal.AtomicReferenceCountUpdater;
import io.netty.util.internal.ReferenceCountUpdater;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;

public abstract class AbstractReferenceCounted implements ReferenceCounted
{
    private static final long REFCNT_FIELD_OFFSET;
    private static final AtomicIntegerFieldUpdater<AbstractReferenceCounted> AIF_UPDATER;
    private static final Object REFCNT_FIELD_VH;
    private static final ReferenceCountUpdater<AbstractReferenceCounted> updater;
    private volatile int refCnt;
    
    public AbstractReferenceCounted() {
        this.refCnt = AbstractReferenceCounted.updater.initialValue();
    }
    
    @Override
    public int refCnt() {
        return AbstractReferenceCounted.updater.refCnt(this);
    }
    
    protected final void setRefCnt(final int refCnt) {
        AbstractReferenceCounted.updater.setRefCnt(this, refCnt);
    }
    
    @Override
    public ReferenceCounted retain() {
        return AbstractReferenceCounted.updater.retain(this);
    }
    
    @Override
    public ReferenceCounted retain(final int increment) {
        return AbstractReferenceCounted.updater.retain(this, increment);
    }
    
    @Override
    public ReferenceCounted touch() {
        return this.touch(null);
    }
    
    @Override
    public boolean release() {
        return this.handleRelease(AbstractReferenceCounted.updater.release(this));
    }
    
    @Override
    public boolean release(final int decrement) {
        return this.handleRelease(AbstractReferenceCounted.updater.release(this, decrement));
    }
    
    private boolean handleRelease(final boolean result) {
        if (result) {
            this.deallocate();
        }
        return result;
    }
    
    protected abstract void deallocate();
    
    static {
        final ReferenceCountUpdater.UpdaterType updaterType = ReferenceCountUpdater.updaterTypeOf(AbstractReferenceCounted.class, "refCnt");
        switch (updaterType) {
            case Atomic: {
                AIF_UPDATER = AtomicIntegerFieldUpdater.newUpdater(AbstractReferenceCounted.class, "refCnt");
                REFCNT_FIELD_OFFSET = -1L;
                REFCNT_FIELD_VH = null;
                updater = new AtomicReferenceCountUpdater<AbstractReferenceCounted>() {
                    @Override
                    protected AtomicIntegerFieldUpdater<AbstractReferenceCounted> updater() {
                        return AbstractReferenceCounted.AIF_UPDATER;
                    }
                };
                break;
            }
            case Unsafe: {
                AIF_UPDATER = null;
                REFCNT_FIELD_OFFSET = ReferenceCountUpdater.getUnsafeOffset(AbstractReferenceCounted.class, "refCnt");
                REFCNT_FIELD_VH = null;
                updater = new UnsafeReferenceCountUpdater<AbstractReferenceCounted>() {
                    @Override
                    protected long refCntFieldOffset() {
                        return AbstractReferenceCounted.REFCNT_FIELD_OFFSET;
                    }
                };
                break;
            }
            case VarHandle: {
                AIF_UPDATER = null;
                REFCNT_FIELD_OFFSET = -1L;
                REFCNT_FIELD_VH = PlatformDependent.findVarHandleOfIntField(MethodHandles.lookup(), AbstractReferenceCounted.class, "refCnt");
                updater = new VarHandleReferenceCountUpdater<AbstractReferenceCounted>() {
                    @Override
                    protected VarHandle varHandle() {
                        return (VarHandle)AbstractReferenceCounted.REFCNT_FIELD_VH;
                    }
                };
                break;
            }
            default: {
                throw new Error("Unexpected updater type for AbstractReferenceCounted: " + updaterType);
            }
        }
    }
}

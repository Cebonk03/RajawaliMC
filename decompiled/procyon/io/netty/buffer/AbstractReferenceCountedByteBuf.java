// 
// Decompiled by Procyon v0.6.0
// 

package io.netty.buffer;

import java.lang.invoke.VarHandle;
import io.netty.util.internal.VarHandleReferenceCountUpdater;
import io.netty.util.internal.PlatformDependent;
import java.lang.invoke.MethodHandles;
import io.netty.util.internal.UnsafeReferenceCountUpdater;
import io.netty.util.internal.AtomicReferenceCountUpdater;
import io.netty.util.ReferenceCounted;
import io.netty.util.internal.ReferenceCountUpdater;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;

public abstract class AbstractReferenceCountedByteBuf extends AbstractByteBuf
{
    private static final long REFCNT_FIELD_OFFSET;
    private static final AtomicIntegerFieldUpdater<AbstractReferenceCountedByteBuf> AIF_UPDATER;
    private static final Object REFCNT_FIELD_VH;
    private static final ReferenceCountUpdater<AbstractReferenceCountedByteBuf> updater;
    private volatile int refCnt;
    
    protected AbstractReferenceCountedByteBuf(final int maxCapacity) {
        super(maxCapacity);
        AbstractReferenceCountedByteBuf.updater.setInitialValue(this);
    }
    
    @Override
    boolean isAccessible() {
        return AbstractReferenceCountedByteBuf.updater.isLiveNonVolatile(this);
    }
    
    @Override
    public int refCnt() {
        return AbstractReferenceCountedByteBuf.updater.refCnt(this);
    }
    
    protected final void setRefCnt(final int refCnt) {
        AbstractReferenceCountedByteBuf.updater.setRefCnt(this, refCnt);
    }
    
    protected final void resetRefCnt() {
        AbstractReferenceCountedByteBuf.updater.resetRefCnt(this);
    }
    
    @Override
    public ByteBuf retain() {
        return AbstractReferenceCountedByteBuf.updater.retain(this);
    }
    
    @Override
    public ByteBuf retain(final int increment) {
        return AbstractReferenceCountedByteBuf.updater.retain(this, increment);
    }
    
    @Override
    public ByteBuf touch() {
        return this;
    }
    
    @Override
    public ByteBuf touch(final Object hint) {
        return this;
    }
    
    @Override
    public boolean release() {
        return this.handleRelease(AbstractReferenceCountedByteBuf.updater.release(this));
    }
    
    @Override
    public boolean release(final int decrement) {
        return this.handleRelease(AbstractReferenceCountedByteBuf.updater.release(this, decrement));
    }
    
    private boolean handleRelease(final boolean result) {
        if (result) {
            this.deallocate();
        }
        return result;
    }
    
    protected abstract void deallocate();
    
    static {
        final ReferenceCountUpdater.UpdaterType updaterType = ReferenceCountUpdater.updaterTypeOf(AbstractReferenceCountedByteBuf.class, "refCnt");
        switch (updaterType) {
            case Atomic: {
                AIF_UPDATER = AtomicIntegerFieldUpdater.newUpdater(AbstractReferenceCountedByteBuf.class, "refCnt");
                REFCNT_FIELD_OFFSET = -1L;
                REFCNT_FIELD_VH = null;
                updater = new AtomicReferenceCountUpdater<AbstractReferenceCountedByteBuf>() {
                    @Override
                    protected AtomicIntegerFieldUpdater<AbstractReferenceCountedByteBuf> updater() {
                        return AbstractReferenceCountedByteBuf.AIF_UPDATER;
                    }
                };
                break;
            }
            case Unsafe: {
                AIF_UPDATER = null;
                REFCNT_FIELD_OFFSET = ReferenceCountUpdater.getUnsafeOffset(AbstractReferenceCountedByteBuf.class, "refCnt");
                REFCNT_FIELD_VH = null;
                updater = new UnsafeReferenceCountUpdater<AbstractReferenceCountedByteBuf>() {
                    @Override
                    protected long refCntFieldOffset() {
                        return AbstractReferenceCountedByteBuf.REFCNT_FIELD_OFFSET;
                    }
                };
                break;
            }
            case VarHandle: {
                AIF_UPDATER = null;
                REFCNT_FIELD_OFFSET = -1L;
                REFCNT_FIELD_VH = PlatformDependent.findVarHandleOfIntField(MethodHandles.lookup(), AbstractReferenceCountedByteBuf.class, "refCnt");
                updater = new VarHandleReferenceCountUpdater<AbstractReferenceCountedByteBuf>() {
                    @Override
                    protected VarHandle varHandle() {
                        return (VarHandle)AbstractReferenceCountedByteBuf.REFCNT_FIELD_VH;
                    }
                };
                break;
            }
            default: {
                throw new Error("Unexpected updater type for AbstractReferenceCountedByteBuf: " + updaterType);
            }
        }
    }
}

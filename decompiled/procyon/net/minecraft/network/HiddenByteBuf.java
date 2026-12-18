// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.ByteBuf;
import io.netty.util.ReferenceCounted;

record HiddenByteBuf(ByteBuf contents) implements ReferenceCounted {
    public HiddenByteBuf(final ByteBuf contents) {
        this.contents = ByteBufUtil.ensureAccessible(contents);
    }
    
    public static Object pack(final Object object) {
        Object o;
        if (object instanceof final ByteBuf byteBuf) {
            o = new HiddenByteBuf(byteBuf);
        }
        else {
            o = object;
        }
        return o;
    }
    
    public static Object unpack(final Object object) {
        Object ensureAccessible;
        if (object instanceof final HiddenByteBuf hiddenByteBuf) {
            ensureAccessible = ByteBufUtil.ensureAccessible(hiddenByteBuf.contents);
        }
        else {
            ensureAccessible = object;
        }
        return ensureAccessible;
    }
    
    @Override
    public int refCnt() {
        return this.contents.refCnt();
    }
    
    @Override
    public HiddenByteBuf retain() {
        this.contents.retain();
        return this;
    }
    
    @Override
    public HiddenByteBuf retain(final int increment) {
        this.contents.retain(increment);
        return this;
    }
    
    @Override
    public HiddenByteBuf touch() {
        this.contents.touch();
        return this;
    }
    
    @Override
    public HiddenByteBuf touch(final Object hint) {
        this.contents.touch(hint);
        return this;
    }
    
    @Override
    public boolean release() {
        return this.contents.release();
    }
    
    @Override
    public boolean release(final int decrement) {
        return this.contents.release(decrement);
    }
}

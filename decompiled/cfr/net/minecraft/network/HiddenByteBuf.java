/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.util.ReferenceCounted;

public record HiddenByteBuf(ByteBuf contents) implements ReferenceCounted
{
    private static transient /* synthetic */ String oCHSQJBJOV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public HiddenByteBuf(ByteBuf contents) {
        this.contents = ByteBufUtil.ensureAccessible(contents);
    }

    public static Object pack(Object object) {
        Object object2;
        if (object instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf)object;
            object2 = new HiddenByteBuf(byteBuf);
        } else {
            object2 = object;
        }
        return object2;
    }

    public static Object unpack(Object object) {
        Object object2;
        if (object instanceof HiddenByteBuf) {
            HiddenByteBuf hiddenByteBuf = (HiddenByteBuf)object;
            object2 = ByteBufUtil.ensureAccessible(hiddenByteBuf.contents);
        } else {
            object2 = object;
        }
        return object2;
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
    public HiddenByteBuf retain(int increment) {
        this.contents.retain(increment);
        return this;
    }

    @Override
    public HiddenByteBuf touch() {
        this.contents.touch();
        return this;
    }

    @Override
    public HiddenByteBuf touch(Object hint) {
        this.contents.touch(hint);
        return this;
    }

    @Override
    public boolean release() {
        return this.contents.release();
    }

    @Override
    public boolean release(int decrement) {
        return this.contents.release(decrement);
    }
}


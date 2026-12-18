// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.hash;

import java.nio.ByteOrder;
import com.google.common.base.Preconditions;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.nio.Buffer;
import java.nio.ByteBuffer;

abstract class AbstractByteHasher extends AbstractHasher
{
    private ByteBuffer scratch;
    
    protected abstract void update(final byte b);
    
    protected void update(final byte[] b) {
        this.update(b, 0, b.length);
    }
    
    protected void update(final byte[] b, final int off, final int len) {
        for (int i = off; i < off + len; ++i) {
            this.update(b[i]);
        }
    }
    
    protected void update(final ByteBuffer b) {
        if (b.hasArray()) {
            this.update(b.array(), b.arrayOffset() + b.position(), b.remaining());
            Java8Compatibility.position(b, b.limit());
        }
        else {
            for (int remaining = b.remaining(); remaining > 0; --remaining) {
                this.update(b.get());
            }
        }
    }
    
    @CanIgnoreReturnValue
    private Hasher update(final ByteBuffer scratch, final int bytes) {
        try {
            this.update(scratch.array(), 0, bytes);
        }
        finally {
            Java8Compatibility.clear(scratch);
        }
        return this;
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putByte(final byte b) {
        this.update(b);
        return this;
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putBytes(final byte[] bytes) {
        Preconditions.checkNotNull(bytes);
        this.update(bytes);
        return this;
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putBytes(final byte[] bytes, final int off, final int len) {
        Preconditions.checkPositionIndexes(off, off + len, bytes.length);
        this.update(bytes, off, len);
        return this;
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putBytes(final ByteBuffer bytes) {
        this.update(bytes);
        return this;
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putShort(final short s) {
        final ByteBuffer scratch = this.scratch();
        scratch.putShort(s);
        return this.update(scratch, 2);
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putInt(final int i) {
        final ByteBuffer scratch = this.scratch();
        scratch.putInt(i);
        return this.update(scratch, 4);
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putLong(final long l) {
        final ByteBuffer scratch = this.scratch();
        scratch.putLong(l);
        return this.update(scratch, 8);
    }
    
    @CanIgnoreReturnValue
    @Override
    public Hasher putChar(final char c) {
        final ByteBuffer scratch = this.scratch();
        scratch.putChar(c);
        return this.update(scratch, 2);
    }
    
    private ByteBuffer scratch() {
        if (this.scratch == null) {
            this.scratch = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        }
        return this.scratch;
    }
}

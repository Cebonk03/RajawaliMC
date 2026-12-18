// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.io.output;

import org.apache.commons.io.Charsets;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.io.SequenceInputStream;
import java.util.Collection;
import java.util.Collections;
import org.apache.commons.io.input.ClosedInputStream;
import java.io.InputStream;
import java.util.Iterator;
import org.apache.commons.io.IOUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.OutputStream;

public abstract class AbstractByteArrayOutputStream<T extends AbstractByteArrayOutputStream<T>> extends OutputStream
{
    static final int DEFAULT_SIZE = 1024;
    private final List<byte[]> buffers;
    protected int count;
    private byte[] currentBuffer;
    private int currentBufferIndex;
    private int filledBufferSum;
    private boolean reuseBuffers;
    
    public AbstractByteArrayOutputStream() {
        this.buffers = new ArrayList<byte[]>();
        this.currentBufferIndex = -1;
        this.reuseBuffers = true;
    }
    
    protected T asThis() {
        return (T)this;
    }
    
    @Override
    public void close() throws IOException {
    }
    
    protected void needNewBuffer(final int newCount) {
        if (this.currentBufferIndex < this.buffers.size() - 1) {
            this.filledBufferSum += this.currentBuffer.length;
            ++this.currentBufferIndex;
            this.currentBuffer = this.buffers.get(this.currentBufferIndex);
        }
        else {
            int newBufferSize;
            if (this.currentBuffer == null) {
                newBufferSize = ((newCount > 0) ? newCount : 1024);
                this.filledBufferSum = 0;
            }
            else {
                newBufferSize = Math.max(this.currentBuffer.length << 1, newCount - this.filledBufferSum);
                this.filledBufferSum += this.currentBuffer.length;
            }
            ++this.currentBufferIndex;
            this.currentBuffer = IOUtils.byteArray(newBufferSize);
            this.buffers.add(this.currentBuffer);
        }
    }
    
    public abstract void reset();
    
    protected void resetImpl() {
        this.count = 0;
        this.filledBufferSum = 0;
        this.currentBufferIndex = 0;
        if (this.reuseBuffers) {
            this.currentBuffer = this.buffers.get(this.currentBufferIndex);
        }
        else {
            this.currentBuffer = null;
            final int size = this.buffers.get(0).length;
            this.buffers.clear();
            this.needNewBuffer(size);
            this.reuseBuffers = true;
        }
    }
    
    public abstract int size();
    
    public abstract byte[] toByteArray();
    
    protected byte[] toByteArrayImpl() {
        int remaining = this.count;
        if (remaining == 0) {
            return IOUtils.EMPTY_BYTE_ARRAY;
        }
        final byte[] newBuf = IOUtils.byteArray(remaining);
        int pos = 0;
        for (final byte[] buf : this.buffers) {
            final int c = Math.min(buf.length, remaining);
            System.arraycopy(buf, 0, newBuf, pos, c);
            pos += c;
            remaining -= c;
            if (remaining == 0) {
                break;
            }
        }
        return newBuf;
    }
    
    public abstract InputStream toInputStream();
    
    protected <T extends InputStream> InputStream toInputStream(final AbstractByteArrayOutputStream.InputStreamConstructor<T> isConstructor) {
        int remaining = this.count;
        if (remaining == 0) {
            return (InputStream)ClosedInputStream.INSTANCE;
        }
        final List<T> list = new ArrayList<T>(this.buffers.size());
        for (final byte[] buf : this.buffers) {
            final int c = Math.min(buf.length, remaining);
            list.add((T)isConstructor.construct(buf, 0, c));
            remaining -= c;
            if (remaining == 0) {
                break;
            }
        }
        this.reuseBuffers = false;
        return new SequenceInputStream(Collections.enumeration(list));
    }
    
    @Deprecated
    @Override
    public String toString() {
        return new String(this.toByteArray(), Charset.defaultCharset());
    }
    
    public String toString(final Charset charset) {
        return new String(this.toByteArray(), charset);
    }
    
    public String toString(final String enc) throws UnsupportedEncodingException {
        return new String(this.toByteArray(), enc);
    }
    
    @Override
    public void write(final byte[] b) {
        this.write(b, 0, b.length);
    }
    
    @Override
    public abstract void write(final byte[] p0, final int p1, final int p2);
    
    public T write(final CharSequence data, final Charset charset) {
        this.write(data.toString().getBytes(Charsets.toCharset(charset)));
        return this.asThis();
    }
    
    public abstract int write(final InputStream p0) throws IOException;
    
    @Override
    public abstract void write(final int p0);
    
    protected void writeImpl(final byte[] b, final int off, final int len) {
        final int newCount = this.count + len;
        int remaining = len;
        int inBufferPos = this.count - this.filledBufferSum;
        while (remaining > 0) {
            final int part = Math.min(remaining, this.currentBuffer.length - inBufferPos);
            System.arraycopy(b, off + len - remaining, this.currentBuffer, inBufferPos, part);
            remaining -= part;
            if (remaining > 0) {
                this.needNewBuffer(newCount);
                inBufferPos = 0;
            }
        }
        this.count = newCount;
    }
    
    protected int writeImpl(final InputStream in) throws IOException {
        int readCount = 0;
        for (int inBufferPos = this.count - this.filledBufferSum, n = in.read(this.currentBuffer, inBufferPos, this.currentBuffer.length - inBufferPos); n != -1; n = in.read(this.currentBuffer, inBufferPos, this.currentBuffer.length - inBufferPos)) {
            readCount += n;
            inBufferPos += n;
            this.count += n;
            if (inBufferPos == this.currentBuffer.length) {
                this.needNewBuffer(this.currentBuffer.length);
                inBufferPos = 0;
            }
        }
        return readCount;
    }
    
    protected void writeImpl(final int b) {
        int inBufferPos = this.count - this.filledBufferSum;
        if (inBufferPos == this.currentBuffer.length) {
            this.needNewBuffer(this.count + 1);
            inBufferPos = 0;
        }
        this.currentBuffer[inBufferPos] = (byte)b;
        ++this.count;
    }
    
    public abstract void writeTo(final OutputStream p0) throws IOException;
    
    protected void writeToImpl(final OutputStream out) throws IOException {
        int remaining = this.count;
        for (final byte[] buf : this.buffers) {
            final int c = Math.min(buf.length, remaining);
            out.write(buf, 0, c);
            remaining -= c;
            if (remaining == 0) {
                break;
            }
        }
    }
}

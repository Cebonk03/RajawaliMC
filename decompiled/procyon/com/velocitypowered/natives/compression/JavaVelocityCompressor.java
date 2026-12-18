// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.compression;

import com.velocitypowered.natives.util.BufferPreference;
import java.nio.ByteBuffer;
import java.util.zip.DataFormatException;
import com.google.common.base.Preconditions;
import io.netty.buffer.ByteBuf;
import java.util.zip.Inflater;
import java.util.zip.Deflater;

public class JavaVelocityCompressor implements VelocityCompressor
{
    public static final VelocityCompressorFactory FACTORY;
    private final Deflater deflater;
    private final Inflater inflater;
    private boolean disposed;
    
    private JavaVelocityCompressor(final int level) {
        this.disposed = false;
        this.deflater = new Deflater(level);
        this.inflater = new Inflater();
    }
    
    @Override
    public void inflate(final ByteBuf source, final ByteBuf destination, final int uncompressedSize) throws DataFormatException {
        this.ensureNotDisposed();
        Preconditions.checkArgument(source.nioBufferCount() == 1, (Object)"source has multiple backing buffers");
        Preconditions.checkArgument(destination.nioBufferCount() == 1, (Object)"destination has multiple backing buffers");
        final int origIdx = source.readerIndex();
        this.inflater.setInput(source.nioBuffer());
        try {
            final int readable = source.readableBytes();
            while (!this.inflater.finished() && this.inflater.getBytesRead() < readable) {
                if (!destination.isWritable()) {
                    destination.ensureWritable(8192);
                }
                final ByteBuffer destNioBuf = destination.nioBuffer(destination.writerIndex(), destination.writableBytes());
                final int produced = this.inflater.inflate(destNioBuf);
                destination.writerIndex(destination.writerIndex() + produced);
            }
            if (!this.inflater.finished()) {
                throw new DataFormatException("Received a deflate stream that was too large, wanted " + uncompressedSize);
            }
            source.readerIndex(origIdx + this.inflater.getTotalIn());
        }
        finally {
            this.inflater.reset();
        }
    }
    
    @Override
    public void deflate(final ByteBuf source, final ByteBuf destination) throws DataFormatException {
        this.ensureNotDisposed();
        Preconditions.checkArgument(source.nioBufferCount() == 1, (Object)"source has multiple backing buffers");
        Preconditions.checkArgument(destination.nioBufferCount() == 1, (Object)"destination has multiple backing buffers");
        final int origIdx = source.readerIndex();
        this.deflater.setInput(source.nioBuffer());
        this.deflater.finish();
        while (!this.deflater.finished()) {
            if (!destination.isWritable()) {
                destination.ensureWritable(8192);
            }
            final ByteBuffer destNioBuf = destination.nioBuffer(destination.writerIndex(), destination.writableBytes());
            final int produced = this.deflater.deflate(destNioBuf);
            destination.writerIndex(destination.writerIndex() + produced);
        }
        source.readerIndex(origIdx + this.deflater.getTotalIn());
        this.deflater.reset();
    }
    
    @Override
    public void close() {
        this.disposed = true;
        this.deflater.end();
        this.inflater.end();
    }
    
    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, (Object)"Object already disposed");
    }
    
    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.DIRECT_PREFERRED;
    }
    
    static {
        FACTORY = JavaVelocityCompressor::new;
    }
}

// 
// Decompiled by Procyon v0.6.0
// 

package com.velocitypowered.natives.compression;

import com.velocitypowered.natives.util.BufferPreference;
import com.google.common.base.Preconditions;
import java.util.zip.DataFormatException;
import io.netty.buffer.ByteBuf;

public class LibdeflateVelocityCompressor implements VelocityCompressor
{
    public static final VelocityCompressorFactory FACTORY;
    private final long inflateCtx;
    private final long deflateCtx;
    private boolean disposed;
    
    private LibdeflateVelocityCompressor(final int level) {
        this.disposed = false;
        final int correctedLevel = (level == -1) ? 6 : level;
        if (correctedLevel > 12 || correctedLevel < 1) {
            throw new IllegalArgumentException("Invalid compression level " + level);
        }
        this.inflateCtx = NativeZlibInflate.init();
        this.deflateCtx = NativeZlibDeflate.init(correctedLevel);
    }
    
    @Override
    public void inflate(final ByteBuf source, final ByteBuf destination, final int uncompressedSize) throws DataFormatException {
        this.ensureNotDisposed();
        destination.ensureWritable(uncompressedSize);
        final long sourceAddress = source.memoryAddress() + source.readerIndex();
        final long destinationAddress = destination.memoryAddress() + destination.writerIndex();
        NativeZlibInflate.process(this.inflateCtx, sourceAddress, source.readableBytes(), destinationAddress, uncompressedSize);
        destination.writerIndex(destination.writerIndex() + uncompressedSize);
    }
    
    @Override
    public void deflate(final ByteBuf source, final ByteBuf destination) throws DataFormatException {
        this.ensureNotDisposed();
        while (true) {
            final long sourceAddress = source.memoryAddress() + source.readerIndex();
            final long destinationAddress = destination.memoryAddress() + destination.writerIndex();
            final int produced = NativeZlibDeflate.process(this.deflateCtx, sourceAddress, source.readableBytes(), destinationAddress, destination.writableBytes());
            if (produced > 0) {
                destination.writerIndex(destination.writerIndex() + produced);
                return;
            }
            if (produced != 0) {
                throw new DataFormatException("libdeflate returned unknown code " + produced);
            }
            destination.capacity(destination.capacity() * 2);
        }
    }
    
    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, (Object)"Object already disposed");
    }
    
    @Override
    public void close() {
        if (!this.disposed) {
            NativeZlibInflate.free(this.inflateCtx);
            NativeZlibDeflate.free(this.deflateCtx);
        }
        this.disposed = true;
    }
    
    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.DIRECT_REQUIRED;
    }
    
    static {
        FACTORY = LibdeflateVelocityCompressor::new;
    }
}

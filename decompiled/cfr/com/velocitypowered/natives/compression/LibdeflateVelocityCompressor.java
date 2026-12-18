/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.velocitypowered.natives.compression.NativeZlibDeflate
 *  com.velocitypowered.natives.compression.NativeZlibInflate
 *  com.velocitypowered.natives.util.BufferPreference
 */
package com.velocitypowered.natives.compression;

import com.google.common.base.Preconditions;
import com.velocitypowered.natives.compression.NativeZlibDeflate;
import com.velocitypowered.natives.compression.NativeZlibInflate;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.compression.VelocityCompressorFactory;
import com.velocitypowered.natives.util.BufferPreference;
import io.netty.buffer.ByteBuf;
import java.util.zip.DataFormatException;

public class LibdeflateVelocityCompressor
implements VelocityCompressor {
    public static final VelocityCompressorFactory FACTORY = LibdeflateVelocityCompressor::new;
    private final long inflateCtx;
    private final long deflateCtx;
    private boolean disposed = false;
    private static transient /* synthetic */ String HXAiKjakce = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private LibdeflateVelocityCompressor(int level) {
        int correctedLevel;
        int n = correctedLevel = level == -1 ? 6 : level;
        if (correctedLevel > 12 || correctedLevel < 1) {
            throw new IllegalArgumentException("Invalid compression level " + level);
        }
        this.inflateCtx = NativeZlibInflate.init();
        this.deflateCtx = NativeZlibDeflate.init((int)correctedLevel);
    }

    @Override
    public void inflate(ByteBuf source, ByteBuf destination, int uncompressedSize) throws DataFormatException {
        this.ensureNotDisposed();
        destination.ensureWritable(uncompressedSize);
        long sourceAddress = source.memoryAddress() + (long)source.readerIndex();
        long destinationAddress = destination.memoryAddress() + (long)destination.writerIndex();
        NativeZlibInflate.process((long)this.inflateCtx, (long)sourceAddress, (int)source.readableBytes(), (long)destinationAddress, (int)uncompressedSize);
        destination.writerIndex(destination.writerIndex() + uncompressedSize);
    }

    @Override
    public void deflate(ByteBuf source, ByteBuf destination) throws DataFormatException {
        int produced;
        block1: {
            this.ensureNotDisposed();
            while (true) {
                long sourceAddress = source.memoryAddress() + (long)source.readerIndex();
                long destinationAddress = destination.memoryAddress() + (long)destination.writerIndex();
                produced = NativeZlibDeflate.process((long)this.deflateCtx, (long)sourceAddress, (int)source.readableBytes(), (long)destinationAddress, (int)destination.writableBytes());
                if (produced > 0) break block1;
                if (produced != 0) break;
                destination.capacity(destination.capacity() * 2);
            }
            throw new DataFormatException("libdeflate returned unknown code " + produced);
        }
        destination.writerIndex(destination.writerIndex() + produced);
    }

    private void ensureNotDisposed() {
        Preconditions.checkState(!this.disposed, "Object already disposed");
    }

    @Override
    public void close() {
        if (!this.disposed) {
            NativeZlibInflate.free((long)this.inflateCtx);
            NativeZlibDeflate.free((long)this.deflateCtx);
        }
        this.disposed = true;
    }

    @Override
    public BufferPreference preferredBufferType() {
        return BufferPreference.DIRECT_REQUIRED;
    }
}


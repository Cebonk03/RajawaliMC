/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.velocitypowered.natives.util.MoreByteBufUtils
 */
package net.minecraft.network;

import com.universeprojects.config.UniverseConfig;
import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.compression.VelocityCompressor;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import io.netty.handler.codec.DecoderException;
import io.papermc.paper.annotation.DoNotUse;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;
import net.minecraft.network.VarInt;
import net.minecraft.server.MinecraftServer;

public class CompressionDecoder
extends ByteToMessageDecoder {
    public static final int MAXIMUM_COMPRESSED_LENGTH = 0x200000;
    public static final int MAXIMUM_UNCOMPRESSED_LENGTH = 0x800000;
    private VelocityCompressor compressor;
    private Inflater inflater;
    private int threshold;
    private boolean validateDecompressed;
    private static transient /* synthetic */ String hZmyoWXnoO = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @DoNotUse
    public CompressionDecoder(int threshold, boolean validateDecompressed) {
        this(null, threshold, validateDecompressed);
    }

    public CompressionDecoder(VelocityCompressor compressor, int threshold, boolean validateDecompressed) {
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
        Inflater inflater = this.inflater = compressor == null ? new Inflater() : null;
        if (UniverseConfig.addPacketIdBeforeCompressedData && this.inflater != null) {
            throw new RuntimeException("Java compression used");
        }
        this.compressor = compressor;
    }

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        block7: {
            int i = VarInt.read(in);
            if (i == 0) {
                out.add(in.readBytes(in.readableBytes()));
            } else {
                if (this.validateDecompressed && i > 0x800000) {
                    throw new DecoderException("Badly compressed packet - size of " + i + " is larger than protocol maximum of 8388608");
                }
                if (this.inflater != null) {
                    if (UniverseConfig.addPacketIdBeforeCompressedData) {
                        throw new IllegalStateException("Java Compression Used");
                    }
                    this.setupInflaterInput(in);
                    ByteBuf byteBuf = this.inflate(ctx, i);
                    this.inflater.reset();
                    out.add(byteBuf);
                    return;
                }
                int claimedUncompressedSize = i;
                int readerIndex = in.readerIndex();
                try {
                    out.add(this.tryDecompress(ctx, in, claimedUncompressedSize));
                }
                catch (Exception e) {
                    MinecraftServer.LOGGER.error("Failed to decompress packet", e);
                    if (!UniverseConfig.addPacketIdBeforeCompressedData) break block7;
                    in.readerIndex(readerIndex);
                    in.readUnsignedByte();
                    out.add(this.tryDecompress(ctx, in, claimedUncompressedSize));
                }
            }
        }
    }

    private ByteBuf tryDecompress(ChannelHandlerContext ctx, ByteBuf in, int claimedUncompressedSize) throws Exception {
        ByteBuf compatibleIn = MoreByteBufUtils.ensureCompatible((ByteBufAllocator)ctx.alloc(), (Native)this.compressor, (ByteBuf)in);
        ByteBuf uncompressed = MoreByteBufUtils.preferredBuffer((ByteBufAllocator)ctx.alloc(), (Native)this.compressor, (int)claimedUncompressedSize);
        try {
            this.compressor.inflate(compatibleIn, uncompressed, claimedUncompressedSize);
            in.clear();
            ByteBuf byteBuf = uncompressed;
            return byteBuf;
        }
        catch (Exception e) {
            uncompressed.release();
            throw e;
        }
        finally {
            compatibleIn.release();
        }
    }

    @Override
    public void handlerRemoved0(ChannelHandlerContext ctx) {
        if (this.compressor != null) {
            this.compressor.close();
        }
    }

    private void setupInflaterInput(ByteBuf buffer) {
        ByteBuffer byteBuffer;
        if (buffer.nioBufferCount() > 0) {
            byteBuffer = buffer.nioBuffer();
            buffer.skipBytes(buffer.readableBytes());
        } else {
            byteBuffer = ByteBuffer.allocateDirect(buffer.readableBytes());
            buffer.readBytes(byteBuffer);
            byteBuffer.flip();
        }
        this.inflater.setInput(byteBuffer);
    }

    private ByteBuf inflate(ChannelHandlerContext ctx, int size) throws DataFormatException {
        ByteBuf byteBuf = ctx.alloc().directBuffer(size);
        try {
            ByteBuffer byteBuffer = byteBuf.internalNioBuffer(0, size);
            int position = byteBuffer.position();
            this.inflater.inflate(byteBuffer);
            int i = byteBuffer.position() - position;
            if (i != size) {
                throw new DecoderException("Badly compressed packet - actual length of uncompressed payload " + i + " is does not match declared size " + size);
            }
            byteBuf.writerIndex(byteBuf.writerIndex() + i);
            return byteBuf;
        }
        catch (Exception var7) {
            byteBuf.release();
            throw var7;
        }
    }

    public void setThreshold(VelocityCompressor compressor, int threshold, boolean validateDecompressed) {
        if (this.compressor == null && compressor != null) {
            this.compressor = compressor;
            this.inflater = null;
        }
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
    }
}


// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import java.util.zip.DataFormatException;
import java.nio.ByteBuffer;
import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import net.minecraft.server.MinecraftServer;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import com.universeprojects.config.UniverseConfig;
import io.papermc.paper.annotation.DoNotUse;
import java.util.zip.Inflater;
import com.velocitypowered.natives.compression.VelocityCompressor;
import io.netty.handler.codec.ByteToMessageDecoder;

public class CompressionDecoder extends ByteToMessageDecoder
{
    public static final int MAXIMUM_COMPRESSED_LENGTH = 2097152;
    public static final int MAXIMUM_UNCOMPRESSED_LENGTH = 8388608;
    private VelocityCompressor compressor;
    private Inflater inflater;
    private int threshold;
    private boolean validateDecompressed;
    
    @DoNotUse
    public CompressionDecoder(final int threshold, final boolean validateDecompressed) {
        this(null, threshold, validateDecompressed);
    }
    
    public CompressionDecoder(final VelocityCompressor compressor, final int threshold, final boolean validateDecompressed) {
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
        this.inflater = ((compressor == null) ? new Inflater() : null);
        if (UniverseConfig.addPacketIdBeforeCompressedData && this.inflater != null) {
            throw new RuntimeException("Java compression used");
        }
        this.compressor = compressor;
    }
    
    @Override
    protected void decode(final ChannelHandlerContext ctx, final ByteBuf in, final List<Object> out) throws Exception {
        final int i = VarInt.read(in);
        if (i == 0) {
            out.add(in.readBytes(in.readableBytes()));
        }
        else {
            if (this.validateDecompressed && i > 8388608) {
                throw new DecoderException("Badly compressed packet - size of " + i + " is larger than protocol maximum of 8388608");
            }
            if (this.inflater != null) {
                if (UniverseConfig.addPacketIdBeforeCompressedData) {
                    throw new IllegalStateException("Java Compression Used");
                }
                this.setupInflaterInput(in);
                final ByteBuf byteBuf = this.inflate(ctx, i);
                this.inflater.reset();
                out.add(byteBuf);
            }
            else {
                final int claimedUncompressedSize = i;
                final int readerIndex = in.readerIndex();
                try {
                    out.add(this.tryDecompress(ctx, in, claimedUncompressedSize));
                }
                catch (final Exception e) {
                    MinecraftServer.LOGGER.error("Failed to decompress packet", e);
                    if (UniverseConfig.addPacketIdBeforeCompressedData) {
                        in.readerIndex(readerIndex);
                        in.readUnsignedByte();
                        out.add(this.tryDecompress(ctx, in, claimedUncompressedSize));
                    }
                }
            }
        }
    }
    
    private ByteBuf tryDecompress(final ChannelHandlerContext ctx, final ByteBuf in, final int claimedUncompressedSize) throws Exception {
        final ByteBuf compatibleIn = MoreByteBufUtils.ensureCompatible(ctx.alloc(), (Native)this.compressor, in);
        final ByteBuf uncompressed = MoreByteBufUtils.preferredBuffer(ctx.alloc(), (Native)this.compressor, claimedUncompressedSize);
        try {
            this.compressor.inflate(compatibleIn, uncompressed, claimedUncompressedSize);
            in.clear();
            return uncompressed;
        }
        catch (final Exception e) {
            uncompressed.release();
            throw e;
        }
        finally {
            compatibleIn.release();
        }
    }
    
    public void handlerRemoved0(final ChannelHandlerContext ctx) {
        if (this.compressor != null) {
            this.compressor.close();
        }
    }
    
    private void setupInflaterInput(final ByteBuf buffer) {
        ByteBuffer byteBuffer;
        if (buffer.nioBufferCount() > 0) {
            byteBuffer = buffer.nioBuffer();
            buffer.skipBytes(buffer.readableBytes());
        }
        else {
            byteBuffer = ByteBuffer.allocateDirect(buffer.readableBytes());
            buffer.readBytes(byteBuffer);
            byteBuffer.flip();
        }
        this.inflater.setInput(byteBuffer);
    }
    
    private ByteBuf inflate(final ChannelHandlerContext ctx, final int size) throws DataFormatException {
        final ByteBuf byteBuf = ctx.alloc().directBuffer(size);
        try {
            final ByteBuffer byteBuffer = byteBuf.internalNioBuffer(0, size);
            final int position = byteBuffer.position();
            this.inflater.inflate(byteBuffer);
            final int i = byteBuffer.position() - position;
            if (i != size) {
                throw new DecoderException("Badly compressed packet - actual length of uncompressed payload " + i + " is does not match declared size " + size);
            }
            byteBuf.writerIndex(byteBuf.writerIndex() + i);
            return byteBuf;
        }
        catch (final Exception var7) {
            byteBuf.release();
            throw var7;
        }
    }
    
    public void setThreshold(final VelocityCompressor compressor, final int threshold, final boolean validateDecompressed) {
        if (this.compressor == null && compressor != null) {
            this.compressor = compressor;
            this.inflater = null;
        }
        this.threshold = threshold;
        this.validateDecompressed = validateDecompressed;
    }
}

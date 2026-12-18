// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.velocitypowered.natives.Native;
import com.velocitypowered.natives.util.MoreByteBufUtils;
import io.netty.channel.ChannelHandlerContext;
import com.universeprojects.config.UniverseConfig;
import com.velocitypowered.natives.compression.VelocityCompressor;
import java.util.zip.Deflater;
import javax.annotation.Nullable;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.MessageToByteEncoder;

public class CompressionEncoder extends MessageToByteEncoder<ByteBuf>
{
    @Nullable
    private final byte[] encodeBuf;
    @Nullable
    private final Deflater deflater;
    @Nullable
    private final VelocityCompressor compressor;
    private int threshold;
    
    public CompressionEncoder(final int threshold) {
        this(null, threshold);
    }
    
    public CompressionEncoder(@Nullable final VelocityCompressor compressor, final int threshold) {
        this.threshold = threshold;
        if (compressor == null) {
            if (UniverseConfig.addPacketIdBeforeCompressedData) {
                throw new RuntimeException("Java Compression used");
            }
            this.encodeBuf = new byte[8192];
            this.deflater = new Deflater();
        }
        else {
            this.encodeBuf = null;
            this.deflater = null;
        }
        this.compressor = compressor;
    }
    
    @Override
    protected void encode(final ChannelHandlerContext ctx, final ByteBuf encodingByteBuf, final ByteBuf byteBuf) throws Exception {
        final int i = encodingByteBuf.readableBytes();
        if (i > 8388608) {
            throw new IllegalArgumentException("Packet too big (is " + i + ", should be less than 8388608)");
        }
        if (i < this.threshold) {
            VarInt.write(byteBuf, 0);
            byteBuf.writeBytes(encodingByteBuf);
        }
        else if (this.deflater != null) {
            if (UniverseConfig.addPacketIdBeforeCompressedData) {
                throw new RuntimeException("Java Deflater used");
            }
            final byte[] bytes = new byte[i];
            encodingByteBuf.readBytes(bytes);
            VarInt.write(byteBuf, bytes.length);
            this.deflater.setInput(bytes, 0, i);
            this.deflater.finish();
            while (!this.deflater.finished()) {
                final int i2 = this.deflater.deflate(this.encodeBuf);
                byteBuf.writeBytes(this.encodeBuf, 0, i2);
            }
            this.deflater.reset();
        }
        else {
            VarInt.write(byteBuf, i);
            if (UniverseConfig.addPacketIdBeforeCompressedData) {
                final int readerIndex = encodingByteBuf.readerIndex();
                final int packetId = VarInt.read(encodingByteBuf);
                byteBuf.writeByte(packetId);
                encodingByteBuf.readerIndex(readerIndex);
            }
            final ByteBuf compatibleIn = MoreByteBufUtils.ensureCompatible(ctx.alloc(), (Native)this.compressor, encodingByteBuf);
            try {
                this.compressor.deflate(compatibleIn, byteBuf);
            }
            finally {
                compatibleIn.release();
            }
        }
    }
    
    public int getThreshold() {
        return this.threshold;
    }
    
    public void setThreshold(final int threshold) {
        this.threshold = threshold;
    }
    
    @Override
    protected ByteBuf allocateBuffer(final ChannelHandlerContext ctx, final ByteBuf msg, final boolean preferDirect) throws Exception {
        if (this.compressor != null) {
            final int initialBufferSize = msg.readableBytes() + 1;
            return MoreByteBufUtils.preferredBuffer(ctx.alloc(), (Native)this.compressor, initialBufferSize);
        }
        return super.allocateBuffer(ctx, msg, preferDirect);
    }
    
    @Override
    public void handlerRemoved(final ChannelHandlerContext ctx) {
        if (this.compressor != null) {
            this.compressor.close();
        }
    }
}

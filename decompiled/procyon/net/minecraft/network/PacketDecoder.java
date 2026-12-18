// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.PacketType;
import java.io.IOException;
import net.minecraft.network.protocol.Packet;
import java.util.List;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import org.slf4j.Logger;
import io.netty.handler.codec.ByteToMessageDecoder;

public class PacketDecoder<T extends PacketListener> extends ByteToMessageDecoder implements ProtocolSwapHandler
{
    private static final Logger LOGGER;
    private final ProtocolInfo<T> protocolInfo;
    
    public PacketDecoder(final ProtocolInfo<T> protocolInfo) {
        this.protocolInfo = protocolInfo;
    }
    
    @Override
    protected void decode(final ChannelHandlerContext ctx, final ByteBuf in, final List<Object> out) throws Exception {
        final int i = in.readableBytes();
        Packet<? super T> packet;
        try {
            packet = this.protocolInfo.codec().decode(in);
        }
        catch (final Exception var7) {
            if (var7 instanceof SkipPacketException) {
                in.skipBytes(in.readableBytes());
            }
            throw var7;
        }
        final PacketType<? extends Packet<? super T>> packetType = packet.type();
        if (in.readableBytes() > 0) {
            throw new IOException("Packet " + this.protocolInfo.id().id() + "/" + String.valueOf(packetType) + " (" + packet.getClass().getSimpleName() + ") was larger than I expected, found " + in.readableBytes() + " bytes extra whilst reading packet " + String.valueOf(packetType));
        }
        out.add(packet);
        if (PacketDecoder.LOGGER.isDebugEnabled()) {
            PacketDecoder.LOGGER.debug(Connection.PACKET_RECEIVED_MARKER, " IN: [{}:{}] {} -> {} bytes", this.protocolInfo.id().id(), packetType, packet.getClass().getName(), i);
        }
        ProtocolSwapHandler.handleInboundTerminalPacket(ctx, packet);
    }
    
    static {
        LOGGER = LogUtils.getLogger();
    }
}

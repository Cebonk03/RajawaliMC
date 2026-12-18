// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.PacketType;
import io.papermc.paper.adventure.PaperAdventure;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import java.util.Locale;
import org.slf4j.Logger;
import net.minecraft.network.protocol.Packet;
import io.netty.handler.codec.MessageToByteEncoder;

public class PacketEncoder<T extends PacketListener> extends MessageToByteEncoder<Packet<T>>
{
    private static final Logger LOGGER;
    private final ProtocolInfo<T> protocolInfo;
    static final ThreadLocal<Locale> ADVENTURE_LOCALE;
    private static final int MAX_FINAL_PACKET_SIZE = 2097151;
    private static final int MAX_PACKET_SIZE = 8388608;
    
    public PacketEncoder(final ProtocolInfo<T> protocolInfo) {
        this.protocolInfo = protocolInfo;
    }
    
    @Override
    protected void encode(final ChannelHandlerContext channelHandlerContext, final Packet<T> packet, final ByteBuf byteBuf) throws Exception {
        final PacketType<? extends Packet<? super T>> packetType = packet.type();
        try {
            PacketEncoder.ADVENTURE_LOCALE.set(channelHandlerContext.channel().attr(PaperAdventure.LOCALE_ATTRIBUTE).get());
            this.protocolInfo.codec().encode(byteBuf, packet);
            final int i = byteBuf.readableBytes();
            if (PacketEncoder.LOGGER.isDebugEnabled()) {
                PacketEncoder.LOGGER.debug(Connection.PACKET_SENT_MARKER, "OUT: [{}:{}] {} -> {} bytes", this.protocolInfo.id().id(), packetType, packet.getClass().getName(), i);
            }
        }
        catch (final Throwable var9) {
            PacketEncoder.LOGGER.error("Error sending packet {}", packetType, var9);
            if (packet.isSkippable()) {
                throw new SkipPacketEncoderException(var9);
            }
            throw var9;
        }
        finally {
            final int packetLength = byteBuf.readableBytes();
            if (packetLength > 8388608 || (packetLength > 2097151 && packet.hasLargePacketFallback())) {
                throw new PacketTooLargeException(packet, packetLength);
            }
            ProtocolSwapHandler.handleOutboundTerminalPacket(channelHandlerContext, packet);
        }
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ADVENTURE_LOCALE = ThreadLocal.withInitial(() -> null);
    }
    
    public static class PacketTooLargeException extends RuntimeException
    {
        private final Packet<?> packet;
        
        PacketTooLargeException(final Packet<?> packet, final int packetLength) {
            super("PacketTooLarge - " + packet.getClass().getSimpleName() + " is " + packetLength + ". Max is 8388608");
            this.packet = packet;
        }
        
        public Packet<?> getPacket() {
            return this.packet;
        }
    }
}
